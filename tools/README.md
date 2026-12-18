# tools

## mysql_to_sqlite.py — SQLite 開發模式 schema 轉換（階段 B2）

把 MySQL／Navicat dump（例如套端的 `182_user.sql`）轉成 SQLite 檔案，
免架 MySQL／MariaDB 即可本機啟動 server 載入 DataTables。
只用 Python 標準庫。

```sh
python3 tools/mysql_to_sqlite.py /path/to/182_user.sql ./lineage-sqlite.db
# 已存在要覆寫加 --force；另產轉換後 SQL dump 加 --sql-out out.sql
```

轉換產物（含營運資料）**不要 commit**。runtime 的 `Config/sql.properties`
切換方式（預設不設就是 MySQL，行為不變）：

```properties
DB_TYPE = sqlite
SQLite_Path = ./lineage-sqlite.db
```

登入與遊戲兩邊共用同一個 SQLite 檔案（`182_user` 本來就是同一庫），
MySQL 的 URL／帳密設定在 SQLite 模式不使用。

### 方言處理

- CREATE TABLE：`ENGINE`／`CHARSET`／`ROW_FORMAT`／table `COMMENT` 丟棄；
  int 家族 → `INTEGER`、`varchar`／`char`／`text`／`enum`／`set` → `TEXT`、
  `float`／`double`／`decimal` → `REAL`、`blob` → `BLOB`、
  `datetime`／`timestamp` 保留型別名（存 ISO 文字，JDBC `getTimestamp` 可解析）；
  `unsigned`／`zerofill`／`COLLATE`／`CHARACTER SET`／欄位 `COMMENT` 移除；
  單欄 PK 的 `AUTO_INCREMENT` → `INTEGER PRIMARY KEY AUTOINCREMENT`；
  `KEY`／`INDEX` 在資料載入後建 `CREATE INDEX`（`UNIQUE KEY` 建 unique index，
  舊資料違反時回報並跳過）；`ON UPDATE CURRENT_TIMESTAMP` 移除；
  zero-date 預設值 → `NULL`；反引號識別字（含中文表／欄名）→ 雙引號。
- INSERT：MySQL 字串跳脫（`\'`、`\\`、`\n`、`\r` 等）還原後以參數綁定寫入；
  zero-date 值（`0000-00-00 00:00:00`）→ `NULL`，避免 JDBC 時間解析出錯；
  數字／`NULL`／hex literal 保留。dump 裡數字多為引號字串，靠 SQLite
  欄位型別親和轉回整數（已驗證 `typeof` 為 integer）。
- `SET`／`LOCK`／條件註解等 statement 跳過並計數回報。

### 驗證輸出

預設跑驗證（`--no-verify` 可關）：`PRAGMA integrity_check`、關鍵表筆數
（accounts／characters／etcitem／weapon／armor／droplist／npc_list／
character_items／spawnlist／clan_data，`--full-counts` 印全部表），以及
孤兒參照檢查——droplist 的 itemId／mobId、characters→accounts、
character_items→characters／物品模板、spawnlist→npc 模板。
孤兒只回報不擋轉換：舊資料本來就有（見 docs/PROGRESS.md B2 紀錄），
`SqliteDatabase` 以 `foreign_keys=OFF` 運行，與 MyISAM 舊行為一致。

已知限制：`enum` 不加 CHECK 約束（只轉 TEXT）；觸發器／stored procedure／
view 不處理（182_user.sql 沒有）。Java 查詢裡的 MySQL 方言
（`SYSDATE()`、`INSERT ... SET`、`VALUE` 單數）不在本 script 範圍，
B2 另以參數化時間與標準語法修正，見 PROGRESS.md。

## flow_db_check.py — 遊戲流程測試串 DB 檢查（階段 F）

配合 `docs/Game_Flow_Test_Plan.md` 的流程測試串，CI Smoke 在 server
listening 後執行：`init` 驗模板表筆數與孤兒參照（droplist 已知孤兒
itemId 131／mobId 6 明確列出容忍、其餘須為 0）並 seed 假測試帳號
`flowtest01` 到 CI 臨時 DB；`verify` 在流程跑完後驗帳號／人物／新手
道具列存在（sqlite 模式人物持久化是已知缺口，加 `--allow-missing-char`
回報 EXPECTED-FAIL）。mysql 模式需 `mariadb` client 在 PATH。

```sh
python3 tools/flow_db_check.py init   --mode sqlite --db ./lineage-sqlite.db
python3 tools/flow_db_check.py verify --mode sqlite --db ./lineage-sqlite.db --allow-missing-char
python3 tools/flow_db_check.py init   --mode mysql --mysql-pass <ci-temp-password>
```
