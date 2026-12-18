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
