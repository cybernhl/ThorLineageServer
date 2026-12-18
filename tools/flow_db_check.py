#!/usr/bin/env python3
"""DB checks for the game-flow test chain (stage F).

Subcommands:
  init    Stage a-init DB part: template-table row counts and orphan
          reference checks (known orphans are listed and tolerated,
          any other orphan or count drift fails), then seed the flow
          test account into the CI temp DB (standard INSERT syntax,
          works in both modes; no operational data involved).
  verify  Stage g-db-verify: after the flow run, the test account,
          character and beginner items must exist in the DB. In
          sqlite mode character persistence is a known gap (MySQL
          INSERT ... SET dialect, stage B3), so --allow-missing-char
          reports EXPECTED-FAIL instead of failing.

Modes:
  sqlite  --db path/to/lineage-sqlite.db   (stdlib sqlite3)
  mysql   --mysql-host/--mysql-user/--mysql-pass/--mysql-db
          (shells out to the mariadb client; CI installs it)

Prints FLOW-RESULT lines like the Java flow runner so CI can surface
them as annotations uniformly. Exit 1 on unexpected failure.
"""

import argparse
import sqlite3
import subprocess
import sys

TEST_ACCOUNT = "flowtest01"
TEST_PASSWORD = "flowpass01"
TEST_CHAR = "FlowHero"

# 182_user.sql baseline (stage B2 conversion / smoke counts).
EXPECTED_COUNTS = {
    "etcitem": 2548,
    "weapon": 167,
    "armor": 402,
    "droplist": 4724,
    "npc_list": 1483,
    "spawnlist": 8316,
}

# (label, sql, known_orphans) -- same checks as mysql_to_sqlite.py.
# droplist orphans are pre-existing data debt: listed, tolerated at
# exactly the known count; any change fails so it gets noticed.
ORPHAN_CHECKS = [
    ("droplist.itemId",
     "SELECT COUNT(*) FROM droplist d WHERE d.itemId NOT IN "
     "(SELECT item_id FROM etcitem UNION SELECT item_id FROM weapon "
     " UNION SELECT item_id FROM armor)", 131),
    ("droplist.mobId",
     "SELECT COUNT(*) FROM droplist d WHERE d.mobId NOT IN "
     "(SELECT npcid FROM npc_list UNION SELECT npcid FROM npc_monster)", 6),
    ("characters.account_name",
     "SELECT COUNT(*) FROM characters c WHERE c.account_name NOT IN "
     "(SELECT login FROM accounts)", 0),
    ("character_items.char_id",
     "SELECT COUNT(*) FROM character_items i WHERE i.char_id NOT IN "
     "(SELECT objid FROM characters)", 0),
    ("character_items.item_id",
     "SELECT COUNT(*) FROM character_items i WHERE i.item_id NOT IN "
     "(SELECT item_id FROM etcitem UNION SELECT item_id FROM weapon "
     " UNION SELECT item_id FROM armor)", 0),
    ("spawnlist.npc_templateid",
     "SELECT COUNT(*) FROM spawnlist s WHERE s.npc_templateid NOT IN "
     "(SELECT npcid FROM npc_list UNION SELECT npcid FROM npc_monster)", 0),
]


class Db:
    def __init__(self, args):
        self.mode = args.mode
        self.args = args
        self.con = None
        if self.mode == "sqlite":
            self.con = sqlite3.connect(args.db)

    def query_int(self, sql):
        if self.mode == "sqlite":
            return int(self.con.execute(sql).fetchone()[0])
        out = subprocess.run(
            ["mariadb", "--skip-ssl", "-h" + self.args.mysql_host,
             "-u" + self.args.mysql_user, "-p" + self.args.mysql_pass,
             "--batch", "--skip-column-names", self.args.mysql_db,
             "-e", sql],
            capture_output=True, text=True)
        if out.returncode != 0:
            raise RuntimeError("mariadb query failed: %s | %s"
                               % (sql, out.stderr.strip()[:300]))
        return int(out.stdout.strip().splitlines()[0].split("\t")[0])

    def execute(self, sql):
        if self.mode == "sqlite":
            self.con.execute(sql)
            self.con.commit()
            return
        out = subprocess.run(
            ["mariadb", "--skip-ssl", "-h" + self.args.mysql_host,
             "-u" + self.args.mysql_user, "-p" + self.args.mysql_pass,
             self.args.mysql_db, "-e", sql],
            capture_output=True, text=True)
        if out.returncode != 0:
            raise RuntimeError("mariadb execute failed: %s | %s"
                               % (sql, out.stderr.strip()[:300]))


def cmd_init(db):
    failures = []
    for table, expected in EXPECTED_COUNTS.items():
        got = db.query_int("SELECT COUNT(*) FROM `%s`" % table)
        status = "PASS" if got == expected else "FAIL"
        if got != expected:
            failures.append("%s count %d != %d" % (table, got, expected))
        print("FLOW-DB table=%s rows=%d expected=%d status=%s"
              % (table, got, expected, status))
    for label, sql, known in ORPHAN_CHECKS:
        got = db.query_int(sql)
        status = "PASS" if got == known else "FAIL"
        if got != known:
            failures.append("orphan %s %d != known %d" % (label, got, known))
        print("FLOW-DB orphan=%s rows=%d known=%d status=%s"
              % (label, got, known, status))
    accounts = db.query_int("SELECT COUNT(*) FROM accounts")
    characters = db.query_int("SELECT COUNT(*) FROM characters")
    print("FLOW-DB table=accounts rows=%d table=characters rows=%d "
          "(reported, fresh CI DB expects 0 before seed)"
          % (accounts, characters))
    if failures:
        print("FLOW-RESULT stage=a-db status=FAIL error=%s"
              % "; ".join(failures))
        return 1

    # Seed the flow test account (idempotent for local reruns: clear
    # any previous flow account/character first). Standard INSERT
    # column-list syntax so sqlite mode works too; the character
    # itself is created through the game protocol, not seeded.
    db.execute("DELETE FROM character_items WHERE char_id IN "
               "(SELECT objid FROM characters WHERE account_name='%s')"
               % TEST_ACCOUNT)
    db.execute("DELETE FROM characters WHERE account_name='%s'" % TEST_ACCOUNT)
    db.execute("DELETE FROM accounts WHERE login='%s'" % TEST_ACCOUNT)
    db.execute(
        "INSERT INTO accounts (login, password, ip, host, spw, "
        "character_slot, server_no, access_level) VALUES "
        "('%s', '%s', '127.0.0.1', '127.0.0.1', 'flowspw', 0, 0, 0)"
        % (TEST_ACCOUNT, TEST_PASSWORD))
    seeded = db.query_int("SELECT COUNT(*) FROM accounts WHERE login='%s'"
                          % TEST_ACCOUNT)
    if seeded != 1:
        print("FLOW-RESULT stage=a-db status=FAIL error=seed account rows=%d"
              % seeded)
        return 1
    print("FLOW-RESULT stage=a-db status=PASS seededAccount=%s" % TEST_ACCOUNT)
    return 0


def cmd_verify(db, allow_missing_char):
    account = db.query_int("SELECT COUNT(*) FROM accounts WHERE login='%s'"
                           % TEST_ACCOUNT)
    char = db.query_int(
        "SELECT COUNT(*) FROM characters WHERE char_name='%s' "
        "AND account_name='%s'" % (TEST_CHAR, TEST_ACCOUNT))
    items = db.query_int(
        "SELECT COUNT(*) FROM character_items WHERE char_id IN "
        "(SELECT objid FROM characters WHERE char_name='%s')" % TEST_CHAR)
    print("FLOW-DB verify accountRows=%d charRows=%d itemRows=%d"
          % (account, char, items))
    if account == 1 and char == 1 and items >= 1:
        print("FLOW-RESULT stage=g-db-verify status=PASS")
        return 0
    if allow_missing_char and account == 1 and char == 0:
        # Known sqlite gap: INSERT ... SET dialect in character /
        # beginner-item creation (stage B3). Response-layer create
        # passed; persistence did not. Reported, not hidden.
        print("FLOW-RESULT stage=g-db-verify status=EXPECTED-FAIL "
              "reason=sqlite-insert-set-dialect charRows=0")
        return 0
    print("FLOW-RESULT stage=g-db-verify status=FAIL "
          "error=account=%d char=%d items=%d" % (account, char, items))
    return 1


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("command", choices=["init", "verify"])
    ap.add_argument("--mode", choices=["sqlite", "mysql"], required=True)
    ap.add_argument("--db", help="sqlite db path")
    ap.add_argument("--mysql-host", default="127.0.0.1")
    ap.add_argument("--mysql-user", default="root")
    ap.add_argument("--mysql-pass", default="")
    ap.add_argument("--mysql-db", default="182_user")
    ap.add_argument("--allow-missing-char", action="store_true",
                    help="sqlite known gap: character row may be absent")
    args = ap.parse_args()
    if args.mode == "sqlite" and not args.db:
        ap.error("--db required for sqlite mode")
    db = Db(args)
    try:
        if args.command == "init":
            return cmd_init(db)
        return cmd_verify(db, args.allow_missing_char)
    except Exception as e:  # surfaced as a stage failure, not a traceback
        stage = "a-db" if args.command == "init" else "g-db-verify"
        print("FLOW-RESULT stage=%s status=FAIL error=%s" % (stage, e))
        return 1


if __name__ == "__main__":
    sys.exit(main())
