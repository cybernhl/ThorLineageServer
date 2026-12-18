# L1PcInstance / singleton 拆解討論與多輪試做

## 量測數字（2026-12-19 實測）

- `L1PcInstance` 7,671 行、約 653 個方法、285 個 private 欄位，
  fan-in 約 1,351 檔（Architecture_Assessment 三輪掃描）。
- 繼承鏈：`L1PcInstance extends L1Character`（2,580 行）
  `extends L1Object`（208 行）。最深 3 層，繼承本身不是耦合主因，
  主因是單一類別承載太多職責＋外部參照面太大。
- singleton 160 個、`X.get()` 呼叫點約 3,204。入口保留、背後抽介面
  （B1 `Database`、B3-3 storage 介面已驗證此形狀可行），不消滅入口。
- 最大方法：`run` 約 348 行、`attackTarget` 約 209 行、
  `searchTarget` 約 132 行、`receiveDamage` 約 117 行——這些是最後才碰的。

## 使用者疑問

從最上層（L1Object/L1Character）拆，底層繼承斷掉會崩潰；
從最下層（L1PcInstance）拆，要改一千多個參照。怎麼辦？

## 建議方案：絞殺者模式（strangler）

兩端都不拆，先從中間把零件抽出來：

1. **類別不動、內部抽零件**：L1PcInstance 內部一組一組把純邏輯抽成
   獨立類別（先純邏輯、再狀態、最後繼承），舊方法改成轉呼叫零件，
   外部介面與 1,351 個參照**零改動**。順序候選：數值計算（ER/傷害減免
   等純函數）→ 背包相關計算 → 技能冷卻 → 存檔組裝。
2. **參照端逐類換小介面**：零件穩定後，外部呼叫端逐個類別改宣告為
   小介面型別（比照 B3-3 storage 介面，get() 回傳先維持具體類）。
3. **繼承鏈最後處理**：零件都抽完後，L1PcInstance 只剩 facade 與狀態，
   那時再評估 L1Character/L1Object 的去留，爆炸半徑最小。

每輪紀律：一步一 commit、行為不變（公式逐字搬移）、新增零件要有
可獨立執行的測試（純函數以邊界值驗證）、CI Build 雙 JDK＋Smoke
雙模式流程全串 PASS 才下一輪；失敗就 revert 該 commit，preserve
分支與 tag 是退路。

## 多輪試做計畫

| 輪 | 抽什麼 | 怎麼測 | 失敗怎麼退 |
|---|---|---|---|
| 1 | `getEr()` ER 純計算 → `PcCombatStats.er(...)` | 新增 PcCombatStatsTest 邊界值（職業/等級/DEX/技能旗標），CI 執行；流程全串 | revert 該 commit |
| 2 | 傷害減免等同類純計算（getDamageReductionByArmor1/2 周邊） | 同上擴充測試 | 同上 |
| 3 | 背包/技能冷卻中邊界最清楚的一組（試做後再定） | 流程全串＋零件測試 | 同上 |

## 試做紀錄

（每輪完成後填：抽了什麼、L1PcInstance 行數變化、測試結果、下一輪候選）

### 第一輪（完成）：ER 純計算

- 抽出：`getEr()` 公式 → `com.lineage.server.model.PcCombatStats.er(...)`
  （值輸入：職業旗標/等級/DEX/originalEr/技能旗標），舊方法轉呼叫。
- L1PcInstance：7,671 → 7,639 行（-32）。
- 測試：`PcCombatStatsTest` 8 個邊界值 CI 執行 PASS；
  Build run 50353897776 success、Smoke run 50354291021 雙模式 success。
- Commit `a8aa68d`。

### 第二輪（完成）：HP/MP 回復判定

- 抽出：`regenMax/isRegenHp/isRegenMp` → `PcRegenRules`
  （等級門檻表、負重/飽食門、技能 bypass、MP 門檻 64）。
- L1PcInstance：7,639 → 7,610 行（-29，累計 -61）。
- 測試：`PcRegenRulesTest` 17 個邊界值 PASS。
- 過程：Build run 50354770014 JDK21 job 因未使用 Android plugin
  解析失敗（同 commit JDK17 綠），第三輪後以移除 root 未使用
  plugin alias 修復（`7330feb`），Build run 50355588318 雙綠。
- Commit `c42aab5`。

### 第三輪（完成）：正義值階級判定

- 抽出：`lawfulUpdate` 區間檢查 → `PcLawfulTier.tier(lawful)`
  （JUSTICE/EVIL L1-L3 與 NONE），封包與旗標仍留 L1PcInstance。
- L1PcInstance：7,610 行（區間改呼叫，行數不變，累計 -61）。
- 測試：`PcLawfulTierTest` 19 個區間邊界（含 32767/-32768）PASS；
  Smoke run 50356160130 雙模式流程全串 success。tag `0.0.k`。
- Commit `8e97094`。

### 第四輪（完成）：背包最大負重純計算

- 抽出：`getMaxWeight()` 公式 → `PcWeightRules.maxWeight(...)`
  （STR/CON 基準、weightUP、裝甲減重、減重術 +180、原始能力減重、
  伺服器倍率），狀態讀取仍留 L1PcInstance，舊方法轉呼叫。
- L1PcInstance：7,610 → 7,592 行（-18，累計 -79）。
- 測試：`PcWeightRulesTest` 6 個邊界值 PASS；
  Build run 50359030021 success、Smoke run 50359035243 雙模式
  （source jar，階段 G 後）流程全串 success。
- Commit `05da7f7`。

### 第五輪（完成）：技能冷卻判定

- 抽出：散在四處的冷卻判定 → `PcSkillCooldownRules`
  （C_UseSkill 延遲擋施法、L1SkillUse reuseDelay>0 啟動延遲、
  L1PcInstance 隱身延遲計數與 3000ms、skillHardDelay 400ms），
  狀態與排程仍留原呼叫端。
- L1PcInstance：7,592 → 7,593 行（+1 import；本輪是判定集中，
  不是瘦身）。
- 測試：`PcSkillCooldownRulesTest` 11 個邊界值 PASS；
  Build run 50359595764 success、Smoke run 50359601968 雙模式
  流程全串 success。tag `0.0.m`。
- Commit `f79d631`。

### 下一輪候選

- 傷害減免目前是狀態欄位（非純計算），屬「再狀態」階段，
  需先設計狀態零件（PcArmorModifiers 之類）再抽。
- 參照端換小介面與繼承鏈處理仍排在零件抽取之後。
