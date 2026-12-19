# 現代化進度

逐步改、逐步驗證、逐步推。一個改動驗證過就 commit 一次，commit message 寫清楚做了什麼、為什麼、驗證方式。每完成一步更新本文件。

## 版號規則

- 打包用 GitHub Actions 產 jar artifact，搭配 JitPack 發布。
- tag 用字母遞增：`0.0.a`、`0.0.b`、`0.0.c` ……
- `0.0.a` 到 `0.0.z` 之後進位為 `0.a.a`、`0.a.b`、`0.a.c` ……（第二段字母進位、第三段歸 a 重新遞增）。

## 已完成

| 項目 | 做法 | 狀態 | Commit / Run |
|---|---|---|---|
| Reference 比對 | 指紋盤點（VER=182、banner、opcode 表頭）對照公開 L1J 系譜，結論 1.82 商業套端血脈；三代（old_ref／ref／repo）對照確認未脫節不需 rebase | 完成 | `c1b4802`，docs/Reference_Code_Comparison.md、docs/Modernization_Roadmap.md |
| CI 編譯驗證 | GitHub Actions Build workflow，`:GameServer:jar`，jar artifact | 完成 | `4914eec` 起，後續演進見下 |
| Smoke 啟動驗證 | MariaDB service + secret bundle 匯入 182_user.sql + runtime 啟動查 port 2060；本機先跑通（HWID 抽介面 shadow 版、JDBC unix socket、sql.properties Password 鍵名修正） | 完成 | `34c89fc` smoke.yml 進 master；Smoke run 50325014142 success |
| ItemTable 括號 bug 修復 | `ItemTable.java` 4 處 `.intValue()` 接在 void setter 後，原始碼編譯不過，CI 抓出後修正 | 完成 | `0cb24b0`；Build run 50325007597 success |

## 進行中

### A. JDK 17 編譯基線

- 做法：source/targetCompatibility 1.8 → 17；Build workflow matrix JDK 17／21 雙編譯（fail-fast false）；smoke 執行期維持 JDK 21（fat jar 為 Java 21 編譯），最後才升 21。
- 過程：Java 17 source level 拒絕在 `sun.misc` 定義 shim 類別，改直呼 `java.util.Base64` 並刪 shim（行為不變）。
- 狀態：完成。`4386ee7`（基線）＋`4fba8c7`（BASE64 shim 修正），Build run 50326892569，JDK 17 與 21 兩 job 皆 success，jar artifact 各一份。
- 編譯警告：兩 JDK 皆 100 個（javac 預設上限），全為 `[removal]` 類，待後續逐步清理。
- 打包：`b7b8e54` 加 JitPack 設定（maven-publish＋jitpack.yml，JDK 17）；tag `0.0.a`。

### C. 搬 ref 測試類回 repo

- 做法：ref 的 10 個 Java 測試類（皆 main 手動測試、非 JUnit）盤點後搬回 6 個進 `GameServer/src/test`：`ClientSimulation`（模擬客戶端連 2060）、`QuickServer`（最小模擬 server）、`EncryptionCoreTest`（Blowfish 往返）、`AccountLifecycleTest`、`DataMappingStabilityTest`、`DatabaseConcurrencyTest`（後三者需 DB，屬手動整合測試，跑法見 `GameServer/src/test/README.md`）。
- 未搬 4 個：`EncryptionSystemTest`（sun.misc BASE64Encoder 已於階段 A 移除，由 EncryptionCoreTest 取代）、`DbExplorerTest`／`ServerSimulation`／`SqlTest`（DB 探索重複功能，SqlTest 寫死 root 空密碼）。
- CI：Build workflow 加 `compileTestJava` 編譯全部測試類，並實際執行不需 DB/server 的 `runEncryptionCoreTest`；需 DB/server 的只編譯驗證、不在 CI 跑，避免紅燈。
- 狀態：完成。`4436ce6`，Build run 50327796924，JDK 17／21 兩 job 皆 success。tag `0.0.b`。

### E. 連線 probe 測試

- 做法：`GameServer/src/test/java/com/lineage/flow/` 新增 `LineageProtocol`（Mina 線路協定 client 端 codec：uint16le 長度前綴、payload 補齊 8 的倍數、依各方向累計 payload 位元組數為位移的鏈式 XOR；client 加密＝`LineagePacketEncoder.encrypt`、client 解密＝`LineagePacketDecoder.decrypt`，兩者互為反函數。Blowfish 的 `echo.encryptions.Encryption` 在 Mina 路徑未被呼叫，不是線路加密）與 `ConnectionProbe`（精簡 probe，不依賴 server 類別，CI 以 javac 獨立編譯）。
- probe 驗三層：(1) 連上 2060 後 server 主動推的初始封包 `S_ServerVersion`：wire 長度 34（2＋32 補齊 payload）、opcode 0、允許登入 byte 0、SVer/CVer/AVer/NVer 與 `Config` 常數一致；(2) 送 `C_NewCharWin`(67, 騎士) 回 `S_CreateDice`(72) 六圍總和 75（免帳號，隔離驗 codec＋封包分派）；(3) 送登入封包 `C_AuthLogin`(1) 以含空白的密碼觸發字元集拒絕，回 `S_LoginResult`(2) reason 10 `EVENT_PASS_CHECK`（在 DB 存取前拒絕，不建帳號、不碰營運資料）。
- CI：Smoke 雙模式（mysql／sqlite）server listening 後跑 probe，每步 `SMOKE-PROBE-RESULT` annotation，失敗 smoke 紅燈＋`::error::` 指出卡住步驟。
- 狀態：完成。`ca77696`，Build run 50337516240 success、Smoke run 50337523252 雙模式皆 success（annotation 兩邊皆 `SMOKE-PROBE-SUMMARY result=PASS`、initial wire=34 opcode=0、dice sum=75、authlogin reason=10，SMOKE-SUMMARY errorTotal=0 loadLines=104 不變）。tag `0.0.f`。
- 本機驗證：codec 以 Python 模擬兩支 Java 演算法往返驗證＋javac 編譯＋離線向量核對；同封包序列以 Python client 對本機 SQLite 模式 server 實跑通過（Java probe 本機因 VM Java loopback TCP 被擋改在 CI 跑）。未驗證：真客戶端、packet_crypt=true 的 XOR 表模式（出貨設定為 false，probe 假設 false，開啟時初始封包檢查會大聲失敗）。

### F. 遊戲流程測試串

- 盤點與計畫：`docs/Game_Flow_Test_Plan.md`。協定結論：Mina 框格式 uint16le 長度＋8 補齊、鏈式 XOR 以各方向累計 payload 為位移（非 Blowfish，`Encryption` 在 Mina 路徑未被呼叫）；encoder 有 dummy opcode 51 注入、創角中間插 HP/MP 包，讀取須收集到目標 opcode；`OpcodesClient` 負值 opcode 在 `ClientUseOP` 的 `& 0xff` switch 永遠不命中（`C_ServerVersion`／自動登入為死路，未修）；同 IP 10 秒連線 ≥5 被擋，CI 每 leg 只開 probe＋flow 兩條。
- 測試串（`flow.GameFlowTest`＋`tools/flow_db_check.py`，CI Smoke probe 後執行，前階失敗後階 SKIP 並指出卡住階段）：a-db 模板表筆數（etcitem 2548／weapon 167／armor 402／droplist 4724／npc_list 1483／spawnlist 8316）＋孤兒參照（droplist.itemId 131、mobId 6 已知孤兒明確列出容忍、其餘 0）＋seed 假測試帳號 `flowtest01` 到 CI 臨時 DB；a-init server log 載入 104 行／掉落 549／ERROR 0；b-connect 初始封包；c-login 登入→公告→人物列表 0 隻；d-create 擲骰總和 75→創 `FlowHero`；e-list 列表 1 隻＋CharPacks（驗人物列真持久化，創角回應先於 DB 寫入、不能只看回應）；f-enter 進遊戲封包群（EnterGame＋OwnCharStatus／MapID／OwnCharPack）；g-db-verify 帳號／人物／新手道具列。
- 結果：mysql 全串 PASS（f-enter 47–51 包、opcode 集合含 7/11/12/40，g-db-verify 人物＋17 件新手道具）；sqlite 到 d-create PASS、e-list EXPECTED-FAIL、f-enter SKIP、g-db-verify EXPECTED-FAIL——人物／道具寫入走 MySQL `INSERT ... SET` 方言（B2 已知缺口、B3 處理），回應層創角 OK 但 characters 0 列，明確標記不假過，B3 修好時 runner 印 UNEXPECTED-PASS 提醒更新預期。
- 本串抓到的真 bug：`LineagePacketDecoder` 未擋長度 byte 切段，TCP 只到 1 byte 時 underflow 經 exceptionCaught 關連線，CI 前幾輪隨機卡 f-enter／d-create（Smoke 50338456865／50338974194）；修 decoder `remaining()<2` 等下一段（進 overlay）＋測試 client 整框單次 write（`b799134`），真客戶端切段同樣受惠。
- CI 過程：`1fede20` 首跑 sqlite 綠、mysql 卡 f-enter；annotation 合併修正 `77f6693`（GitHub 每 step annotation 上限會默默丟棄逐行 FLOW）；診斷 annotation `430e9d5`／`5a46c44` 兩輪 Smoke 皆 success；decoder 修復後 Build run 50340177759 success、Smoke run 50340184118 雙模式 success（mysql FLOW-SUMMARY PASS、sqlite EXPECTED-FAIL e-list，SMOKE-SUMMARY errorTotal=0 loadLines=104 不變）。tag `0.0.g`。
- 未驗證：真客戶端、進遊戲後操作（移動／聊天／戰鬥）、packet_crypt=true、負值 opcode handler、sqlite 人物持久化（待 B3）。

## 待辦

### B. DatabaseFactory 抽介面

- B1（完成）：新增 `com.lineage.db.Database` 介面（`getConnection`／`shutdown`），`DatabaseFactory`／`DatabaseFactoryLogin` 實作之，`get()` 回傳介面型別，c3p0 連線池藏在實作內。545 個呼叫點皆為 `get().getConnection()`，呼叫端零改動；不改 SQL、設定格式、連線行為。`e3af0ef`，Build run 50328332579（JDK 17／21 皆 success）、Smoke run 50328592091 success。tag `0.0.c`。
- B2（完成）：SQLite 開發模式。tag `0.0.e`。
  - 設計（`fb1cba4`）：`sql.properties` 加 `DB_TYPE=mysql|sqlite`（預設 mysql，未設時 Driver 含 sqlite 亦判 sqlite）與 `SQLite_Path`（預設 `./lineage-sqlite.db`）。`com.lineage.db.Databases` 依 DB_TYPE 建實作：`C3p0Database`（兩 Factory 原本複製的連線池邏輯合併，行為不變）或 `SqliteDatabase`（`org.xerial:sqlite-jdbc:3.49.1.0`、WAL＋busy_timeout 5s、foreign_keys OFF 對齊 MyISAM、每次取連線開新連線、開啟失敗 fail-fast 不無限重試）。`DatabaseFactory`／`DatabaseFactoryLogin` 改薄委派單例，呼叫端零改動；SQLite 模式登入與遊戲共用同一檔（182_user 本為同一庫）。
  - Schema 轉換（`585e9d4`）：`tools/mysql_to_sqlite.py`（Python 標準庫、輸入輸出路徑參數化，說明見 `tools/README.md`），轉換產物與營運資料不 commit。方言處理：型別映射（int 家族→INTEGER、varchar/char/text/enum/set→TEXT、float/double/decimal→REAL、blob→BLOB、datetime/timestamp 保留存 ISO 文字）、單欄 PK 的 AUTO_INCREMENT→`INTEGER PRIMARY KEY AUTOINCREMENT`（81 欄）、ENGINE/CHARSET/COMMENT/unsigned/ON UPDATE 移除、KEY→載入後 CREATE INDEX（53 個全成功）、反引號與中文識別字→雙引號、MySQL 字串跳脫還原後參數綁定、zero-date→NULL。182_user.sql 實轉：165 表、162,233 列、integrity_check ok；etcitem 2548／weapon 167／armor 402／droplist 4724／npc_list 1483／spawnlist 8316，accounts／characters／character_items／clan_data 皆 0（未營運狀態），與 MariaDB smoke 筆數一致。
  - 完整性／孤兒參照（轉換 script 預設輸出，唯讀回報不擋轉換）：droplist.itemId 不在 etcitem/weapon/armor 共 131 列（82 個 distinct id）、droplist.mobId 不在 npc_list/npc_monster 共 6 列（mobId=0 五列＋1 列）；characters→accounts、character_items→characters／物品模板、spawnlist→npc 模板皆 0。屬舊資料既有孤兒，載入未因此失敗（掉落載入 549 組與 MySQL 相同）。
  - 載入路徑方言修正（`6c48283`）：`AuctionBoardTable` 的 `(Timestamp) rs.getObject("deadline")` 在 SQLite 回傳 String 拋 ClassCastException（非 SQLException，逃出 load 中斷 initialize、port 未開且 JVM 被 timer thread 吊住），改 `rs.getTimestamp`，MySQL 行為不變。本步只修載入路徑；runtime 寫入的 MySQL 方言（`INSERT ... SET` 約 50 處、`SYSDATE()` 14 處、單數 `VALUE` 8 處，分布 RecordTable／IpTable／Log*Table／AccountTable 等）未動，SQLite 模式下寫入路徑仍會失敗，留 B3 抽 Repository 時一併參數化。
  - 本機驗證：轉換產出 SQLite DB＋runtime 副本切 DB_TYPE=sqlite＋patch jar＋overlay（D+B2 類別，factory 的 get() 回傳型別以 sed 橋接 bundle descriptor，與 CI 同法）JDK21 啟動：104 項 DataTables 載入 log（與 MySQL smoke 相同項數、關鍵筆數一致）、道具 2548+167+402、掉落 549、拍賣公告 58、開機完成、Mina port 2060 listening、Python 連線收到 34 bytes 初始封包（首 byte 0x22，與 MySQL 相同）、ERROR log 0 條、SIGTERM 乾淨關閉。唯一例外輸出是既有缺表 `custom_gem_hole_armor_data`（182_user.sql 本無此表，MySQL 模式同樣缺、只是例外文字不含 ERROR 字串）。
  - CI（`1d77d67`／`d640c8d`／`ff0f13c`）：Smoke 改 matrix 雙模式（mysql／sqlite，sqlite leg 以 tools script 轉 bundle dump、annotation 印轉換筆數與孤兒檢查），overlay 擴充 D+B2 類別，MySQL leg 同時回歸驗證新 C3p0Database 委派路徑。Build runs 50333778276（fb1cba4）／50334064038（585e9d4）／50334623901（6c48283）／50334871106（1d77d67）JDK 17／21 皆 success；Smoke runs 50334881828／50335289000／50335632557（ff0f13c）雙模式皆 success，最終 annotation 兩邊皆 `SMOKE-SUMMARY errorTotal=0 blessError=0 mapObstacleError=0 loadLines=104`、droplist 549；Build run 50335625265（ff0f13c）亦 success。
  - 未驗證：SQLite 模式 runtime 寫入（建角、存檔、交易等 INSERT ... SET 路徑，見上）、真客戶端登入、source-built 完整 runtime（仍 bundle＋overlay，完整 shadowJar 留後續階段）、Windows 上 SQLite_Path 路徑行為。
- B3（進行中）：動手前先三輪獨立掃描評估（繼承／singleton／DataTable-SQL 邊界），結論與凍結定案見 `docs/Architecture_Assessment.md`。要點：繼承最深 3 層、耦合主因是 `L1PcInstance` fan-in（1,351 檔）與 singleton 入口（3,204 呼叫點），皆非 B3 範圍；Repository 形狀其實已存在（`lock/*Reading` 門面→`storage/*Storage` 介面 46 個→`sql/*Table` 實作），不重抽、不新增介面。B3-1 只清寫入方言讓 SQLite 流程全串 PASS（已完成，見下）；B3-2 SQL 漏網收斂已完成（見下）；B3-3 根層 DataTable 補介面已授權並完成（見下）。
  - B3-1 完成：評估文件 `cdfaf2d`（Build run 50343076076 success）；方言清理 `6fd189d`——`INSERT INTO ... SET` 50 處→`INSERT INTO t (cols) VALUES (...)`、單數 `VALUE` 8 處→`VALUES`、`SYSDATE()` 14 處→`CURRENT_TIMESTAMP`，共 47 檔（datatables/sql 38、datatables 根層 8、storage/mysql 1），參數個數／順序不變（script 逐處核對 `?` 數、全部 INSERT 以 SQLite dummy schema 實跑語法、overlay 類別對 bundle jar 本機編譯通過）。CharacterQuestTable 動態 note 欄改兩種標準寫法。流程測試移除 sqlite e-list/g-db-verify EXPECTED-FAIL 預期，雙模式皆全串 PASS 預期；smoke overlay 加入全部改動類別＋7 個 source-only mapper。CI：Build run 50343329102 success（JDK 17／21）、Smoke run 50343342258 雙模式 success——mysql 與 sqlite 皆 a-db→f-enter 全 PASS（sqlite e-list charAmount=1 FlowHero、f-enter 43 包含 opcode 7/11/12/40，FLOW-SUMMARY result=PASS；SMOKE-SUMMARY errorTotal=0 loadLines=104 不變）。tag `0.0.h`。未驗證：真客戶端、進遊戲後操作寫入（交易／倉庫等方言已清但未逐路徑實跑）、CURRENT_TIMESTAMP 在 SQLite 為 UTC 文字與 MySQL 本地時間的時區差（log 類欄位）。
  - B3-2 完成：盤點文件 `125370b`（`docs/B3-2_SQL_Leak_Inventory.md`＋評估定案修訂）——非資料層（datatables/storage/db 外）活碼 SQL 實測 32 檔／69 處（prepareStatement 64＋createStatement 5，註解死碼不計），定案估約 20 檔少算 bless/clan/hole/mina/GameServer/IdFactory/C_CommonClick/L1CheckPcItem/L1PcOtherList/L1QueryUtil。逐處評估後無一處搬入 Storage：唯讀設定載入 21 檔同根層 DataTable 形狀（補介面屬 B3-3）、功能內嵌寫入 5 檔（CustomBaccarat／CustomTaiwanMahjong／CustomPlayerShopByNpc／Drop_limit／GameServer 啟動重置）需先拆功能邊界且無既有介面可搬、執行期唯讀查詢 6 檔搬移需新介面；皆留原地並在盤點文件逐檔記錄理由，SQL 原已參數化／標準寫法，方言殘留複掃 0（反引號引用 SQLite 相容不改）。實作 `e72d48c` 修實際缺陷：`L1Search` 12 處玩家名稱串接 `LIKE '%…%'` 改 `LIKE ?` 綁定（`%` 萬用行為不變、引號不能注入）、`com/william` 5 檔 createStatement 統一 PreparedStatement；改動 6 類進 smoke overlay，本機先對 bundle jar 編譯通過。CI：Build run 50344234312 success（JDK 17／21）、Smoke run 50344240765 雙模式 success——mysql 與 sqlite 皆 a-db→g-db-verify 全 PASS（FLOW-SUMMARY result=PASS 兩邊、SMOKE-SUMMARY errorTotal=0 loadLines=104 不變）。tag `0.0.i`。未驗證：L1Search GM 指令實跑（流程測試不觸發，僅編譯覆蓋）、功能內嵌寫入路徑（百家樂／推筒子／玩家商店）實跑。順帶記錄資料層內兩處小不一致（MailTable 一處 int 串接、ItemUseTable 一處 createStatement）不在本步範圍，見盤點文件。
  - B3-3 完成：重掃定數 `52aeaa6`（根層 74 類無一 implements 介面、含寫入 SQL 26 類；零使用者 mapper 實測 11 個非先前估約 13；截圖 docs/1-3.PNG 映射核對：51 個 Table 全存在，32 根層、19 在 sql/ 已有 storage 介面覆蓋，模組歸屬無誤，詳見 Architecture_Assessment 文末）。補介面 `d156023`：25 類實例型寫入者比照 storage/*Storage 形狀補介面（公開實例方法全集），實作只加 implements，`get()` 回傳維持具體類避免 bundle descriptor 破壞；InnKeyTable 純 static 不補。Build run 50352185178 success、Smoke run 50352455302 雙模式 success。清理 `45ccef7`：刪零使用者 mapper 11 個（Bank/Castle/Doll/Drop/Event/House/MapData/Quest/Shop/Town/Trap）＋smoke overlay 清單同步移除 DropMapper 行。Build run 50353013722 success、Smoke run 50353275955 雙模式 success。tag `0.0.j`。未驗證：呼叫端宣告改介面型別（逐步遷移，未做）、真客戶端。
  - 退路分支：`preserve/pre-b3-dialect` 指向方言清理前標準版（`1cf0cd8`＝tag `0.0.g`）並已 push，B3 任何一步出問題可整段退回；每步以 `git diff preserve/pre-b3-dialect --stat` 核對改動範圍。

### D. 修地圖／bless 小錯誤

- 狀態：完成。tag `0.0.d`。Build run 50332781089（JDK 17／21 success）、Smoke run 50332787282 success，smoke annotation `SMOKE-SUMMARY errorTotal=0 blessError=0 mapObstacleError=0`（修前 15 條 ERROR：14 地圖＋1 bless）。
- droplist 缺 `bless`（`73542b7`）：判斷為 code 未容錯舊 schema——`182_user.sql` 的 droplist 無 bless 欄位（套端舊版 182.sql／3c_src／dex352-1／min363 皆無），`rs.getInt("bless")` 第一列就拋 SQLException，整表掉落載入 0 筆（不只是 log 噪音）。修法：`DropTable` 先查 ResultSet metadata，缺欄預設 bless=0 並一行 WARN；0 為中性值（`SetDrop` 僅 bless>0 時強制物品 bless=0），物品保留模板 bless。`DropMapper` 同步防護。未改 bundle／schema；日後 DB 若加欄位照舊讀取。驗證：smoke `載入掉落物品資料數量: 549`（修前 0）。
- 14 張地圖障礙數據異常（`054683e`）：判斷為資料缺失、非解析 bug——MapsTable 定義 176 張圖，套端 `runtime/maps` 缺 131–139、307–309、400、800 共 14 個 `<id>.txt`（整包搜尋無副本）。不硬造障礙資料、不 commit maps 資料；code 改為缺檔彙總一行 WARN 列出缺圖清單，其餘解析錯誤仍 ERROR 並附 exception。影響：該 14 張圖維持舊行為全 0 tile＝全域不可通行，待取得原圖檔再補資料。
- Smoke 驗證方式調整（`1833941`／`1696442`／`ef2dc6e`）：smoke 原本只跑 bundle 預編 fat jar，source 修復驗不到。曾試把 source-built jar 放 classpath 前面，撞上 B1 的 binary incompatibility（`DatabaseFactory.get()` 回傳型別改為 `Database` 介面，bundle-only 類別以舊 descriptor 呼叫，`NoSuchMethodError`，Smoke run 50332181860）；改為 overlay：只把本階段修的類別（DropTable／DropMapper／RowMapper／TextMapReader）以 bundle jar 為 classpath 編譯後放前面，descriptor 與受測 runtime 對齊。後續階段要 smoke 覆蓋更多類別時擴充 overlay 清單；完整 source-built runtime（shadowJar＋非 source 類別盤點）留待後續階段。

### 實體拆解試做（絞殺者模式，進行中）

- 討論文件 `docs/Entity_Decomposition_Discussion.md`（`6949cab`）：量測數字、使用者疑問（上層拆崩繼承、下層拆改千參照）、絞殺者方案（內部抽零件→參照端換小介面→繼承最後；先純邏輯、再狀態、最後繼承）。
- 第一輪 `a8aa68d`：`getEr()` → `PcCombatStats.er`，L1PcInstance 7,671→7,639 行，PcCombatStatsTest CI 執行 PASS，Build 50353897776／Smoke 50354291021 雙模式 success。
- 第二輪 `c42aab5`：HP/MP 回復判定 → `PcRegenRules`，7,639→7,610 行，PcRegenRulesTest PASS。過程 Build JDK21 job 兩次因未使用 Android plugin 解析失敗（50354770014／50355200504，同 commit JDK17 綠），以移除 root 未使用 plugin alias 修復 `7330feb`，Build 50355588318 雙綠。
- 第三輪 `8e97094`：正義值階級 → `PcLawfulTier`，PcLawfulTierTest 區間邊界 PASS，Smoke 50356160130 雙模式流程全串 success。tag `0.0.k`。累計 L1PcInstance -61 行，外部介面零改動。下一輪候選：背包負重純計算、技能冷卻判定；傷害減免屬狀態零件階段。

### G. 原始碼編譯 runtime（完成，tag `0.0.l`）

- 盤點 `docs/Source_Built_Runtime_Inventory.md`（`b14c77a`）：bundle fat jar 23,925 class、top-level 13,469，僅 1,955 有 source；非 source 11,514 幾乎全第三方（Kotlin/Ktor/Room/JavaFX 等 source 未 import 的舊實驗相依）。com.lineage 非 source 僅 6 個：4 個同檔 package-private 類＋2 個無參照 Room 實驗殘留，source 完整不缺類。shadowJar 設定（Main-Class manifest、mergeServiceFiles、簽名排除、-all classifier），Build workflow 加跑 shadowJar，Build run 50357230721 success。
- LicenseChecker 抽進 source（`0c2347e`）：介面＋HwidLicenseChecker（原行為）＋LicenseCheckers 工廠進 repo，Server.main 改走介面；dev 放行實作仍只在 patch jar，工廠反射載入、缺席 fallback HWID。Build run 50357666856 success。
- Smoke 改跑 source jar（`3fbadc3`）：workflow 建 shadowJar、刪 bundle GameServer.jar（bundle 只供 Config/Data/maps 資料）、classpath 改 GameServer-source.jar 在前 patch 在後，overlay 步驟整段移除。首跑 Smoke 50357883611 雙模式 server 起得來、probe PASS，但 a-init loadLines=1 失敗——抓到真 bug：logback 1.2.13 綁 SLF4J 1.7，SLF4J 2.0 找不到 provider，commons-logging 輸出全被丟棄（bundle 帶真 log4j 掩蓋至今）。修 `db605ee` logback 升 1.5.13。
- 驗證：Build run 50358358781 success（JDK 17/21）；Smoke run 50358365609 雙模式 success——source jar 31M/9,371 class，兩邊 SMOKE-SUMMARY errorTotal=0 loadLines=105、droplist 549、probe PASS、流程 a-db→f-enter 全 PASS。overlay 機制淘汰，之後每步改寫 CI 驗的是全部 source 編譯產物。未驗證：真客戶端、進遊戲後操作。

- 第四輪 `05da7f7`：背包最大負重 `getMaxWeight()` → `PcWeightRules`，L1PcInstance 7,610→7,592 行，PcWeightRulesTest 6 邊界值 PASS，Build 50359030021／Smoke 50359035243 雙模式 success。
- 第五輪 `f79d631`：技能冷卻判定（C_UseSkill／L1SkillUse／隱身延遲／skillHardDelay）→ `PcSkillCooldownRules`，L1PcInstance 7,592→7,593 行（+1 import，判定集中非瘦身），PcSkillCooldownRulesTest 11 邊界值 PASS，Build 50359595764／Smoke 50359601968 雙模式流程全串 success。tag `0.0.m`。累計 L1PcInstance 7,671→7,593（-78）。

### H. 網路邊界（完成，tag `0.0.n`）

- H-1 盤點與決策 `62d7198`（`docs/Network_Boundary_Assessment.md`）：Mina 為唯一活路徑（`org.apache.mina` 6 檔 20 處、啟動 `GameServer.java:471`、codec/handler/`toSender` 全走 Mina）；netty 3 為死路徑且已壞（`org.jboss.netty` 6 檔 26 處、`LineageServer.load()` 註解、包外零參照、`ClientExecutor` netty 成員只被 netty 包使用、`toSender` 只寫 Mina session 故取消註解也送不出包）；Blowfish 未在線路上（只剩 `_keys` 欄位無呼叫者＋測試），本階段不動。Build run 50412270088 success、Smoke run 50412276685 雙模式 success。
- H-2 codec 抽介面 `799b90c`：新包 `com.lineage.network`——`PacketCodec` 介面（`dummyPayloadBefore`／`encrypt`／`decrypt`／`frame`／`unmaskLengthByte`／`unmaskPayload`，純 `byte[]`＋累計位移傳入傳出，不依賴 Mina/netty/`ClientExecutor`）＋`ChainedXorPacketCodec` 實作（演算法原樣搬移，含 packet_crypt `(i+2)%10` 與 dummy 門檻 `sendOffset%256` 等既有行為；dummy opcode 字面值註解對照 `OpcodesServer` 避包循環）；Mina encoder/decoder 改薄 adapter 委派，計數器仍存 `ClientExecutor`。新增 `PacketCodecTest`（固定向量＋往返＋連續鏈＋frame/dummy/遮罩）進 CI Build。Build run 50412818947 success（JDK 17/21，含 PacketCodecTest）、Smoke run 50412825228 雙模式 probe＋流程全串 success。
- H-3 netty 退場 `29ab92d`：刪 `com.lineage.netty` 5 檔 635 行、`ClientExecutor` netty 成員（Channel/ChannelBuffer 欄位、`update(Channel)`、`getBuffer()`、`getSocket()`、無參數建構子）、兩處註解死呼叫，移除 `io.netty:netty:3.6.2.Final` 相依（shadowJar 不再打包 netty 3）；grep `org.jboss.netty`／`com.lineage.netty`／`io.netty` 於 src/build/workflows 零殘留。未動 `GameServer/libs/*.jar` 與根層 stub 目錄（不參與建置）、Blowfish。Build run 50413254589 success、Smoke run 50413262409 雙模式 success。
- 未驗證：真客戶端、packet_crypt=true 實機（遮罩邏輯保留並單元往返驗證）、進遊戲後操作。後續換傳輸層（netty 4／Ktor CIO）只需在 `PacketCodec` 後寫新 adapter。

### 實體拆解續輪（第六輪完成，tag `0.0.o`）

- 第六輪傷害減免狀態零件：設計 `3db94a8`（五欄清單、讀寫者、介面形狀、生命週期，見 Entity_Decomposition_Discussion 第六輪設計節）→ 抽取 `6104090`：`PcArmorModifiers`（Serializable、每 Pc final 一份），舊方法轉呼叫、外部零改動，Armor1 i/100 vs Armor2 原始值單位不對稱原樣保留，>10 隨機門檻用既有 static _random 傳入。L1PcInstance 7,592→7,538 行（累計 7,671→7,538，-133）。PcArmorModifiersTest 19 邊界值 PASS。CI：Build 50415525780（JDK 17/21）／Smoke 50415529338 雙模式流程全串 success。過程：Smoke 兩跑因 Maven Central 429 失敗（smoke 無 Gradle cache），`d7eafea` 補 cache 後 Build 50415232314／Smoke 50415236968 success。
- 第七輪經驗懲罰/恢復比率表 `5ed4b70`：`PcExpPenaltyRules` 純函數（level+needExp→exp），兩表低等級不對稱原樣保留；L1PcInstance 7,538→7,462（累計 -209），PcExpPenaltyRulesTest 23 邊界值 PASS，Build 50416377445／Smoke 50416381125 雙模式 success。tag `0.0.p`。
- 第八輪屬性抗性係數 `e43012f`：`PcElementalResistRules` 純函數，係數 <=0 不套用的既有行為保留鎖定；L1PcInstance 7,462→7,449（累計 7,671→7,449，-222），PcElementalResistRulesTest 17 邊界值 PASS，Build 50417283020／Smoke 50417287696 雙模式 success。tag `0.0.q`。
- 第九輪 PK 正義值懲罰公式 `bccb3ff`：`PcPkLawfulRules` 純函數，死亡處理兩段重複公式合一，fightPc 段被害者 pinkName 歸零、寵物段無此步的不對稱以雙入口保留；L1PcInstance 7,449→7,415（累計 7,671→7,415，-256），PcPkLawfulRulesTest 22 邊界值 PASS，Build 50418213912（JDK 17/21）／Smoke 50418818463 雙模式流程全串 success。tag `0.0.r`。
- 長期順序定案（2026-12-19 使用者定案）：先 Java 逐步全部拆解驗證（實體零件、參照端小介面、singleton 背後介面、模組化邊界，每步驗證）；全部拆完、架構化、現代模組化、穩定通過測試後才轉 Kotlin，J Kotlin 進場延後到拆解完成之後。拆解全程剩餘清單（大類別行數／參照檔數）與約 85–150 輪估計見 docs/Modernization_Roadmap.md 文末。
- 第十輪命中/傷害/弓系狀態零件：設計 `55c0fce`（四欄清單、讀寫者、介面形狀，見討論文件第十輪設計節）→ 抽取 `9fdf385`：`PcArmorOffenseModifiers`（Serializable、每 Pc final 一份），舊方法轉呼叫、外部零改動。L1PcInstance 7,415→7,412（累計 7,671→7,412，-259）。PcArmorOffenseModifiersTest 15 邊界值 PASS。CI：設計步 Build 50419866263／Smoke 50420045172；抽取步 Build 50420452546（JDK 17/21）／Smoke 50420672511 雙模式流程全串 success。tag `0.0.s`。
- 第十一輪連續魔法減傷表 `ed5d53d`：邊界掃描確認（static 表僅 isMagicDamager 使用、load() 唯一呼叫者 GameServer、_oldTime 無外部存取）後抽 `PcMagicDamageReductionRules`，表與公式逐字、時間狀態與入口留 L1PcInstance；L1PcInstance 7,412→7,396（累計 7,671→7,396，-275），PcMagicDamageReductionRulesTest 18 邊界值 PASS，Build 50421679601（JDK 17/21）／Smoke 50421880233 雙模式流程全串 success。tag `0.0.t`。
- 第十二輪負重狀態組 `87ee01b`：`PcWeightState`（_weightUP 比例＋_weightReduction＋original Str/Con 減重，reset 仍走 L1PcOriginal 計算後 set 回零件），L1PcInstance 7,396→7,376（累計 7,671→7,376，-295），PcWeightStateTest 15 邊界值 PASS，Build 50440441345（JDK 17/21）／Smoke 50440443871 雙模式流程全串 success。tag `0.0.u`。
- 第十三輪套裝/鄰近 modifier 組 `9d1e4c1`：`PcSetModifiers`（_magic_modifier_dmg＋_dmgDown＋_evasion＋_expadd；set_dmgDown 賦值、set_evasion/set_expadd 累加的不一致原樣保留），L1PcInstance 7,376→7,348（累計 -323），PcSetModifiersTest 16 邊界值 PASS，Build 50440996783（JDK 17/21）／Smoke 50440999428 雙模式流程全串 success。tag `0.0.v`。
- 第十四輪機率 modifier 組 `1d8fc06`：`PcChanceModifiers`（dmgAdd/dmgDowe 擲骰判定，roll 回 Integer 保留 doll 副作用時機），L1PcInstance 7,348→7,323（累計 -348），PcChanceModifiersTest 13 邊界值 PASS，Build 50441572554（JDK 17/21）／Smoke 50441576414 雙模式流程全串 success。tag `0.0.w`。
- 第十五輪 original 能力補正組 `f02afcf`：`PcOriginalStats`（19 欄，BowHitup 疊加怪癖保留，public _originalHpr/Mpr 不動），L1PcInstance 7,323→7,224（累計 -447），PcOriginalStatsTest 40 邊界值 PASS，Build 50442246660（JDK 17/21）／Smoke 50442249834 雙模式流程全串 success。tag `0.0.x`。
- 第十六輪 base 能力組 `a3a76ff`：`PcBaseStats`（14 欄＋clamp 公式，六圍上限 254、MaxMp short 繞回怪癖保留），L1PcInstance 7,224→7,084（累計 -587），PcBaseStatsTest 41 邊界值 PASS，Build 50442717450（JDK 17/21）／Smoke 50442720893 雙模式流程全串 success。tag `0.0.y`。
- 第十七輪 regen 狀態組 `1a79fd6`：`PcRegenState`（hpr/mpr true 值、hpr_add、regen active/type/state，死欄位照搬），L1PcInstance 7,084→7,061（累計 -610），PcRegenStateTest 30 邊界值 PASS，Build 50443250372（JDK 17/21）／Smoke 50443253031 雙模式流程全串 success。tag `0.0.z`。（更正第十二～十四輪測試數為 15/16/13。）
- 第十八輪 ghost 狀態組 `d332949`：`PcGhostState`（鬼魂旗標/時間/canTalk/reserve＋保存座標），L1PcInstance 7,061→7,053（累計 -618），PcGhostStateTest 21 邊界值 PASS，Build 50443810296（JDK 17/21）／Smoke 50443813661 雙模式流程全串 success。tag `0.a.a`。
- 第十九輪 teleport 目的地組 `ed16464`：`PcTeleportState`，L1PcInstance 7,053→7,052（累計 -619），PcTeleportStateTest 12 邊界值 PASS，Build 50444363435（JDK 17/21）／Smoke 50444366523 雙模式流程全串 success。tag `0.a.b`。
- 第二十輪 doll 計時組 `1b18629`：`PcDollTimerState`，L1PcInstance 7,052→7,045（累計 -626），PcDollTimerStateTest 23 邊界值 PASS，Build 50444906436（JDK 17/21）／Smoke 50444909864 雙模式流程全串 success。tag `0.a.c`。
- 第二十一輪 chat 組 `98d7ca5`＋測試修正 `117fd11`：`PcChatState`（頻道接收旗標＋洗畫面判定，間隔以第一則為基準），L1PcInstance 7,045→7,026（累計 -645；本批十二～二十一輪 -370），PcChatStateTest 24 邊界值 PASS，Build 50445706398（JDK 17/21）／Smoke 50445709844 雙模式流程全串 success。tag `0.a.d`。
- 第二十二輪 fishing/cooking 組 `5545fc8`：`PcFishingCookingState`（_isFishing/_fishX/_fishY 初始 -1＋_cookingId/_dessertId；setFishing flag=false 座標照寫不歸 -1），L1PcInstance 7,025→7,017（wc -l，累計 -654），PcFishingCookingStateTest 17 邊界值 PASS，Build 50447328400（JDK 17/21）／Smoke 50447482231 雙模式流程全串 success。tag `0.a.e`。
- 第二十三輪 renwu 任務計數組 `b6bed5c`：`PcRenwuState`（_renwu1..5；無 setrenwu5、_renwu5 恆 0 的不對稱保留），L1PcInstance 7,017→7,015（累計 -656），PcRenwuStateTest 14 邊界值 PASS，Build 50448085677（JDK 17/21）／Smoke 50448229473 雙模式流程全串 success。tag `0.a.f`。
- 第二十四輪正義/邪惡守護旗標組 `098d523`：`PcGuardianState`（_jl1..3/_el1..3；guardianIndex 優先序與 clearFirstActive 一次只清一個的 else-if 鏈逐字，封包留原處），L1PcInstance 7,015→6,986（累計 -685），PcGuardianStateTest 20 邊界值 PASS，Build 50448834173（JDK 17/21）／Smoke 50448974454 雙模式流程全串 success。tag `0.a.g`。
- 第二十五輪 rocksPrison 計時組 `6e26c17`：`PcRocksPrisonState`（_rocksPrisonActive 死欄位照搬＋Time/Time2/Time3），L1PcInstance 6,986→6,985（累計 -686），PcRocksPrisonStateTest 13 邊界值 PASS，Build 50449526677（JDK 17/21）／Smoke 50449676030 雙模式流程全串 success。tag `0.a.h`。
- 第二十六輪 spr 封包時間組 `4300210`：`PcSprTimeState`（move/attack/skill 三時間戳；速度判定留呼叫端，現為註解死碼），L1PcInstance 6,985→6,985（累計 -686，邊界隔離輪），PcSprTimeStateTest 10 邊界值 PASS，Build 50450296490（JDK 17/21）／Smoke 50450484788 雙模式流程全串 success。tag `0.a.i`。
- 第二十七輪 private shop 組 `fe6a28d`：`PcPrivateShopState`（sell/buy 清單＋shopChat＋商店/交易旗標＋partners 計數；清單與 shopChat 回傳本體、setShopChat 換參照不複製），L1PcInstance 6,985→6,979（累計 -692），PcPrivateShopStateTest 20 邊界值 PASS，Build 50451118099（JDK 17/21）／Smoke 50451308958 雙模式流程全串 success。tag `0.a.j`。
- 第二十八輪 trade 組 `fd60af6`：`PcTradeState`（tradeID/tradeOk/trade_items；add 上限 size==16 判定、清單回傳本體可繞過上限、get_trade_clear 不動 tradeOk，怪癖逐字保留），L1PcInstance 6,979→6,974（累計 -697），PcTradeStateTest 14 邊界值 PASS，Build 50451872813（JDK 17/21）／Smoke 50452035638 雙模式流程全串 success。tag `0.a.k`。
- 第二十九輪 mazu 組 `ea33067`：`PcMazuState`（_mazu/_mazu_time；2400 秒到期判定留呼叫端），L1PcInstance 6,974→6,975（累計 -696，邊界隔離輪），PcMazuStateTest 9 邊界值 PASS，Build 50452558119（JDK 17/21）／Smoke 50452728490 雙模式流程全串 success。tag `0.a.l`。
- 第三十輪 adven/highLevel/bonus/elixir 組 `7b4d7f1`：`PcAdvenStatsState`（五欄原值存取；highLevel 只升不降在呼叫端、零件不強制），L1PcInstance 6,975→6,973（累計 -698），PcAdvenStatsStateTest 15 邊界值 PASS，Build 50453444796（JDK 17/21）／Smoke 50453595163 雙模式流程全串 success。tag `0.a.m`。
- 第三十一輪 profile 雜項組 `8c15041`：`PcProfileState`（elfAttr/expRes/partnerId/onlineStatus/homeTownId/contribution/hellTime/banned/food 九欄；set_food 只夾上限 225、addContribution 累加 synchronized 留舊方法），L1PcInstance 6,973→6,964（累計 -707；本批二十二～三十一輪 7,025→6,964，-61，零件 21→31 個），PcProfileStateTest 28 邊界值 PASS，Build 50454267705（JDK 17/21）／Smoke 50454412725 雙模式流程全串 success。tag `0.a.n`。
- 第三十二輪掛機組 `e536be5`：`PcGuajiState`（十三欄原值存取無夾取；_pvp 非掛機留原處），L1PcInstance 6,964→6,954（累計 -717），PcGuajiStateTest 31 邊界值 PASS，Build 50455685780（JDK 17/21）／Smoke 50455689206 雙模式流程全串 success。tag `0.a.o`。
- 第三十三輪 board 留言組 `1336d0f`：`PcBoardState`（初始 null 原值存取），L1PcInstance 6,954→6,955（累計 -716，邊界隔離輪），PcBoardStateTest 9 邊界值 PASS；首跑 Build 50456342239 JDK17 因 Maven Central 429 紅（JDK21 綠、Smoke 50456344966 success），空 commit `2b90cb8` 重觸發 Build 50456580020（JDK 17/21）／Smoke 50456582918 雙模式流程全串 success。tag `0.a.p`。
- 第三十四輪 temp_adena 組 `98f3ce0`：`PcTempAdenaState`（_temp_adena/_shopAdenaRecord 原值存取），L1PcInstance 6,955→6,956（累計 -715，邊界隔離輪），PcTempAdenaStateTest 9 邊界值 PASS，Build 50457064035（JDK 17/21）／Smoke 50457066675 雙模式流程全串 success。tag `0.a.q`。
- 第三十五輪 PK/clan/sex 組 `6f8ea91`：`PcPkClanState`（set_sex (byte) 截斷保留、getClan 留原處），L1PcInstance 6,956→6,953（累計 -718），PcPkClanStateTest 19 邊界值 PASS，Build 50457655372（JDK 17/21）success；首跑 Smoke 50457658947 mysql 因 Maven Central 429 紅（sqlite 綠），空 commit `4cf370a` 重觸發 Build 50457910734／Smoke 50457914185 雙模式流程全串 success。tag `0.a.r`。
- 第三十六輪 mobdrop 組 `838e08a`：`PcMobDropState`（組頁純邏輯一併抽出、頁碼歸 0/參照不複製/整除/越界拋例外保留），L1PcInstance 6,953→6,945（累計 -726），PcMobDropStateTest 14 邊界值 PASS，Build 50458432895（JDK 17/21）／Smoke 50458436102 雙模式流程全串 success。tag `0.a.s`。
- 第三十七輪 bossDmg/pvpDmg 組 `ac88fca`：`PcDamageRecordState`（addBossDmg 賦值 vs addPVPDmg 累加不對稱保留），L1PcInstance 6,945→6,946（累計 -725，邊界隔離輪），PcDamageRecordStateTest 10 邊界值 PASS，Build 50459088369（JDK 17/21）／Smoke 50459091499 雙模式流程全串 success。tag `0.a.t`。
- 第三十八輪 hardDelay 旗標組 `ef8ada9`：`PcHardDelayState`（onHardUse 副作用留舊方法），L1PcInstance 6,946→6,946（累計 -725，邊界隔離輪），PcHardDelayStateTest 12 邊界值 PASS，Build 50459751938（JDK 17/21）／Smoke 50459754269 雙模式流程全串 success。tag `0.a.u`。
- 第三十九輪 fafurion 組 `f124990`：`PcFafurionState`（rollHeal 擲骰一併抽出、<= 含等號保留、封包時機不變），L1PcInstance 6,946→6,939（累計 -732；commit message 誤記 6,942 更正於此），PcFafurionStateTest 18 邊界值 PASS，Build 50460598209（JDK 17/21）／Smoke 50460601495 雙模式流程全串 success。tag `0.a.v`。
- 第四十輪 CardUseCount 組 `932610d`：`PcCardLimitState`（_CardUseCount/_ExpNotLose/_ItemNotLose 原值存取），L1PcInstance 6,939→6,939（累計 -732，邊界隔離輪），PcCardLimitStateTest 10 邊界值 PASS，Build 50461111935（JDK 17/21）／Smoke 50461115847 雙模式流程全串 success。tag `0.a.w`。
- 第四十一輪 old_lawful/old_exp 組 `f0b2c47`：`PcChangeTrackState`（markChanged 比對＋更新、初始 0 不算變更），L1PcInstance 6,939→6,938（累計 -733；本批三十二～四十一輪 6,964→6,938，-26，零件 31→41 個，新增邊界測試 149 檢查），PcChangeTrackStateTest 17 邊界值 PASS，Build 50461634208（JDK 17/21）／Smoke 50461637566 雙模式流程全串 success。tag `0.a.x`。
- 第四十二輪頂部旗標組 `d4182a1`：`PcTopFlagState`（_isKill/charSelect 無 setter 恆 false/moveErrorCount/moveStatus/useSkillPacketTick <150ms 擋且不更新/shopObjectId 初始 -1/isFV/dropPartyMsg toggle 封包留原處/superFlyRing），L1PcInstance 6,938→6,920（累計 -751），PcTopFlagStateTest 27 邊界值 PASS，Build 50463501636（JDK 17/21）／Smoke 50463663674 雙模式流程全串 success。tag `0.a.y`。
- 第四十三輪 _isCHAOTIC `1acaf55`：`PcChaoticState`（原值存取、混亂效果封包留原處），L1PcInstance 6,920→6,922（累計 -749，邊界隔離輪），PcChaoticStateTest 6 邊界值 PASS，Build 50464262555（JDK 17/21）／Smoke 50464428892 雙模式流程全串 success。tag `0.a.z`。
- 第四十四輪 fight/callClan 組 `46483a7`：`PcFightClanState`（_fightId/_callClanId/_callClanHeading 原值存取、面向不驗範圍），L1PcInstance 6,922→6,922（累計 -749，邊界隔離輪；commit message 誤記 6,921 更正於此），PcFightClanStateTest 12 邊界值 PASS，Build 50465070712（JDK 17/21）／Smoke 50465205864 雙模式流程全串 success。tag `0.b.a`。
- 第四十五輪 _text 組 `7ebac98`：`PcTextState`（_text/_textByte 參照不複製、getTextByte 回傳本體），L1PcInstance 6,922→6,923（累計 -748，邊界隔離輪），PcTextStateTest 12 邊界值 PASS，Build 50465827268（JDK 17/21）／Smoke 50466117445 雙模式流程全串 success。tag `0.b.b`。
- 第四十六輪 rname/retitle/repass 組 `25ea626`：`PcResetFlagState`（含 pcShopReName；rename/retitle/repass 與 is_* 命名不對稱、_repass 為 int 原樣保留），L1PcInstance 6,923→6,922（累計 -749），PcResetFlagStateTest 14 邊界值 PASS，Build 50466737955（JDK 17/21）／Smoke 50466894861 雙模式流程全串 success。tag `0.b.c`。
- 第四十七輪 _pvp `948e429`：`PcPvpState`（原值存取），L1PcInstance 6,922→6,924（累計 -747，邊界隔離輪），PcPvpStateTest 6 邊界值 PASS，Build 50467518506（JDK 17/21）／Smoke 50467643072 雙模式流程全串 success。tag `0.b.d`。
- 第四十八輪 _lastPk 組 `d05a64e`：`PcLastPkState`（_lastPk/_lastPkForElf＋isWanted 到期判定一併抽出，>1 小時／精靈 >24 小時嚴格大於、恰等於仍手配中、到期清除），L1PcInstance 6,924→6,910（累計 -761），PcLastPkStateTest 20 邊界值 PASS，Build 50468259887（JDK 17/21）／Smoke 50468435215 雙模式流程全串 success。tag `0.b.e`。
- 第四十九輪 _oleLocX/Y `01912b3`：`PcOleLocState`（原值存取、負座標不驗證），L1PcInstance 6,910→6,911（累計 -760，邊界隔離輪），PcOleLocStateTest 8 邊界值 PASS，Build 50469091923（JDK 17/21）／Smoke 50469271180 雙模式流程全串 success。tag `0.b.f`。
- 第五十輪 _actionId/_unfreezingTime `e6bb694`：`PcActionState`（_actionId 初始 -1、原值存取），L1PcInstance 6,911→6,912（累計 -759，邊界隔離輪），PcActionStateTest 9 邊界值 PASS，Build 50469973231（JDK 17/21）／Smoke 50470146698 雙模式流程全串 success。tag `0.b.g`。
- 第五十一輪 delete_time/up_hp_potion 組 `728da96`：`PcDeathPotionState`（原值存取、藥水百分比不驗範圍），L1PcInstance 6,912→6,913（累計 -758，邊界隔離輪；本批四十二～五十一輪 6,938→6,913，-25，零件 41→51 個，新增邊界測試 124 檢查），PcDeathPotionStateTest 10 邊界值 PASS；首跑 Build 50470803044 JDK21 因 Maven Central 429 紅（JDK17 綠），空 commit `5dae454` 重觸發 Build 50470963508（JDK 17/21）／Smoke 50471081011 雙模式流程全串 success。tag `0.b.h`。
- 第五十二輪 charReset/召喚/變身選單組 `746f003`：`PcCharResetState`，L1PcInstance 6,913→6,911（累計 -760），PcCharResetStateTest 19 邊界值 PASS；首跑 Build 50481723756 JDK21 因 Maven Central 429 紅（JDK17 綠、Smoke 50481730421 success），空 commit `6b2ef90` 重觸發，Build 50482776060（JDK 17/21）／Smoke 50482779731 雙模式流程全串 success。tag `0.b.i`。
- 第五十三輪 mode_id/check_item/global_time 組 `ec88153`：`PcModeCheckState`，L1PcInstance 6,911→6,911（累計 -760，邊界隔離輪），PcModeCheckStateTest 12 邊界值 PASS（commit message 誤記 6,910 更正於此）；首跑 Build 50483443252 success、Smoke 50483446811 mysql 因 Maven Central 429 紅（sqlite 綠），空 commit `209a90d` 重觸發，Build 50484151828（JDK 17/21）／Smoke 50484158202 雙模式流程全串 success。tag `0.b.j`。
- 第五十四輪 OtherExpByItem/OtherName 組 `fdddb33`：`PcOtherState`，L1PcInstance 6,911→6,911（累計 -760，邊界隔離輪），PcOtherStateTest 11 邊界值 PASS，Build 50484681108（JDK 17/21）／Smoke 50484685263 雙模式流程全串 success。tag `0.b.k`。
- 第五十五輪 fwgj/craftkey 組 `103586c`：`PcCraftState`，L1PcInstance 6,911→6,912（累計 -759，邊界隔離輪），PcCraftStateTest 11 邊界值 PASS，Build 50485244119（JDK 17/21）／Smoke 50485247339 雙模式流程全串 success。tag `0.b.l`。
- 第五十六輪 Chack_game/check_plugin_tick/BossSeachPage 組 `1a4c8bf`：`PcCheckGameState`，L1PcInstance 6,912→6,912（累計 -759，邊界隔離輪），PcCheckGameStateTest 12 邊界值 PASS（commit message 誤記 6,911 更正於此），Build 50485735131（JDK 17/21）／Smoke 50485738192 雙模式流程全串 success。tag `0.b.m`。
- 第五十七輪 tempID/teleport/drink/gres/pinkName 組 `eebf01a`：`PcTempFlagState`，L1PcInstance 6,912→6,910（累計 -761），PcTempFlagStateTest 18 邊界值 PASS（setTeleport 解除目標副作用留舊方法），Build 50486456888（JDK 17/21）／Smoke 50486459997 雙模式流程全串 success。tag `0.b.n`。
- 第五十八輪 invisDelayCounter `605f36e`：`PcInvisDelayState`，L1PcInstance 6,910→6,912（累計 -759，邊界隔離輪），PcInvisDelayStateTest 10 邊界值 PASS（counter>0 才 active、恰 0 inactive、負值不夾取；monitor/排程留原處），Build 50487052460（JDK 17/21）／Smoke 50487055114 雙模式流程全串 success。tag `0.b.o`。
- 第五十九輪 hasteItemEquipped/gresValid 組 `cf4a1d8`：`PcHasteGresState`，L1PcInstance 6,912→6,913（累計 -758，邊界隔離輪），PcHasteGresStateTest 11 邊界值 PASS（haste 只有累加無 setter、可成負值；setGresValid 仍 private）；首跑 Build 50487610473 success、Smoke 50487613181 sqlite 因 Maven Central 429 紅（mysql 綠），空 commit `c22f061` 重觸發，Build 50487924260（JDK 17/21）／Smoke 50487927557 雙模式流程全串 success。tag `0.b.p`。
- 第六十輪 tempCharGfxAtDead `e532205`：`PcTempCharGfxState`，L1PcInstance 6,913→6,915（累計 -756，邊界隔離輪），PcTempCharGfxStateTest 5 邊界值 PASS（setter 仍 private；commit message 誤記 6,914 更正於此），Build 50488455358（JDK 17/21）／Smoke 50488458739 雙模式流程全串 success。tag `0.b.q`。
- 第六十一輪 isLoginToServer/isBigChat 組 `d5ebde0`：`PcLoginChatState`，L1PcInstance 6,915→6,915（累計 -756，邊界隔離輪），PcLoginChatStateTest 11 邊界值 PASS（本批五十二～六十一輪 6,913→6,915，+2，邊界隔離為主，Pc 零件 51→61 個，新增邊界測試 120 檢查全進 CI Build），Build 50489009911（JDK 17/21）／Smoke 50489013365 雙模式流程全串 success。tag `0.b.r`。
- 第六十二輪 _dmgbl `25fbfeb`：`PcDmgblState`（初始 1.0D、原值存取不夾取），L1PcInstance 6,915→6,917（累計 -754，邊界隔離輪），PcDmgblStateTest 6 邊界值 PASS，Build 50489905978（JDK 17/21）／Smoke 50489910156 雙模式流程全串 success。tag `0.b.s`。
- 第六十三輪 lookPlayerInstance/clanStatData 參照組 `b323eb1`：`PcCustomRefState`（初始 null、參照原值不複製、非 Serializable 型別不加 transient 原樣保留），L1PcInstance 6,917→6,918（累計 -753，邊界隔離輪），PcCustomRefStateTest 10 邊界值 PASS，Build 50490762537（JDK 17/21）／Smoke 50490770573 雙模式流程全串 success。tag `0.b.t`。
- 第六十四輪 GM 旗標組 `5b80ba9`：`PcGmState`（_gm/removePcShop/_monitor/_gmInvis/_accessLevel；建構子 _accessLevel=0 為預設值移除），L1PcInstance 6,918→6,916（累計 -755），PcGmStateTest 16 邊界值 PASS，Build 50491381721（JDK 17/21）／Smoke 50491385897 雙模式流程全串 success。tag `0.b.u`。
- 第六十五輪 AI 組 `f6217f6`：`PcAiState`（move/_aiRunning/_actived/_Pathfinding/_randomMoveDirection；內部直接存取改走零件/accessor，>=50 瞬移與 >7 歸 0 判定留呼叫端，setAiRunning/isAiRunning 維持 protected），L1PcInstance 6,916→6,914（累計 -757），PcAiStateTest 18 邊界值 PASS，Build 50491985837（JDK 17/21）／Smoke 50491989146 雙模式流程全串 success。tag `0.b.v`。
- 第六十六輪 _currentWeapon/_partyID `6d86ad2`：`PcWeaponPartyState`（建構子 _currentWeapon=0 為預設值移除；_weapon/_party 參照留原處），L1PcInstance 6,914→6,914（累計 -757，邊界隔離輪），PcWeaponPartyStateTest 10 邊界值 PASS，Build 50492619557（JDK 17/21）／Smoke 50492629962 雙模式流程全串 success。tag `0.b.w`。
- 第六十七輪 _skillList `b7d025a`＋修正 `22e8e3e`：`PcSkillListState`（重複加入/不存在移除 no-op 保留、清單本體回傳供 ListMapUtil.clear）；首跑 Build 50493224262／Smoke 50493228039 紅——Death 內部類別 this._skillListState 解析錯誤，改 L1PcInstance.this 修復；次跑 Build 50493448453 因 Maven Central 429 紅（Smoke 50493455124 綠），空 commit `2cde3b3` 重觸發。L1PcInstance 6,914→6,911（累計 -760），PcSkillListStateTest 19 邊界值 PASS，Build 50493701720（JDK 17/21）／Smoke 50493710362 雙模式流程全串 success。tag `0.b.x`。
- 下一候選：lvup 組、deathchance/dmg00/Chp/Cmp 組；核心欄位與連線/執行緒參照排零件之後；其他大類別邊界清楚者可穿插；跳過：public _originalHpr/_originalMpr、public _oldTime、package-private _venom_resist/_punch（需先處理外部介面）。
