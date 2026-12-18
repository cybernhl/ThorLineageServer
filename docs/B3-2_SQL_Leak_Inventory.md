# B3-2 SQL 漏網盤點與處置

範圍定義：不在資料存取層（`server/datatables/**`、`server/storage/**`、
`com/lineage/db/**`）內、直接呼叫 `prepareStatement`／`createStatement`
的檔案。掃法：script 掃全部 1,981 個 Java 檔，剝除註解後計數（註解裡的
舊 SQL 不算活碼，見下「死碼」）。

## 實測總數（修訂定案估計）

- 活碼漏網 **32 檔**：`prepareStatement` 64 處、`createStatement` 5 處，
  共 69 處。`docs/Architecture_Assessment.md` 定案估「約 20 檔」，
  少算了 `com/custom/bless`、`com/custom/clan`、`data/item_etcitem/hole`、
  `mina/CustomSafeConnectIP`、`GameServer`、`IdFactory`、`C_CommonClick`、
  `L1CheckPcItem`、`L1PcOtherList`、`L1QueryUtil` 等；定案表已同步修訂。
- 方言殘留 **0**：全 repo 已無 `INSERT … SET`、`SYSDATE()`、單數
  `VALUE (`、`ON DUPLICATE KEY`、`INSERT IGNORE`、`REPLACE INTO`、
  SQL `NOW()`、`LAST_INSERT_ID`、`IFNULL`、`GROUP_CONCAT` 等
  MySQL 專屬寫法（B3-1 清理後複掃確認，漏網區亦同）。
  反引號識別字引用在漏網區多處存在，SQLite 相容（接受反引號引用），
  不構成方言阻礙，不為此改寫。
- 未參數化串接 **12 處**，全部在 `command/executor/L1Search.java`：
  玩家輸入的名稱直接拼進 `LIKE '%…%'`。B3-2 修復（見下）。
- `createStatement` **5 處**（`com/william` 的 AutoAddSkillTable、
  NpcTalkTable、PayBonus、Reward、Reward1）：SQL 皆為靜態字面、
  無串接、無注入面，但與全 repo 的 PreparedStatement 慣例不一致。
  B3-2 統一改 PreparedStatement，行為不變。

## 分類與處置

處置原則（照定案）：能搬進既有 Storage/Table 層的搬；不能搬的至少
參數化／標準 SQL 化並記錄理由。本批評估後**無一處適合搬移**，理由
分三類，逐檔如下：

### A. 唯讀設定載入（singleton 快取，形狀同根層 DataTable）— 留原地

啟動時整表 SELECT 載入記憶體快取，與 `datatables/` 根層 74 檔同形狀；
搬移等於替它們新抽 Storage 介面，違反定案「B3 不新增介面」，且
根層 DataTable 是否補介面是 B3-3 的事。SQL 皆靜態、已參數化或無參數。

| 檔案 | 處數 | 備註 |
|---|---|---|
| com/custom/ability/CustomArmorAbility.java | 1 SELECT | |
| com/custom/ability/CustomWeaponAbility.java | 1 SELECT | |
| com/custom/bless/BlessStatFactory.java | 1 SELECT | |
| com/custom/clan/ClanSpecialStatFactory.java | 1 SELECT | |
| com/lineage/data/item_etcitem/hole/CustomHoleGemData.java | 1 SELECT | |
| com/lineage/data/item_etcitem/hole/CustomHoleGemDataByArmor.java | 1 SELECT | 該表不在 182_user.sql，缺表為既有狀態 |
| com/lineage/data/npc/shop/NPC_Ezpay.java | 4 SELECT | 贊助設定載入 |
| com/lineage/mina/CustomSafeConnectIP.java | 1 SELECT | |
| com/william/AutoAddSkillTable.java | 1 SELECT | createStatement→PreparedStatement（B3-2） |
| com/william/EnchantOrginal.java | 1 SELECT | 另 2 處註解死碼 |
| com/william/EnchantOrginal1.java | 1 SELECT | 另 2 處註解死碼 |
| com/william/EnchantOrginalBless.java | 1 SELECT | 另 2 處註解死碼 |
| com/william/EnchantOrginal1Bless.java | 1 SELECT | 另 2 處註解死碼 |
| com/william/L1BlendTable.java | 2 SELECT | 含 1 處參數化查詢 |
| com/william/NpcQuest.java | 1 SELECT | |
| com/william/NpcTalkTable.java | 1 SELECT | createStatement→PreparedStatement（B3-2） |
| com/william/PcDexDmg.java | 1 SELECT | |
| com/william/PcStrDmg.java | 1 SELECT | |
| com/william/Reward.java | 1 SELECT | createStatement→PreparedStatement（B3-2） |
| com/william/Reward1.java | 1 SELECT | createStatement→PreparedStatement（B3-2） |
| com/william/PayBonus.java | 1 SELECT | 讀設定後發道具；createStatement→PreparedStatement（B3-2） |

### B. 功能內嵌寫入（SQL 與遊戲邏輯交織）— 留原地，已參數化

寫入與功能流程（下注結算、玩家商店開關）同方法交織，抽 Storage 需
先拆功能邊界，屬功能重構而非 SQL 收斂；且無對應既有 Storage 介面
可搬入（新抽介面違反定案）。SQL 皆已參數化、標準寫法
（`INSERT (cols) VALUES`、`UPDATE … SET col=?`）。

| 檔案 | 處數 | 備註 |
|---|---|---|
| com/add/CustomBaccarat.java | 1 SELECT＋1 UPDATE＋1 INSERT | 已參數化 |
| com/add/CustomTaiwanMahjong.java | 2 SELECT＋2 UPDATE＋2 INSERT | 已參數化；1 處 `prepareStatement(sql, 1)` 的 `1` 為 `RETURN_GENERATED_KEYS` 魔術數，行為正確、僅可讀性，記錄不改 |
| com/lineage/data/npc/shop/CustomPlayerShopByNpc.java | 2 SELECT＋2 INSERT＋4 UPDATE＋2 DELETE | 已參數化；同上魔術數 1 處 |
| com/william/Drop_limit.java | 1 SELECT＋1 UPDATE | 已參數化 |
| com/lineage/server/GameServer.java | 1 UPDATE | 啟動時重置商店 open_type，靜態 SQL |

### C. 執行期唯讀查詢 — 留原地（L1Search 修參數化）

查詢結果直接組封包／填實體欄位，搬移需新介面且呼叫端就在原地；
除 L1Search 外皆已參數化。

| 檔案 | 處數 | 備註 |
|---|---|---|
| com/lineage/server/command/executor/L1Search.java | 12 SELECT | **B3-2 修復**：名稱串接→`LIKE ?` 綁定 `"%"+name+"%"`；名稱內 `%` 仍為萬用字元（原行為：多 token 以 `%` 連接），引號不再能破壞／注入 SQL |
| com/lineage/server/clientpackets/C_CommonClick.java | 2 SELECT | characters 依帳號查詢，已參數化；與 MySqlCharacterStorage 查同表但欄位組裝不同（人物列表封包），不硬併 |
| com/lineage/server/model/L1CheckPcItem.java | 4 SELECT | 已參數化 |
| com/lineage/server/templates/L1PcOtherList.java | 1 SELECT | 已參數化 |
| com/lineage/server/IdFactory.java | 1 SELECT | 10 表 UNION ALL 取 MAX(id)，靜態 SQL，標準寫法 |
| com/lineage/server/utils/L1QueryUtil.java | 2 處通用執行器 | SQL 由呼叫端傳入並以 args 綁定；唯一呼叫端是資料層 `datatables/RecordTable`，本身非漏網來源 |

### 死碼（不計入活碼，未動）

- `com/lineage/data/npc/shop/NPC_Promotion.java`：2 處 prepareStatement
  全在區塊註解內（checkBonus／checkBonusFirst 整段註解）。
- `com/william/EnchantOrginal*.java` 各 2 處註解掉的舊表查詢。

## 資料層內順帶發現（不在 B3-2 範圍，記錄待後續）

- `datatables/sql/MailTable.java:141`：
  `UPDATE character_mail SET type=? WHERE id=" + mailId` 一處串接
  （mailId 為 int，無注入面，但與參數化慣例不一致）。屬資料層內部，
  非漏網；建議後續小步順手參數化，本步不擴大範圍。
- `datatables/ItemUseTable.java` 1 處 createStatement（靜態 SELECT），
  同上。

## 驗證

- 改動類別（L1Search＋5 個 william 檔）加入 smoke overlay，
  對 bundle jar 編譯並隨雙模式（mysql／sqlite）啟動流程跑；
  L1Search 為 GM 指令路徑，流程測試不觸發，靠編譯＋啟動載入
  （william 載入類在啟動期執行 SELECT，雙模式皆驗）把關。
- Build matrix JDK 17／21 編譯全 source。
