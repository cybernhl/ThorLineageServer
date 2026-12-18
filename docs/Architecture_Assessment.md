# 架構評估（B3 前置，三輪獨立掃描對照定案）

目的：B3（抽 Repository＋清 SQL 方言）動手前，先把「繼承卡來卡去、一堆
singleton、怎麼抽都麻煩」量化，避免憑印象抽錯層。本文件由三輪不同切角的
script 掃描（數字皆實測，掃描對象為 `preserve/pre-b3-dialect`＝tag `0.0.g`
的程式碼）對照後凍結定案；B3 實作照定案走，實作中發現定案錯誤時先修訂
本文件並記錄理由，再改 code。

退路：`preserve/pre-b3-dialect` 分支指向方言清理前的標準版（`1cf0cd8`，
tag `0.0.g`），任何一步出問題可整段退回，不必逐 commit 救火。

## 全域數字

- Java 檔 1,981、約 285,595 行、class 1,977、package 110。
- 介面 61 個；abstract class 28 個。

## 第一輪：繼承樹與實體耦合

掃法：解析全部 `class … extends … implements …`、繼承深度、子類數、
每 class 被幾個檔案提及（fan-in）、`instanceof`／cast 次數。

- 繼承深度其實很淺：深度分布 0 層 692、1 層 1,250、2 層 8、3 層 27，
  最深 3 層（`L1*Instance` 家族）。1,250 個 1 層絕大多數是葉子：
  `ItemExecutor` 子類 437、`NpcExecutor` 217、`ServerBasePacket` 207、
  `ClientBasePacket` 99——這是「一道具一 class、一封包一 class」的
  資料驅動葉子，不是繼承糾纏，抽它們沒有收益。
- 真正的耦合是實體 god class 的 fan-in，不是深度：
  `L1PcInstance` 7,672 行、被 1,351 個檔案提及（全 repo 1,981 檔的
  68%）、`instanceof L1PcInstance` 347 處、`(L1PcInstance)` cast 418 處，
  且不實作任何介面（繼承鏈 `L1PcInstance → L1Character(2,581 行) →
  L1Object(209 行)`）。其次 `L1ItemInstance` 1,959 行／fan-in 637、
  `L1NpcInstance` 2,780 行／fan-in 436／子類 27。
- 本輪方案（若只看繼承）：給實體抽介面（`Pc`／`Npc`／`Item` 三介面）
  再逐步換型別。涉及 class 數以千計（fan-in 1,351 檔），風險最高、
  且與 B3 的 DB 目標無關。**本輪結論：實體介面化不是 B3 的事，
  甚至不是近期該做的事；先承認它、繞開它。**

## 第二輪：singleton 與全域狀態耦合

掃法：`get()`＋`_instance` 型 singleton 計數、`X.get()` 呼叫點與目標
分布、public static 欄位、啟動期載入方式。

- singleton 160 個（`private static _instance` 169 處、holder idiom 9 處）；
  `X.get()` 呼叫點 3,204 處、目標 165 個 class。熱點：`World.get()`
  717 處／294 檔、`ItemTable` 198、`DatabaseFactory` 195／112 檔、
  `DatabaseFactoryLogin` 188／44 檔、`GeneralThreadPool` 178。
- singleton 定義集中在 `datatables`（57）、`datatables/lock`（39）、
  `datatables/mappers`（21）、`server/world`（20）。
- public static 可變欄位 334 處（另 public static final 常數 1,048 處，
  後者無害）；public static 方法 1,499 處。
- 啟動載入是 `GameServer.java`（495 行）依序呼叫 103 處 `.get()`／
  108 處 load/init——順序寫死在啟動碼裡，是隱性相依。
- 本輪方案（若只看 singleton）：先處理呼叫點最多的 `World` 與
  `DatabaseFactory*`，導入 service locator／DI 逐步換。涉及檔案
  294＋112，風險高；且 `DatabaseFactory.get()` 在 B1 已抽 `Database`
  介面、呼叫端零改動，證明「介面在、singleton 入口保留」是本 repo
  已驗證可行的形狀。**本輪結論：不消滅 singleton 入口（3,204 呼叫點
  換不起），只在 singleton 背後換實作／抽介面。**

## 第三輪：DataTable／SQL／Repository 邊界

掃法：各資料存取 package 規模、DB 存取呼叫點分布、SQL 字面種類與
方言、寫入目標表、既有 Storage 介面與 mapper 使用狀況。

- **Repository 層其實已經存在**，只是名字不叫 Repository：
  `datatables/lock/*Reading`（44 檔）是 singleton＋`ReentrantLock`
  門面，內部持有 `datatables/storage/*Storage` 介面（46 個介面，
  每個恰 1 個實作），實作是 `datatables/sql/*Table`（48 檔／11,101 行）。
  例：`CharItemsReading.get().storeItem(...)` → `CharItemsStorage`
  介面 → `CharItemsTable` 執行 SQL。另有 `server/storage/CharacterStorage`
  ＋`MySqlCharacterStorage`（313 行）一組。
  所以 B3 原計畫「逐個 DataTable 抽 Repository」對 sql/ 這批是重複
  勞動——介面已抽好，缺的是 SQL 本身的方言清理與少數漏網。
- 未介面化的是 `datatables/` 根層 74 檔／12,447 行：多為模板資料
  載入＋記憶體快取的 singleton（`ItemTable`、`NpcTable`、`SkillsTable`
  等），其中有寫入 SQL 的與純載入的混在一起。datatable 類別中
  72 個含寫入 SQL、50 個純讀／載入。
- DB 存取呼叫點：`getConnection()` 385 處／155 檔、
  `prepareStatement` 415 處／146 檔，集中在 `datatables`＋
  `datatables/sql`（118／146 檔）；漏網在外：`com/william` 9 檔、
  `data/npc/shop` 3、`com/add` 2、`custom/ability` 2、
  `command/executor/L1Search` 等。
- SQL 字面 464 處／156 檔（SELECT 220、UPDATE 95、DELETE 86、
  INSERT 63），寫入目標表 87 張；最熱 `character_items` 26 處、
  `characters`／`accounts` 各 13 處。
- 寫入方言（SQLite 不通）共三類：`INSERT INTO … SET` 50 處、
  `SYSDATE()` 14 處、單數 `VALUE (` 8 處；無 `ON DUPLICATE KEY`、
  `INSERT IGNORE`、`REPLACE INTO`、SQL `NOW()`（28 處 `now()` 全為
  Java）。分布：`datatables/sql/*` 約 38 處、`datatables/` 根層
  （InnKey／ItemBox／NpcSpawn／NpcTeleport／Scenery／Skills／Spawn／
  Record）約 11 處、`MySqlCharacterStorage` 1 處（人物建立，正是
  流程測試 sqlite 卡 e-list 的原因，另一處是 `CharItemsTable` 新手道具）。
- `datatables/mappers` 22 檔／1,102 行：`RowMapper` 被 19 處用，
  8 個 mapper 有 1 個使用者，13 個零使用者（Bank／Castle／Doll／
  Event／House／MapData／Quest／Shop／Town／Trap／Drop 等）——
  半成品，未接上或已棄用，overlay 編譯時還要特別帶上被用的 7 個。
- 本輪方案：B3 不新增介面；原地清方言（47 檔）＋流程測試預期更新；
  之後再分步處理 SQL 漏網與根層 DataTable 是否比照 Reading/Storage
  形狀補介面。涉及 class 47、介面新增 0、層次不變。

## 三輪對照：共識、矛盾與裁決

共識：

1. 耦合主因不是繼承深度（最深 3 層），是具體型別 fan-in
   （`L1PcInstance` 1,351 檔）與 singleton 入口（3,204 呼叫點）。
   兩者都不是 B3 該碰的，碰了就是千檔級改動。
2. 「singleton 入口保留、背後抽介面換實作」是本 repo 已有且已驗證的
   形狀（B1 `Database` 介面、Reading→Storage→Table 三層），B3 沿用
   不另發明新層。
3. 驗證靠既有把關：Build 雙 JDK 編譯、Smoke 雙模式（mysql／sqlite）
   流程串 a-db→g-db-verify；方言清理的成敗由 sqlite e-list 是否
   真 PASS 直接證明，不靠人工宣稱。

矛盾與裁決（用呼叫點證據，不選邊站）：

1. 第一輪想抽實體介面 vs 第三輪說不新增介面。裁決：第三輪勝。
   證據：實體介面化涉及 1,351 檔與 765 處 instanceof/cast，
   與 B3 目標（SQLite 寫入通）無因果關係；方言 50 處全在
   資料存取層，47 檔可清完。
2. 第二輪想先治 `World`／`DatabaseFactory` singleton vs 第三輪
   原地清 SQL。裁決：第三輪勝，理由同上（717＋383 呼叫點 vs
   47 檔）；且 `DatabaseFactory` 背後已有 `Database` 介面，
   singleton 入口本身不擋 SQLite。
3. 「抽 Repository」原計畫 vs 第三輪發現介面已存在。裁決：
   原計畫的前提不成立——46 個 `*Storage` 介面＋44 個 Reading 門面
   已是 Repository 形狀；B3 改為「清方言＋補漏網」，不重抽。
   這正是先掃描再動手的價值：照原計畫抽會多出一層平行介面。

各輪漏掉的：

- 第一輪漏看資料層已有介面；第二輪漏看啟動順序相依（GameServer
  108 處 load 順序）對「換實作」的約束；第三輪漏看 mapper 半成品
  與 bundle fat jar 的 binary 相容問題（overlay 類別須能對 bundle
  編譯，source-only 的 mapper 要一併進 overlay，否則 CI 測的不是
  改過的 code）。

## 凍結定案

介面清單：B3 子步 1 新增介面 **0**；保留既有 46 個 `*Storage`＋
`CharacterStorage`＋`Database`。層次不變：
`呼叫端 → *Reading singleton（lock）→ *Storage 介面 → sql/*Table（SQL）`，
根層 DataTable 維持 singleton 快取形狀，本步不動。

| 步 | 內容 | 涉及 class | 驗證 |
|---|---|---|---|
| B3-1 | 清寫入方言：`INSERT…SET` 50→標準 `INSERT (cols) VALUES`、`VALUE` 8→`VALUES`、`SYSDATE()` 14→`CURRENT_TIMESTAMP`；參數順序不變；流程測試 sqlite 移除 EXPECTED-FAIL、改全串 PASS 預期；改動類別全進 smoke overlay | 47 檔（datatables/sql/ 38、datatables/ 根層 8、storage/mysql 1）＋smoke.yml | 本機：轉換 script 核對每處 `?` 數不變、全部 INSERT 以 SQLite dummy schema 實跑語法；overlay 類別對 bundle jar 編譯。CI：Build 雙 JDK＋Smoke 雙模式流程全串 PASS |
| B3-2（已完成，tag `0.0.i`） | SQL 漏網收斂：非資料層的 prepareStatement／createStatement 逐處評估搬入 Storage 或留原地註記。**修訂**：實測活碼 32 檔／69 處（定案估約 20 檔，少算 bless／clan／hole／mina／GameServer／IdFactory／C_CommonClick／L1CheckPcItem／L1PcOtherList／L1QueryUtil）；評估後無一處適合搬移（唯讀設定載入同根層 DataTable 形狀、功能內嵌寫入需先拆功能邊界、執行期查詢搬移需新介面，皆違反「不新增介面」或屬 B3-3），處置為留原地記錄理由＋修實際缺陷：`L1Search` 12 處名稱串接參數化、`com/william` 5 處 createStatement 統一 PreparedStatement；方言殘留複掃為 0。盤點與逐檔處置見 `docs/B3-2_SQL_Leak_Inventory.md` | 32 檔盤點、6 檔改 code＋smoke.yml | 同上＋逐處 diff 對照 preserve |
| B3-3（已授權，2026-12-19） | 根層 DataTable 有寫入者比照 Reading/Storage 補介面；零使用者 mapper 清理或接上 | 重掃定數見文末 B3-3 節：寫入者 26 類（25 補介面、InnKeyTable 純 static 不補）、零使用者 mapper 11 個 | 同上 |

每步共同紀律：`git diff preserve/pre-b3-dialect --stat` 核對改動範圍
只含該步檔案；一步一 commit、message 寫清楚；PROGRESS.md 同步；
tag 字母遞增。

## 為什麼這版可信（與先前五版評估的差別）

先前評估的問題是介面數／層次／class 數每次不同、無從驗證。本版：
（1）每個數字來自可重跑的 script 掃描（切角與掃法寫在各輪開頭），
不是印象；（2）三輪互相矛盾處用呼叫點數量裁決並留下紀錄，不是一版
說了算；（3）定案的每步都有現成把關——流程測試雙模式全串 PASS 是
方言清乾淨的直接證據，不是宣稱；（4）有 `preserve/pre-b3-dialect`
分支可整段退回，定案錯了成本有上限；（5）實作中發現定案錯誤，
先修訂本文件記錄理由再改 code，修訂本身進版控可稽核。

## B3-3 重掃定數（2026-12-19，使用者已授權）

掃法：根層 `datatables/*.java` 逐檔計寫入 SQL（INSERT/UPDATE/DELETE
關鍵字）、singleton 入口、其他檔案參照數；`datatables/mappers/*.java`
逐個計 main 原始碼使用者（排除自身，RowMapper 為基底介面）。

- 根層 DataTable 共 **74** 類，**無一 implements 介面**。含寫入 SQL 者
  **26** 類：ItemBoxTable、NpcSpawnTable、ShopTable、WeaponPowerTable、
  ItemUpdateTable、RecordTable、SpawnTable、EventSpawnTable、FishingTable、
  ItemPowerUpdateTable/2/3、NPCTalkDataTable、NpcTeleportTable、
  QuesttSpawnTable、ShopCnTable、ShopXTable、SpawnTimeTable、UBSpawnTable、
  DropItemTable、DropMapTable、DropTable、InnKeyTable、InnTable、
  SceneryTable、SkillsTable。其中 InnKeyTable 為純 static 工具類（無實例
  方法），其餘 25 類皆 singleton 入口（get/getInstance）＋公開實例方法。
  多數「寫入」是 load 時 DELETE 後重灌的快取重載；真執行期寫入集中在
  RecordTable、NpcSpawnTable、InnTable、SceneryTable、ShopTable/ShopCnTable
  （restshop）、ItemBoxTable（set_box）、NpcTeleportTable（set）。
- 零使用者 mapper **11** 個（先前估約 13，實測修正）：BankMapper、
  CastleMapper、DollMapper、DropMapper、EventMapper、HouseMapper、
  MapDataMapper、QuestMapper、ShopMapper、TownMapper、TrapMapper。
  有使用者 10 個：Account/Board/Character/Clan/Exp/Item/Mail/Npc/Pet/
  SkillMapper（各 1 個使用者）＋ RowMapper（19 個 mapper 實作）。
  DropMapper 另被 smoke.yml overlay 編譯清單引用，刪除時須同步移除該行。
- 截圖映射核對（docs/1.PNG、2.PNG、3.PNG，Templates(POJO) 與
  DataTable(DAO) 對照表）：圖中 51 個 Table 類別名在 code 中**全部存在**。
  差異在位置：圖未區分根層與 sql/ 子層，實際 32 個在根層
  `datatables/`、19 個在 `datatables/sql/`（CharacterTable、CharOtherTable、
  CharItems*、SpawnBossTable、CharacterQuestTable、DwarfShopTable、PetTable、
  Account*、EzpayTable、ClanTable、MailTable、BoardTable、AuctionBoardTable、
  CastleTable、HouseTable、GamblingTable、FurnitureSpawnTable）——後者已有
  storage/*Storage 介面覆蓋，正是 B3-3 只需補根層的證據。圖中模組對照
  與實際 code 一致，無圖有 code 無、或模組歸屬錯誤的項目。

B3-3 定案做法：25 類實例型寫入者比照 storage/*Storage 形狀在
`datatables/storage/` 補介面（公開實例方法全集），實作類加 implements，
`get()` 回傳型別維持具體類（不改 descriptor，避免 bundle fat jar
binary incompatibility，呼叫端可逐步改宣告為介面型別）；InnKeyTable
純 static 不補介面，記錄理由。零使用者 mapper 11 個刪除（含 smoke.yml
overlay 清單同步）。分批 commit，每批 CI Build 雙 JDK＋Smoke 雙模式
流程全串 PASS 才下一步。
