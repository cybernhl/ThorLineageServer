#!/usr/bin/env python3
"""Convert a MySQL/Navicat dump (e.g. 182_user.sql) to a SQLite database.

Stage B2 (SQLite dev mode). Python standard library only.

Usage:
    python3 tools/mysql_to_sqlite.py <input.sql> <output.db> [--force]
            [--sql-out <converted.sql>] [--no-verify] [--full-counts]

The converted database and any operational data must NOT be committed;
only this script lives in the repo. Point sql.properties at the result:

    DB_TYPE = sqlite
    SQLite_Path = ./lineage-sqlite.db

Dialect handling:
  * CREATE TABLE: ENGINE/CHARSET/ROW_FORMAT/COMMENT table options dropped;
    int family -> INTEGER, varchar/char/text/enum/set -> TEXT,
    float/double/decimal -> REAL, blob -> BLOB, datetime/timestamp kept
    as-is (SQLite stores the ISO text; JDBC getTimestamp parses it);
    unsigned/zerofill/COLLATE/CHARACTER SET/COMMENT stripped;
    AUTO_INCREMENT single-column PK -> INTEGER PRIMARY KEY AUTOINCREMENT;
    KEY/INDEX -> CREATE INDEX after data load (UNIQUE KEY -> UNIQUE INDEX,
    failures are reported and skipped, legacy data may violate them);
    ON UPDATE CURRENT_TIMESTAMP dropped; zero-date defaults -> NULL;
    backtick identifiers (incl. Chinese names) -> double-quoted.
  * INSERT: MySQL string escapes (\\', \\\\, \\n, \\r, ...) unescaped and
    bound as parameters; zero dates ('0000-00-00 00:00:00') -> NULL so
    JDBC timestamp parsing does not choke; numbers/NULL/hex literals kept.
  * SET / LOCK / conditional-comment statements skipped (counted).

Verification (default on): PRAGMA integrity_check, per-table row counts
(key tables always printed), and orphan-reference checks for the tables
that historically broke loading when incomplete (droplist item/mob ids,
characters -> accounts, character_items -> characters/item templates,
spawnlist -> npc templates). Orphans are reported, not fatal: the legacy
data has some, and SqliteDatabase runs with foreign_keys=OFF like MyISAM.
"""

import argparse
import os
import re
import sqlite3
import sys
from collections import Counter, defaultdict

KEY_TABLES = [
    "accounts", "characters", "etcitem", "weapon", "armor", "droplist",
    "npc_list", "character_items", "spawnlist", "clan_data",
]

# (label, orphan-count SQL) -- only run when the tables exist.
ORPHAN_CHECKS = [
    ("droplist.itemId not in etcitem/weapon/armor",
     "SELECT COUNT(*) FROM droplist d WHERE d.itemId NOT IN "
     "(SELECT item_id FROM etcitem UNION SELECT item_id FROM weapon "
     " UNION SELECT item_id FROM armor)"),
    ("droplist.mobId not in npc_list/npc_monster",
     "SELECT COUNT(*) FROM droplist d WHERE d.mobId NOT IN "
     "(SELECT npcid FROM npc_list UNION SELECT npcid FROM npc_monster)"),
    ("characters.account_name not in accounts",
     "SELECT COUNT(*) FROM characters c WHERE c.account_name NOT IN "
     "(SELECT login FROM accounts)"),
    ("character_items.char_id not in characters",
     "SELECT COUNT(*) FROM character_items i WHERE i.char_id NOT IN "
     "(SELECT objid FROM characters)"),
    ("character_items.item_id not in etcitem/weapon/armor",
     "SELECT COUNT(*) FROM character_items i WHERE i.item_id NOT IN "
     "(SELECT item_id FROM etcitem UNION SELECT item_id FROM weapon "
     " UNION SELECT item_id FROM armor)"),
    ("spawnlist.npc_templateid not in npc_list/npc_monster",
     "SELECT COUNT(*) FROM spawnlist s WHERE s.npc_templateid NOT IN "
     "(SELECT npcid FROM npc_list UNION SELECT npcid FROM npc_monster)"),
]


def split_statements(text):
    """Yield SQL statements, respecting quotes and comments."""
    buf = []
    i, n = 0, len(text)
    state = None  # None | "'" | '"' | '`' | 'line' | 'block'
    while i < n:
        c = text[i]
        nxt = text[i + 1] if i + 1 < n else ""
        if state is None:
            if c in ("'", '"', "`"):
                state = c
            elif c == "-" and nxt == "-" and (i + 2 >= n or text[i + 2] in " \t\r\n"):
                state = "line"
                i += 2
                continue
            elif c == "/" and nxt == "*":
                state = "block"
                i += 2
                continue
            elif c == ";":
                stmt = "".join(buf).strip()
                buf = []
                if stmt:
                    yield stmt
                i += 1
                continue
        elif state == "line":
            if c == "\n":
                state = None
                buf.append("\n")
            i += 1
            continue
        elif state == "block":
            if c == "*" and nxt == "/":
                state = None
                buf.append(" ")
                i += 2
                continue
            i += 1
            continue
        else:  # quoted
            if c == "\\" and state == "'":
                buf.append(c)
                if i + 1 < n:
                    buf.append(text[i + 1])
                    i += 1
                i += 1
                continue
            if c == state:
                if nxt == state:  # doubled quote escape
                    buf.append(c)
                    buf.append(nxt)
                    i += 2
                    continue
                state = None
        buf.append(c)
        i += 1
    stmt = "".join(buf).strip()
    if stmt:
        yield stmt


def split_top_level(body):
    """Split on commas that are not inside parens or quotes."""
    parts, buf, depth, state = [], [], 0, None
    i, n = 0, len(body)
    while i < n:
        c = body[i]
        if state:
            buf.append(c)
            if c == "\\" and state == "'" and i + 1 < n:
                buf.append(body[i + 1])
                i += 1
            elif c == state:
                if i + 1 < n and body[i + 1] == state:
                    buf.append(body[i + 1])
                    i += 1
                else:
                    state = None
        elif c in ("'", '"', "`"):
            state = c
            buf.append(c)
        elif c == "(":
            depth += 1
            buf.append(c)
        elif c == ")":
            depth -= 1
            buf.append(c)
        elif c == "," and depth == 0:
            parts.append("".join(buf).strip())
            buf = []
        else:
            buf.append(c)
        i += 1
    tail = "".join(buf).strip()
    if tail:
        parts.append(tail)
    return parts


def qident(name):
    return '"' + name.replace('"', '""') + '"'


def unquote_ident(token):
    token = token.strip()
    if token.startswith("`") and token.endswith("`"):
        return token[1:-1].replace("``", "`")
    if token.startswith('"') and token.endswith('"'):
        return token[1:-1].replace('""', '"')
    return token


MYSQL_ESCAPES = {
    "0": "\0", "b": "\b", "n": "\n", "r": "\r", "t": "\t",
    "Z": "\x1a", "\\": "\\", "'": "'", '"': '"', "%": "%", "_": "_",
}


def parse_mysql_string(text, i):
    """Parse a '...' literal at text[i]; return (value, next_index)."""
    assert text[i] == "'"
    i += 1
    out = []
    n = len(text)
    while i < n:
        c = text[i]
        if c == "\\" and i + 1 < n:
            out.append(MYSQL_ESCAPES.get(text[i + 1], text[i + 1]))
            i += 2
        elif c == "'":
            if i + 1 < n and text[i + 1] == "'":
                out.append("'")
                i += 2
            else:
                return "".join(out), i + 1
        else:
            out.append(c)
            i += 1
    raise ValueError("unterminated string literal")


ZERO_DATES = {"0000-00-00", "0000-00-00 00:00:00"}


def parse_values(text, stats):
    """Parse the '(...),(...)' tail of an INSERT into list of tuples."""
    rows = []
    i, n = 0, len(text)
    while i < n:
        while i < n and text[i] in " \t\r\n,":
            i += 1
        if i >= n:
            break
        if text[i] != "(":
            raise ValueError(f"expected '(' in VALUES at {text[i:i+40]!r}")
        i += 1
        row = []
        while True:
            while i < n and text[i] in " \t\r\n":
                i += 1
            if i < n and text[i] == "'":
                value, i = parse_mysql_string(text, i)
                if value in ZERO_DATES:
                    stats["zero_date_nulled"] += 1
                    value = None
                row.append(value)
            elif text[i:i + 2].lower() == "x'" or text[i:i + 2] == "X'":
                j = text.index("'", i + 2)
                row.append(bytes.fromhex(text[i + 2:j] or "00"))
                i = j + 1
            elif text[i:i + 2].lower() == "0x":
                j = i + 2
                while j < n and text[j] in "0123456789abcdefABCDEF":
                    j += 1
                row.append(bytes.fromhex(text[i + 2:j] or "00"))
                i = j
            elif text[i:i + 2].lower() == "b'":
                j = text.index("'", i + 2)
                row.append(int(text[i + 2:j] or "0", 2))
                i = j + 1
            else:
                j = i
                while j < n and text[j] not in ",)":
                    j += 1
                token = text[i:j].strip()
                i = j
                low = token.lower()
                if low in ("null", ""):
                    row.append(None)
                elif low == "true":
                    row.append(1)
                elif low == "false":
                    row.append(0)
                else:
                    try:
                        row.append(int(token))
                    except ValueError:
                        row.append(float(token))
            while i < n and text[i] in " \t\r\n":
                i += 1
            if i < n and text[i] == ",":
                i += 1
                continue
            if i < n and text[i] == ")":
                i += 1
                break
            raise ValueError(f"unexpected char in VALUES: {text[i:i+40]!r}")
        rows.append(tuple(row))
    return rows


INT_TYPES = {"tinyint", "smallint", "mediumint", "int", "integer", "bigint", "bit", "year"}
TEXT_TYPES = {"varchar", "char", "text", "tinytext", "mediumtext", "longtext",
              "enum", "set", "json"}
REAL_TYPES = {"float", "double", "decimal", "numeric", "real"}
BLOB_TYPES = {"blob", "tinyblob", "mediumblob", "longblob", "binary", "varbinary"}


def convert_column(item, table, pk_cols, stats, indexes):
    """Convert one CREATE TABLE item; return SQL fragment or None."""
    item = item.strip()
    upper = item.upper()
    if upper.startswith("PRIMARY KEY"):
        cols = re.findall(r"`([^`]+)`", item)
        if len(cols) == 1 and cols[0] in pk_cols:
            return None  # folded into the AUTOINCREMENT column definition
        return "PRIMARY KEY (" + ", ".join(qident(c) for c in cols) + ")"
    m = re.match(r"(UNIQUE\s+)?(?:KEY|INDEX)\s+(?:`([^`]+)`\s*)?\((.*)\)\s*(?:USING\s+\w+)?$",
                 item, re.I | re.S)
    if m:
        unique = bool(m.group(1))
        name = m.group(2) or "idx"
        cols = [unquote_ident(re.sub(r"\(\d+\)$", "", c.strip()))
                for c in split_top_level(m.group(3))]
        indexes.append((unique, f"idx_{table}_{name}", table, cols))
        return None
    if upper.startswith("FULLTEXT") or upper.startswith("SPATIAL"):
        stats["fulltext_index_skipped"] += 1
        return None
    if upper.startswith("CONSTRAINT") or upper.startswith("FOREIGN KEY") \
            or upper.startswith("CHECK"):
        frag = item.replace("`", '"')
        frag = re.sub(r"\s+USING\s+\w+", "", frag, flags=re.I)
        return frag
    m = re.match(r"`([^`]+)`\s+([A-Za-z]+)(\s*\([^)]*\))?(.*)$", item, re.S)
    if not m:
        raise ValueError(f"unparsable CREATE TABLE item in {table}: {item[:120]!r}")
    name, base, _size, rest = m.group(1), m.group(2).lower(), m.group(3), m.group(4) or ""
    # enum('a','b') / set(...) size may contain parens in strings; the regex
    # above stops at the first ')', which is fine for this dump's enums.
    if base in INT_TYPES:
        sqltype = "INTEGER"
    elif base in TEXT_TYPES:
        sqltype = "TEXT"
        if base in ("enum", "set"):
            stats[f"{base}_to_text"] += 1
    elif base in REAL_TYPES:
        sqltype = "REAL"
    elif base in BLOB_TYPES:
        sqltype = "BLOB"
    elif base in ("datetime", "timestamp", "date", "time"):
        sqltype = base.upper()
    else:
        sqltype = "TEXT"
        stats[f"unknown_type_{base}"] += 1

    auto_inc = bool(re.search(r"\bAUTO_INCREMENT\b", rest, re.I))
    if auto_inc:
        stats["auto_increment"] += 1
        if pk_cols == [name]:
            return f"{qident(name)} INTEGER PRIMARY KEY AUTOINCREMENT"

    rest = re.sub(r"\bAUTO_INCREMENT\b", "", rest, flags=re.I)
    rest = re.sub(r"\bunsigned\b", "", rest, flags=re.I)
    rest = re.sub(r"\bzerofill\b", "", rest, flags=re.I)
    rest = re.sub(r"\bON\s+UPDATE\s+CURRENT_TIMESTAMP(\(\))?", "", rest, flags=re.I)
    rest = re.sub(r"\bCOMMENT\s+'(?:[^'\\]|\\.|'')*'", "", rest, flags=re.I)
    rest = re.sub(r"\bCOLLATE\s+\w+", "", rest, flags=re.I)
    rest = re.sub(r"\bCHARACTER\s+SET\s+\w+", "", rest, flags=re.I)
    rest = re.sub(r"\bUSING\s+\w+", "", rest, flags=re.I)
    rest = re.sub(r"DEFAULT\s+'0000-00-00(?: 00:00:00)?'", "DEFAULT NULL", rest, flags=re.I)
    rest = re.sub(r"DEFAULT\s+b'([01]+)'",
                  lambda mm: "DEFAULT " + str(int(mm.group(1) or "0", 2)), rest, flags=re.I)
    rest = " ".join(rest.split())
    return f"{qident(name)} {sqltype} {rest}".strip()


def convert_create(stmt, stats, indexes):
    m = re.match(r"CREATE\s+TABLE\s+(?:IF\s+NOT\s+EXISTS\s+)?`([^`]+)`\s*\(",
                 stmt, re.I)
    if not m:
        raise ValueError(f"unparsable CREATE TABLE: {stmt[:120]!r}")
    table = m.group(1)
    start = m.end() - 1
    depth, state, i = 0, None, start
    while i < len(stmt):
        c = stmt[i]
        if state:
            if c == "\\" and state == "'":
                i += 1
            elif c == state:
                state = None
        elif c in ("'", '"', "`"):
            state = c
        elif c == "(":
            depth += 1
        elif c == ")":
            depth -= 1
            if depth == 0:
                break
        i += 1
    body = stmt[start + 1:i]
    items = split_top_level(body)
    # First pass: which columns are AUTO_INCREMENT and what is the PK?
    auto_cols, pk_cols = [], []
    for item in items:
        cm = re.match(r"`([^`]+)`", item.strip())
        if cm and re.search(r"\bAUTO_INCREMENT\b", item, re.I):
            auto_cols.append(cm.group(1))
        if item.strip().upper().startswith("PRIMARY KEY"):
            pk_cols = re.findall(r"`([^`]+)`", item)
    fold_pk = pk_cols if len(pk_cols) == 1 and pk_cols[0] in auto_cols else []
    frags = []
    for item in items:
        frag = convert_column(item, table, fold_pk, stats, indexes)
        if frag:
            frags.append(frag)
    return table, f"CREATE TABLE {qident(table)} (\n  " + ",\n  ".join(frags) + "\n)"


def main():
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument("input", help="MySQL dump .sql (e.g. 182_user.sql)")
    ap.add_argument("output", help="SQLite .db to create")
    ap.add_argument("--force", action="store_true", help="overwrite output if it exists")
    ap.add_argument("--sql-out", help="also write converted SQLite SQL dump here")
    ap.add_argument("--no-verify", action="store_true", help="skip integrity/orphan checks")
    ap.add_argument("--full-counts", action="store_true", help="print row counts for all tables")
    args = ap.parse_args()

    if os.path.exists(args.output) and not args.force:
        print(f"error: {args.output} exists (use --force)", file=sys.stderr)
        return 2
    if os.path.exists(args.output):
        os.remove(args.output)
        for suffix in ("-wal", "-shm"):
            if os.path.exists(args.output + suffix):
                os.remove(args.output + suffix)
    parent = os.path.dirname(os.path.abspath(args.output))
    os.makedirs(parent, exist_ok=True)

    with open(args.input, encoding="utf-8-sig") as f:
        text = f.read()

    stats = Counter()
    indexes = []
    tables = []
    row_counts = Counter()
    con = sqlite3.connect(args.output)
    try:
        con.execute("PRAGMA journal_mode=WAL")
        con.execute("PRAGMA synchronous=OFF")
        con.execute("PRAGMA foreign_keys=OFF")
        pending_key, pending_rows = None, []

        def flush():
            nonlocal pending_key, pending_rows
            if pending_key and pending_rows:
                table, cols = pending_key
                placeholders = ", ".join("?" * len(pending_rows[0]))
                col_sql = f" ({', '.join(qident(c) for c in cols)})" if cols else ""
                con.executemany(
                    f"INSERT INTO {qident(table)}{col_sql} VALUES ({placeholders})",
                    pending_rows)
                row_counts[table] += len(pending_rows)
            pending_key, pending_rows = None, []

        con.execute("BEGIN")
        for stmt in split_statements(text):
            head = stmt[:24].upper()
            if head.startswith("CREATE TABLE"):
                flush()
                table, ddl = convert_create(stmt, stats, indexes)
                con.execute(f"DROP TABLE IF EXISTS {qident(table)}")
                con.execute(ddl)
                tables.append(table)
            elif head.startswith("INSERT INTO"):
                m = re.match(r"INSERT\s+INTO\s+`([^`]+)`\s*(?:\(([^)]*)\))?\s*VALUES\s*(.*)$",
                             stmt, re.I | re.S)
                if not m:
                    raise ValueError(f"unparsable INSERT: {stmt[:120]!r}")
                table = m.group(1)
                cols = tuple(unquote_ident(c) for c in m.group(2).split(",")) \
                    if m.group(2) else None
                rows = parse_values(m.group(3), stats)
                key = (table, cols)
                if key != pending_key:
                    flush()
                    pending_key = key
                pending_rows.extend(rows)
                if len(pending_rows) >= 5000:
                    flush()
                    pending_key = key
            elif head.startswith("DROP TABLE"):
                flush()
                m = re.search(r"`([^`]+)`", stmt)
                if m:
                    con.execute(f"DROP TABLE IF EXISTS {qident(m.group(1))}")
            else:
                stats[f"skipped_{head.split()[0].lower() if head.split() else 'empty'}"] += 1
        flush()
        con.execute("COMMIT")

        index_ok, index_failed = 0, []
        for unique, name, table, cols in indexes:
            try:
                con.execute(
                    f"CREATE {'UNIQUE ' if unique else ''}INDEX {qident(name)} "
                    f"ON {qident(table)} ({', '.join(qident(c) for c in cols)})")
                index_ok += 1
            except sqlite3.Error as e:
                index_failed.append(f"{name}: {e}")
        con.commit()
        con.execute("PRAGMA synchronous=NORMAL")
        con.execute("PRAGMA wal_checkpoint(TRUNCATE)")

        if args.sql_out:
            with open(args.sql_out, "w", encoding="utf-8") as f:
                for line in con.iterdump():
                    f.write(line + "\n")

        print(f"tables created: {len(tables)}")
        print(f"rows inserted: {sum(row_counts.values())}")
        print(f"indexes created: {index_ok}, failed/skipped: {len(index_failed)}")
        for failure in index_failed[:10]:
            print(f"  index skipped: {failure}")
        for key in sorted(stats):
            print(f"  {key}: {stats[key]}")

        if not args.no_verify:
            existing = {r[0] for r in con.execute(
                "SELECT name FROM sqlite_master WHERE type='table'")}
            print(f"integrity_check: {con.execute('PRAGMA integrity_check').fetchone()[0]}")
            print("key table row counts:")
            for t in KEY_TABLES:
                if t in existing:
                    count = con.execute(f"SELECT COUNT(*) FROM {qident(t)}").fetchone()[0]
                    print(f"  {t}: {count}")
                else:
                    print(f"  {t}: MISSING")
            if args.full_counts:
                print("all table row counts:")
                for t in sorted(existing):
                    if t.startswith("sqlite_"):
                        continue
                    count = con.execute(f"SELECT COUNT(*) FROM {qident(t)}").fetchone()[0]
                    print(f"  {t}: {count}")
            print("orphan reference checks (reported, not fatal):")
            for label, sql in ORPHAN_CHECKS:
                needed = set(re.findall(r"FROM\s+(\w+)", sql)) | \
                    set(re.findall(r"JOIN\s+(\w+)", sql))
                if not needed.issubset(existing):
                    print(f"  {label}: skipped (missing {sorted(needed - existing)})")
                    continue
                print(f"  {label}: {con.execute(sql).fetchone()[0]}")
    finally:
        con.close()
    print(f"wrote {args.output} ({os.path.getsize(args.output)} bytes)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
