# 現代化逐步改寫路線

日期：2026-12-18
適用：ThorLineageServer（1.82 核心 shadow 改寫版，Java 1.8、Gradle）

## 工作原則（不變）

1. **不污染原始碼**：原始 reference 保持原樣、可隨時比對；改寫在新 folder／shadow 方式進行，穩定後才正式取代。
2. **小步改、小步驗證、小步 push**：像資深工程師維護 legacy 系統一樣，一次只改一個邊界或一個模組，驗證通過就 commit＋push，不累積大改動才推。每步都要能單獨 revert。
3. **先能跑，再變好**：開發階段先求勉強能跑；安全性警告與 build 通過之間取捨時，先記錄取捨理由，再逐步還債。
4. **驗證分級**：編譯驗證（GitHub Actions 正規 Gradle build）→ 啟動驗證（jar 啟動、log 無 FATAL）→ 連線驗證（Python 假客戶端連線／送首包）→ 行為驗證（對照 reference 或公開 L1J 的預期行為）。每階段至少做到前兩級，碰封包與遊戲邏輯的階段要做到第三、四級。
5. **文件跟著走**：每階段的決策與取捨寫進 `docs/`，讓 repo 對後來的人有參考意義。來源比對見 `Reference_Code_Comparison.md`。

## 階段規劃

### 階段 0：文件與 CI（進行中）

- 範圍：reference 來源比對文件、本路線文件；GitHub Actions workflow（Gradle build、jar artifact）。
- 驗證：Actions 綠燈、artifact 可下載。
- 完成標準：push 後 CI 自動編譯，結果可查；不再靠本機 Gradle daemon（助理 VM 的 loopback 限制使本機 Gradle 不可靠）。

### 階段 1：Java 17 編譯驗證

- 範圍：只升編譯目標到 Java 17，不改遊戲邏輯。處理舊相依與被移除 API：Netty 3.6.2、`sun.misc` shim、反射存取、舊 MySQL driver 類別名（`com.mysql.jdbc.Driver`）等。
- 做法：先在 shadow／新設定上試編，錯誤逐類修；dependency 替換優先安全性警告多的，記錄每項替換理由。
- 驗證：Actions 以 JDK 17 build 通過；jar 啟動到 config 載入階段（缺 runtime 資料時錯誤訊息可判讀）。
- 完成標準：Java 17 編譯零錯誤，Java 8 行為不回歸（或明確宣告放棄 Java 8）。

### 階段 2：DatabaseFactory 抽介面＋SQLite 開發模式

- 範圍：`DatabaseFactory`／`DatabaseFactoryLogin` 收斂到 `DataSource` 介面；新增 SQLite 模式（JDBC sqlite-jdbc），MySQL 模式保留，設定檔切換。方言差異（`NOW()` 等約 28 處）收進小方言層。
- 背景評估：MySQL/SQLite 轉換與 JDBC vs AndroidX SQLite 比較已完成，結論為現階段 JDBC＋sqlite-jdbc，AndroidX 留到 Kotlin/KMP 階段。
- 驗證：刪掉 .db 檔 → 啟動自動建表匯入種子資料 → Python 連線通過 → 重啟資料保留；MySQL 模式設定切換仍可啟動（有環境時驗證）。
- 完成標準：開發測試免架 MySQL；schema 與種子資料有版本管理。

### 階段 3：Netty 3 處理

- 範圍：評估並執行 Netty 3.6.2 的去留——升 Netty 4、或收斂到 MINA 單一網路層（目前兩套痕跡並存）。echo opcode 表與加解密（`echo/encryptions`）是 1.82 協定核心，行為不可變。
- 驗證：Python 假客戶端送首包（版本要求／登入封包）並核對回應 bytes；與改版前錄製的封包樣本比對（golden test）。
- 完成標準：只剩一套網路層；封包行為與改版前一致。

### 階段 4：實體繼承拆解（逐步、逐功能）

- 範圍：`model.Instance` 等繼承鏈逐步改組合：位置、血量、戰鬥數值、背包、AI 行為拆成元件，舊類別先當 facade。一次搬一個功能，不一次全拆；`com.lineage.data.*` 商業腳本層最後動。
- 驗證：每個功能搬移附行為測試或假客戶端場景；無公開對照的商業邏輯以現有 code 為規格。
- 完成標準：新功能不再需要繼承舊實體類別；耦合點（static singleton）逐個收斂到介面後面。

### 階段 5：Kotlin 漸進導入（延後，2026-12-19 使用者定案）

- **順序定案（2026-12-19）**：先 Java 逐步全部拆解驗證——實體零件抽取、參照端換小介面、singleton 背後抽介面、模組化邊界，每步驗證（CI Build 雙 JDK＋Smoke 雙模式＋零件邊界測試）；全部拆完、架構化、現代模組化、穩定通過測試後，才轉 Kotlin。J Kotlin 進場延後到拆解完成之後，不與拆解並行，避免語言轉換與架構變動互相干擾、行為差異無從歸因。
- 範圍（進場後）：新模組用 Kotlin 寫（設定、封包 codec、Repository 等邊界先行），Java/Kotlin 混編，舊 Java 逐步退場。不做機械式全檔轉換。
- 驗證：每模組編譯＋既有驗證全過；null 行為差異逐處核對。
- 完成標準：邊界模組 Kotlin 化，核心邏輯有明確的遷移清單與順序。

### 階段 6：Rust 評估（最後）

- 範圍：先接封包 codec 與網路層驗證，不碰遊戲邏輯；以 Java/Kotlin 版為行為規格與 golden test 來源。評估重點是協定完整度與資料表行為，不是語法翻譯。
- 驗證：Rust 版與現行版對同一組封包樣本輸出一致。
- 完成標準：有數據支持的 go/no-go 結論寫進 docs；不預設一定要全 Rust。

## 節奏約定

- 每個階段再切成可獨立 push 的小步（一個介面、一個 dependency、一個模組），每步附驗證結果。
- 遇到「shadow 版是否真的能 work」的疑慮（目前僅 Python 連線驗證，未用真客戶端進遊戲）：優先補假客戶端封包驗證，逐步逼近真實行為；若證據顯示 shadow 基礎不可靠，再評估整個 repo rebase 重來的成本，不先假設。
- reference 原碼不進 repo；需要比對時用清單、字串與 checksum 對照（見 `Reference_Code_Comparison.md` 未知數一節）。

## 拆解全程剩餘清單估計（2026-12-19 掃描，第九輪後；第二十一輪後更新見文末）

量測（GameServer/src/main/java，wc -l／grep 參照檔數）：

| 熱點 | 行數 | 參照檔數 | 性質 |
|---|---:|---:|---|
| L1PcInstance | 7,415 | 1,363 | 實體零件抽取進行中（第九輪），private 欄位約 246、public 方法約 537 |
| C_NPCAction | 4,290 | 3 | 封包 handler 巨型 switch，fan-in 低、內部複雜 |
| L1SkillUse | 3,126 | 29 | 技能施放流程 |
| L1NpcInstance | 2,779 | 437 | NPC 實體，繼承 L1Character |
| L1Character | 2,580 | 218 | 繼承鏈中層，最後處理 |
| L1ItemStatus | 2,251 | — | 物品狀態封包組裝 |
| L1AttackPc | 2,037 | 21 | 玩家攻擊計算 |
| L1MerchantInstance／L1ItemInstance | 各 1,958 | L1ItemInstance 638 | 商人／物品實體 |
| L1MonsterInstance | 1,206 | — | 怪物實體 |
| L1Inventory／L1PcInventory | 1,152／1,118 | 40／— | 背包 |
| L1SpawnUtil／L1MagicPc／World | 1,142／1,140／1,102 | World 297 | 刷怪／魔法／世界 singleton |
| L1Item／C_ItemUSe／L1PcOriginal／L1EquipmentSlot／L1PetInstance | 1,099／1,090／1,052／1,044／1,035 | — | 模板／封包／原始能力／裝備槽／寵物 |
| singleton 入口 | — | `.get()` 呼叫約 3,327 處 | 入口保留、背後逐個抽介面（B1/B3-3 形狀） |

輪次估計（以每輪一個零件／一個邊界、CI 雙綠為單位，僅估計）：
L1PcInstance 零件抽取約再 25–40 輪到 facade 化；其他大類別
（Npc/Item/Merchant/Monster/Pet/Inventory/Attack/Magic/SkillUse/
NPCAction/ItemStatus）各約 3–10 輪，合計約 40–70 輪；參照端換小介面
與 singleton 背後介面約 15–30 輪；繼承鏈（L1Character/L1Object）
收尾約 5–10 輪。拆解全程合計約 85–150 輪，之後才進 Kotlin 階段。
估計隨每輪掃描修正，不作承諾。

第二十一輪後更新（2026-12-19）：L1PcInstance 7,671 → 7,026 行
（累計 -645，本批十二～二十一輪 -370），已抽 21 個零件；
private 欄位仍約 234 個（多為 DB 持久化核心欄位與流程狀態，
邊界較糊）。L1PcInstance 零件抽取估計再 20–35 輪到 facade 化；
全程合計估計修正為約 75–140 輪（原 85–150，扣已完成 12 輪
並依本批速度微調），之後才進 Kotlin 階段。估計隨掃描修正。

第三十一輪後更新（2026-12-19）：L1PcInstance 7,671 → 6,964 行
（wc -l，累計 -707，本批二十二～三十一輪 -61），已抽 31 個零件；
本批多為小狀態組（邊界隔離為主、行數降幅小），大方法
（run/attackTarget/searchTarget/receiveDamage）與 DB 持久化
核心欄位未動。L1PcInstance 零件抽取估計再 15–30 輪到 facade 化；
全程合計估計修正為約 65–130 輪（原 75–140，扣本批 10 輪），
之後才進 Kotlin 階段。估計隨掃描修正。

第四十一輪後更新（2026-12-19）：L1PcInstance 7,671 → 6,938 行
（wc -l，累計 -733，本批三十二～四十一輪 -26），已抽 41 個零件；
剩餘多為核心欄位（classId/type/exp/inventory/weapon/party 等）、
頂部旗標與各小狀態組、public/package-private 欄位（需先處理
外部介面）。L1PcInstance 零件抽取估計再 10–25 輪到 facade 化；
全程合計估計修正為約 55–120 輪（原 65–130，扣本批 10 輪），
之後才進 Kotlin 階段。估計隨掃描修正。

第五十一輪後更新（2026-12-19）：L1PcInstance 7,671 → 6,913 行
（wc -l，累計 -758，本批四十二～五十一輪 -25），已抽 51 個零件；
剩餘多為核心欄位（classId/type/exp/inventory/weapon/party 等）、
連線/執行緒參照、public/package-private 欄位（需先處理外部介面）
與少數小狀態組（charReset 組、mode/check/global 組等）。
L1PcInstance 零件抽取估計再 5–15 輪到 facade 化；
全程合計估計修正為約 45–110 輪（原 55–120，扣本批 10 輪），
之後才進 Kotlin 階段。估計隨掃描修正。

第六十一輪後更新（2026-12-19）：L1PcInstance 7,671 → 6,915 行
（wc -l，累計 -756，本批五十二～六十一輪 +2，邊界隔離為主），
已抽 61 個零件；剩餘小狀態組僅 _dmgbl、lookPlayerInstance/
clanStatData 參照組、GM 旗標組、AI 組等少數，其餘多為核心欄位
（classId/type/exp/inventory/weapon/party/accountName 等）、
連線/執行緒參照、public/package-private 欄位（需先處理外部介面）。
L1PcInstance 零件抽取估計再 3–8 輪到 facade 化（原 5–15，扣本批
10 輪並依剩餘掃描修正）；全程合計估計修正為約 35–100 輪
（原 45–110，扣本批 10 輪），之後才進 Kotlin 階段。
其他大類別量測：C_NPCAction 4,290 行、L1SkillUse 3,126、
L1NpcInstance 2,779、L1Character 2,580、L1ItemInstance 1,958。
估計隨掃描修正。

第七十一輪後更新（2026-12-19）：L1PcInstance 7,671 → 6,909 行
（wc -l，累計 -762，本批六十二～七十一輪 -6，邊界隔離/參照組
為主），已抽 71 個零件；小狀態/參照組已抽完，剩餘為核心欄位
（classId/type/exp/inventory/weapon/accountName 等）、連線/執行緒
參照、public/package-private 欄位（需先處理外部介面），
L1PcInstance 零件抽取估計再 0–5 輪到 facade 化評估點（原 3–8，
扣本批 10 輪並依剩餘掃描修正，核心/連線組是否抽取待評估）；
全程合計估計修正為約 25–90 輪（原 35–100，扣本批 10 輪），
之後才進 Kotlin 階段。其他大類別量測不變：C_NPCAction 4,290 行、
L1SkillUse 3,126、L1NpcInstance 2,779、L1Character 2,580、
L1ItemInstance 1,958。估計隨掃描修正。

第八十一輪後更新（2026-12-20）：轉其他大類別一批完成。
L1Character 2,580 → 2,417 行（-163，4 零件）、
L1ItemInstance 1,958 → 1,955（2 零件）、L1NpcInstance
2,779 → 2,774（2 零件）、World 1,102 → 1,101、
L1SkillUse 3,126 → 3,122，新增邊界測試 159 檢查；
L1PcInstance 維持 6,909 行（71 零件，facade 化評估點）。
C_NPCAction 4,290 行無狀態欄位、屬封包分派，需行為
拆分評估而非狀態零件。全程合計估計修正為約 15–80 輪
（原 25–90，扣本批 10 輪），之後才進 Kotlin 階段。
估計隨掃描修正。

第九十一輪後更新（2026-12-20）：第八十二至九十一輪完成。
L1Character 2,417 → 2,404 行（3 零件）、L1NpcInstance
2,774 → 2,770、L1ItemInstance 1,955 → 1,948（2 零件）、
L1SkillUse 3,122 → 3,120（2 零件）、L1AttackPc
2,037 → 2,031，新增邊界測試 137 檢查；C_NPCAction
4,290 行行為拆分評估完成（context 化先行、估 8–15 輪、
需先定特徵測試作法，見
docs/C_NPCAction_Decomposition_Assessment.md）；
L1PcInstance 維持 6,909 行（71 零件，facade 化評估點）。
全程合計估計修正為約 5–70 輪（原 15–80，扣本批 10 輪），
之後才進 Kotlin 階段。估計隨掃描修正。

第一百零一輪後更新（2026-12-20）：第九十二至一百零一輪完成。
L1Character 2,404 → 2,384 行（3 零件）、L1NpcInstance
2,770 → 2,763（2 零件）、L1ItemInstance 1,948 → 1,939、
L1SkillUse 3,120 → 3,117（2 零件）、World 1,101 → 1,081，
新增邊界測試 135 檢查；C_NPCAction 特徵測試作法定案
（三層：純 helper 先行、context 封包紀錄測試縫、handler
主題組最小特徵案例，見
docs/C_NPCAction_Characterization_Test_Plan.md）；
L1PcInstance 維持 6,909 行（71 零件，facade 化評估點）。
全程合計估計修正為約 0–60 輪（原 5–70，扣本批 10 輪；
下限趨近零表示狀態零件接近抽完，剩行為拆分與介面階段），
之後才進 Kotlin 階段。估計隨掃描修正。

第一百九十一輪後更新（2026-12-21）：第一百零二至一百九十一輪
完成（九批）。C_NPCAction 行為拆分完成：4,290 → 200 行
（context 化、51+ 主題組 handler、action 鏈分段分派、
前置 guard/收尾出口抽取、死碼清理，58 個 NpcAction* 檔）；
PcPacketOutlet 介面定義並逐群切換中（Letter/Skill/Helper/
Party 四小群）；BlendTable singleton 介面首步。
其他大類別量測：L1PcInstance 6,910（71 零件、facade 評估點）、
L1SkillUse 3,113、L1NpcInstance 2,739、L1Character 2,360、
L1AttackPc 2,031、L1ItemInstance 1,928、World 1,081，
狀態零件接近邊際。剩餘主要是介面階段：PcPacketOutlet
逐群切換、singleton 背後介面逐個、NPC pack 解析評估、
L1PcInstance facade 小步、public/package-private 欄位
兩階段收斂；估計約 20–60 輪（介面群大小不一，隨掃描修正），
之後才進 Kotlin 階段。

第二百零一輪後更新（2026-12-28）：第一百九十二至二百零一輪
完成（第十九批）。BlendTable 參照端全數切換完成；
PcPacketOutlet 再切三小群（C_Mail、L1Search、
Npc_Gambling/Npc_Dspy）；singleton 新介面五個
（PetTypeStorage、MobSkillStorage、NpcActionStorage、
UBStorage、CardUseStorage，各含首個參照端切換）。
大類別行數不變：L1PcInstance 6,910、L1SkillUse 3,113、
L1NpcInstance 2,739、L1Character 2,360、L1AttackPc 2,031、
L1ItemInstance 1,928、World 1,081、C_NPCAction 200。
剩餘主要是介面階段：新介面參照端續切、PcPacketOutlet
逐群切換、singleton 背後介面逐個、NPC pack 解析評估、
L1PcInstance facade 小步、public/package-private 欄位
兩階段收斂；估計約 10–50 輪（原 20–60，扣本批 10 輪），
之後才進 Kotlin 階段。

第二百一十一輪後更新（2026-12-28）：第二十批二百零二至
二百一十一輪完成。PetType/NpcAction/UB/CardUse 四介面
實例參照端全數切換完成；singleton 新介面三個
（NpcTeleportActionStorage、BeginnerStorage、
CastleWarGiftStorage，各含首個參照端切換，GameServer
load 參照留待後續）；第二百一十一輪為評估輪
（docs/Bot_Npc_Partner_Test_Assessment.md：bot 玩家／
NPC shadow／夥伴互動三條路＋常駐居民面向，只評估
不實作）。大類別行數：L1PcInstance 6,910、L1SkillUse
3,113、L1NpcInstance 2,739、L1Character 2,360、
L1AttackPc 2,031、L1ItemInstance 1,928、World 1,082、
C_NPCAction 201（介面輪 import 行微增）。

完成定義定案（2026-12-28 使用者定案，取代先前
10–50 輪估計）：「全部拆完」＝全部 singleton 與呼叫點
都介面化切完，且 Java 拆乾淨、相依方向清楚不糾纏
（無循環依賴、邊界清楚）；邊際效益遞減不構成停下理由，
拆乾淨後面（Kotlin 等）才好處理。剩餘估計 80–100 輪
量級，慢慢拆、逐批授權、批末停下等使用者，不連續
燒額度。達到完成定義時才打 checkpoint tag 並開
preserve branch 保留該狀態，供使用者做額外評估，
評估後才進 Kotlin 階段；在此之前不提前打 checkpoint
tag、不提前開 preserve branch。

第二百二十一輪後更新（2026-12-31）：第二十一批二百一十二至
二百二十一輪完成。singleton 新介面十個（DungeonRStorage、
GetBackRestartStorage、ItemMsgStorage、ResolventStorage、
MobGroupStorage、TrapTableStorage、NpcScoreStorage、
ItemTeleportStorage、WeaponSkillStorage、CommandsStorage，
各含首個參照端切換，GameServer load 參照留待後續）；
新增邊界測試 44 檢查。完成定義不變：全部 singleton 與
呼叫點介面化＋Java 拆乾淨、相依方向清楚不糾纏，剩餘
估計仍 80–100 輪量級（扣本批 10 輪），逐批授權、批末
停下等使用者，之後才進 Kotlin。
