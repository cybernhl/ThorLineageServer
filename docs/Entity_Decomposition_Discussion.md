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

### 第六輪設計（先行）：傷害減免狀態零件 PcArmorModifiers

第一個狀態零件，先設計後抽取（設計與抽取分兩個 commit）。
範圍只含傷害減免五個狀態欄位，不含相鄰的命中／傷害／弓系
modifier（那是另一組，之後另輪），也不改任何公式與單位。

狀態欄位清單（皆 private、初始 0、只經 add/get 存取，無 setter）：

| 欄位 | 型別 | 語意 | 寫入者（add，卸下時傳負值） | 讀取者 |
|---|---|---|---|---|
| `_damageReductionByArmor` | int | 防具固定減免；讀取時 >10 走隨機：`10 + nextInt(v-10) + 1`（即 11..v），<=10（含負值）原值回傳 | L1EquipmentSlot（裝備 damage_reduction）、Effect_Reduction_dmg（套裝）、Doll_DmgDown、CardSet、AbilityData、L1WilliamEnchantOrginal(1) | L1AttackPc、L1AttackNpc、L1MagicPc、L1MagicNpc |
| `_damageReductionByArmor1` | double | 強化減免比例；add 時 `+= i/100D` | 僅 L1EquipmentSlot，且傳入的 wldmgjm 目前恆為 0（死值，保留行為） | L1MagicNpc（`dmg -= dmg * v`） |
| `_damageReductionByArmor2` | double | 強化減免（原始值）；add 時 `+= i`，與 Armor1 單位不對稱，原樣保留不「修正」 | 僅 L1EquipmentSlot，mfdmgjm 目前恆為 0（同上） | L1MagicPc（`dmg -= dmg * v`） |
| `_reduction_dmg` | int | 套裝減免物理傷害 | 僅 ItemUseTable（add_reduction_dmg）；套裝 Effect_Reduction_dmg 實際走 addDamageReductionByArmor、歸第一欄 | L1AttackPc、L1AttackNpc（與 ByArmor 相加） |
| `_magic_reduction_dmg` | int | 套裝減免魔法傷害 | Effect_Magic_reduction_dmg、CardSet、AbilityData、ItemUseTable | L1MagicMode（`dmg += v`，正負號原樣保留） |

介面形狀（`com.lineage.server.model.PcArmorModifiers`，比照前五輪零件放 model 包）：

- `final class implements Serializable`（serialVersionUID=1L）：
  L1Object implements Serializable，零件不可破壞既有序列化鏈，
  即使目前 grep 無 ObjectOutputStream 實際使用。
- 方法與 L1PcInstance 舊方法一對一同名，舊方法只轉呼叫，
  外部呼叫端（上表讀寫者）零改動：
  `addDamageReductionByArmor(int)`、`addDamageReductionByArmor1(int)`、
  `addDamageReductionByArmor2(int)`、`getDamageReductionByArmor1()`、
  `getDamageReductionByArmor2()`、`addReductionDmg(int)`／`getReductionDmg()`
  （對應舊 `add_reduction_dmg`／`get_reduction_dmg`）、
  `addMagicReductionDmg(int)`／`getMagicReductionDmg()`
  （對應舊 `add_magic_reduction_dmg`／`get_magic_reduction_dmg`）。
- 唯一例外：`getDamageReductionByArmor(Random)` 把隨機源當參數傳入。
  原公式用 L1PcInstance 的 static `_random`（全域共用、其他地方也用），
  零件不自建 Random、不改變隨機序列來源；傳入也讓邊界測試可用
  stub Random 驗 10/11 門檻與 11..v 區間上下界。
- 不提供 setter、不提供 reset：現況沒有任何重置路徑，
  加了就是新行為，不在本輪。

與 L1PcInstance 生命週期關係：

- 每個 L1PcInstance 持有一份 `private final PcArmorModifiers _armorModifiers`
  （欄位初始化建立，與 Pc 同生共死；Pc 本身無明確 dispose 路徑觸及這五欄）。
- 不進 DB：storage／datatables 無這五欄的存取（ArmorSetTable 的
  reduction_dmg 是套裝模板欄位、ItemUseTable 是寫入者，皆非 Pc 存檔），
  登入後由裝備／套裝／娃娃等效果重新 add 累積，與現況相同。
- 執行緒：現況五欄皆無同步（add/get 裸存取），零件維持同樣語意，
  不在本輪加鎖改變行為。

邊界測試（PcArmorModifiersTest，進 CI Build 比照前五輪）：
初始全 0；add/負值卸下對稱歸零；ByArmor 門檻 10 原值、11 恆 11、
20 時 stub Random 下界 11／上界 20、負值原值；
Armor1 加 50 得 0.5、Armor2 加 3 得 3.0（單位不對稱鎖定）；
reduction／magic 兩欄獨立累積不互串。

### 第六輪（完成）：傷害減免狀態零件 PcArmorModifiers

- 設計 commit `3db94a8`（上節）；抽取 commit `6104090`：
  五欄搬入 `PcArmorModifiers`（Serializable、每 Pc 一份 final），
  L1PcInstance 舊方法一對一轉呼叫，外部讀寫者零改動；公式/單位逐字，
  Armor1/2 getter 內死註解碼隨欄位移除。
- L1PcInstance：7,592 → 7,538 行（-54，累計自 7,671 起 -133；
  行數以 wc -l 計，先前文件 7,593 為含尾行差異）。
- 測試：`PcArmorModifiersTest` 19 個邊界值 PASS（初始 0、門檻 10/11、
  20 區間上下界、負值原值、Armor1 比例 vs Armor2 原始值、兩套裝欄獨立）。
- CI：設計步 Build run 50414307516 success；Smoke 首兩跑
  50414312339／50414680998 因 Maven Central 429 交替腿失敗
  （smoke 無 Gradle cache、每跑全量下載），以 `d7eafea` 補 cache 後
  Build 50415232314／Smoke 50415236968 雙模式 success。
  抽取步 Build 50415525780（JDK 17/21，含新測試）／
  Smoke 50415529338 雙模式流程全串 success。tag `0.0.o`。

### 第十輪設計（先行）：命中/傷害/弓系狀態零件 PcArmorOffenseModifiers

第二個狀態零件，比照第六輪形狀，先設計後抽取（設計與抽取分兩個 commit）。
範圍只含緊鄰 PcArmorModifiers 的四個進攻 modifier 欄位，不含
_originalBowHitup/_baseBowHitup 等原始/基礎能力欄位（有 reset 與
等級公式，另一組），也不改任何公式與單位。注意物品模板
（L1Item 等）有同名 getHitModifierByArmor 等方法，那是模板欄位、
與 Pc 這四欄無關，不在本輪。

狀態欄位清單（皆 private int、初始 0、只經 add/get 存取，無 setter）：

| 欄位 | 語意 | 寫入者（add，卸下時傳負值） | 讀取者 |
|---|---|---|---|
| `_hitModifierByArmor` | 防具增加物理命中 | L1EquipmentSlot（裝備 hit_modifier）、CardSet（addHit） | L1AttackPc（命中率，近戰兩處） |
| `_dmgModifierByArmor` | 防具增加物理傷害 | L1EquipmentSlot（dmg_modifier）、CardSet（addDmg） | L1AttackPc（傷害，近戰兩處） |
| `_bowHitModifierByArmor` | 防具增加遠距離物理命中 | L1EquipmentSlot（bow_hit_modifier）、CardSet（addBowHit） | L1AttackPc（命中率，弓兩處） |
| `_bowDmgModifierByArmor` | 防具增加遠距離物理傷害 | L1EquipmentSlot（bow_dmg_modifier）、CardSet（addBowDmg） | L1AttackPc（傷害，弓兩處） |

介面形狀（`com.lineage.server.model.PcArmorOffenseModifiers`）：

- `final class implements Serializable`（serialVersionUID=1L），
  理由同第六輪：不破壞 L1Object 序列化鏈。
- 方法與 L1PcInstance 舊方法一對一同名
  （add/getHitModifierByArmor、add/getDmgModifierByArmor、
  add/getBowHitModifierByArmor、add/getBowDmgModifierByArmor），
  舊方法只轉呼叫，外部讀寫者（上表）零改動。
- 不提供 setter、不提供 reset：現況無重置路徑，加了就是新行為。

生命週期：每 Pc 一份 `private final PcArmorOffenseModifiers`，
欄位初始化建立、與 Pc 同生共死；不進 DB（storage/datatables 無
這四欄的 Pc 存檔存取，ItemMapper 的 hit_modifier 等是物品模板欄），
登入後由裝備/CardSet 重新 add 累積，與現況相同。
執行緒維持現況無同步，不在本輪加鎖。

邊界測試（PcArmorOffenseModifiersTest，進 CI Build）：
初始全 0；四欄各自 add/負值卸下對稱歸零；四欄獨立累積不互串；
負值原值回傳（無夾取）。

### 下一輪候選（掃描結果）

- 第七輪（完成）：經驗懲罰/恢復比率表 → `PcExpPenaltyRules`
  （deathPenaltyExp/resExpAmount(level, needExp)，ExpTable 查詢與 addExp
  留 L1PcInstance；兩表低等級不對稱——懲罰 1-10 為 0、恢復 1-44 為 5%——原樣保留）。
  L1PcInstance 7,538 → 7,462 行（-76，累計 -209）。
  PcExpPenaltyRulesTest 23 邊界值 PASS。Commit `5ed4b70`，
  Build 50416377445／Smoke 50416381125 雙模式 success。tag `0.0.p`。
- 第八輪（完成）：屬性抗性係數 → `PcElementalResistRules`
  （coefficient/applyResist，MR 減半擲骰與抗性讀取留 L1PcInstance；
  係數 <=0（resist>=112）傷害原樣不套用的既有怪行為保留並以測試鎖定）。
  L1PcInstance 7,462 → 7,449 行（-13，累計自 7,671 起 -222）。
  PcElementalResistRulesTest 17 邊界值 PASS。Commit `e43012f`，
  Build 50417283020／Smoke 50417287696 雙模式 success。tag `0.0.q`。
- 第九輪（完成）：PK 正義值懲罰公式 → `PcPkLawfulRules`
  （死亡處理內 fightPc 與寵物 lastAttacker 兩段重複公式合一；
  level<50 用 -(level^2<<2)、否則 -(int)(level^3*0.08)，再與
  lawful-1000 取較小、下限 -32768。fightPc 段多被害者 pinkName
  歸零、寵物段沒有——以三參數／兩參數入口保留不對稱，不擅自統一；
  PK 計數、封包、setLawful 留 L1PcInstance）。
  L1PcInstance 7,449 → 7,415 行（-34，累計自 7,671 起 -256）。
  PcPkLawfulRulesTest 22 邊界值 PASS（49/50 門檻、-1000 夾取邊界、
  -32768 公式與夾取兩路、pinkName 差異）。Commit `bccb3ff`，
  Build 50418213912（JDK 17/21，含新測試）／Smoke 50418818463
  雙模式流程全串 success。tag `0.0.r`。
- 第十輪（完成）：命中/傷害/弓系狀態零件 `PcArmorOffenseModifiers`
  （設計 commit `55c0fce`，上節；抽取 commit `9fdf385`：四欄搬入
  Serializable 零件、每 Pc 一份 final，舊方法一對一轉呼叫，
  L1EquipmentSlot/CardSet 寫入與 L1AttackPc 讀取零改動；
  物品模板同名方法不在範圍）。
  L1PcInstance 7,415 → 7,412 行（-3，狀態零件以邊界隔離為主；
  累計自 7,671 起 -259）。
  PcArmorOffenseModifiersTest 15 邊界值 PASS（初始 0、四欄獨立、
  疊加、卸下歸零、負值原值）。
  CI：設計步 Build 50419866263／Smoke 50420045172 success；
  抽取步 Build 50420452546（JDK 17/21，含新測試）／
  Smoke 50420672511 雙模式流程全串 success。tag `0.0.s`。
- 第十一輪（完成）：連續魔法減傷表 → `PcMagicDamageReductionRules`
  （邊界掃描確認清楚才做：static 表只在 isMagicDamager 使用、
  load() 唯一呼叫者 GameServer 啟動、_oldTime 無外部存取；
  表與 reduce 公式逐字搬移，_oldTime 時間狀態與 load/isMagicDamager
  入口留 L1PcInstance 轉呼叫，負傷害不更新 _oldTime 的原邏輯保留；
  load() 未呼叫時表空、傷害原樣的既有行為以測試鎖定）。
  L1PcInstance 7,412 → 7,396 行（-16，累計自 7,671 起 -275）。
  PcMagicDamageReductionRulesTest 18 邊界值 PASS（load 前空表、
  2000/1901/1900/100/99/1 表階梯、0/負/>2000 查無值、負傷害原樣）。
  Commit `ed5d53d`，Build 50421679601（JDK 17/21，含新測試）／
  Smoke 50421880233 雙模式流程全串 success。tag `0.0.t`。
- 第十二輪（完成）：負重狀態組 → `PcWeightState`
  （_weightUP 比例初始 1.0、add 以 i/100 累加；_weightReduction；
  original Str/Con 減重由 resetOriginal*WeightReduction 依
  L1PcOriginal 計算後 set 回零件。舊方法轉呼叫，
  L1EquipmentSlot/Doll_Weight/技能寫入與 getMaxWeight 讀取零改動）。
  L1PcInstance 7,396 → 7,376 行（-20，累計自 7,671 起 -295）。
  PcWeightStateTest 15 邊界值 PASS（初始、比例加卸、負值無夾取、
  減重疊加、original 兩欄獨立）。Commit `87ee01b`，
  Build 50440441345（JDK 17/21，含新測試）／
  Smoke 50440443871 雙模式流程全串 success。tag `0.0.u`。
- 第十三輪（完成）：套裝/鄰近 modifier 組 → `PcSetModifiers`
  （_magic_modifier_dmg 套裝魔傷、_dmgDown 副助減免、_evasion 迴避、
  _expadd 經驗增加比例。命名不一致原樣保留：set_dmgDown 賦值、
  set_evasion/set_expadd 名 set 實累加。舊方法轉呼叫，
  CardSet/Effect_Magic_modifier_dmg/Doll/L1EquipmentSlot 寫入與
  L1MagicMode/L1AttackMode/CalcExp 讀取零改動）。
  L1PcInstance 7,376 → 7,348 行（-28，累計自 7,671 起 -323）。
  PcSetModifiersTest 16 邊界值 PASS。Commit `9d1e4c1`，
  Build 50440996783（JDK 17/21，含新測試）／
  Smoke 50440999428 雙模式流程全串 success。tag `0.0.v`。
- 第十四輪（完成）：機率 modifier 組 → `PcChanceModifiers`
  （_int1/_int2 機率攻擊、_dd1/_dd2 機率減免，set 名實累加；
  擲骰判定逐字：機率 0 不擲骰、(nextInt(100)+1)<=機率觸發、
  >=100 必觸發、負值永不觸發。roll 回 Integer，null=未觸發，
  觸發時 doll show_action 副作用留 L1PcInstance）。
  L1PcInstance 7,348 → 7,323 行（-25，累計自 7,671 起 -348）。
  PcChanceModifiersTest 13 邊界值 PASS。Commit `1d8fc06`，
  Build 50441572554（JDK 17/21，含新測試）／
  Smoke 50441576414 雙模式流程全串 success。tag `0.0.w`。
- 第十五輪（完成）：original 能力補正組 → `PcOriginalStats`
  （19 欄：出生六圍、Ac/Er、Dmgup/BowDmgup/Hitup/BowHitup/Mr/
  MagicHit/MagicCritical/MagicConsumeReduction/MagicDamage/Hpup/Mpup；
  resetOriginal* 仍依 L1PcOriginal 計算後 set 回零件，addMr/addAc
  副作用留原處；getOriginalBowHitup=Hitup+BowHitup 怪癖保留；
  public _originalHpr/_originalMpr 不動，避免改外部介面）。
  L1PcInstance 7,323 → 7,224 行（-99，累計自 7,671 起 -447）。
  PcOriginalStatsTest 40 邊界值 PASS。Commit `f02afcf`，
  Build 50442246660（JDK 17/21，含新測試）／
  Smoke 50442249834 雙模式流程全串 success。tag `0.0.x`。
- 第十六輪（完成）：base 能力組 → `PcBaseStats`
  （14 欄：MaxHp/MaxMp/Ac、base 六圍、Dmgup/BowDmgup/Hitup/
  BowHitup/Mr；addBase* 夾取公式搬為 clamp*，addX 差額副作用與
  resetBase* 計算留原處、順序不變。怪癖保留：六圍上限 254 非註解
  的 127、MaxMp short 先繞回再夾取）。
  L1PcInstance 7,224 → 7,084 行（-140，累計自 7,671 起 -587）。
  PcBaseStatsTest 41 邊界值 PASS。Commit `a3a76ff`，
  Build 50442717450（JDK 17/21，含新測試）／
  Smoke 50442720893 雙模式流程全串 success。tag `0.0.y`。
- 第十七輪（完成）：regen 狀態組 → `PcRegenState`
  （_hpr/_trueHpr、_mpr/_trueMpr、hpr_add、死欄位 mpr_add 與
  _mpReductionActiveByAwake 照搬不刪、hp/mp regen active/type/state；
  isRegenHp/isRegenMp 判定留原處經 getter 取狀態。怪癖保留：
  true short 繞回、hpr_add 夾 0 無負債 vs trueHpr 有負債）。
  L1PcInstance 7,084 → 7,061 行（-23，累計自 7,671 起 -610）。
  PcRegenStateTest 30 邊界值 PASS。Commit `1a79fd6`，
  Build 50443250372（JDK 17/21，含新測試）／
  Smoke 50443253031 雙模式流程全串 success。tag `0.0.z`。
  （更正：第十二～十四輪測試數實為 15/16/13，先前文件誤記 17/17/14。）
- 第十八輪（完成）：ghost 狀態組 → `PcGhostState`
  （_ghost/_ghostTime 初始 -1/_ghostCanTalk 初始 true/_isReserveGhost
  ＋保存座標四欄；beginGhost/makeReadyEndGhost/endGhost 傳送副作用
  留原處，private setter 維持 private 轉呼叫）。
  L1PcInstance 7,061 → 7,053 行（-8，累計自 7,671 起 -618）。
  PcGhostStateTest 21 邊界值 PASS。Commit `d332949`，
  Build 50443810296（JDK 17/21，含新測試）／
  Smoke 50443813661 雙模式流程全串 success。tag `0.a.a`。
- 第十九輪（完成）：teleport 目的地組 → `PcTeleportState`
  （_teleportX/Y/MapId/Heading 原值存取無夾取，舊方法轉呼叫）。
  L1PcInstance 7,053 → 7,052 行（-1，狀態零件以邊界隔離為主；
  累計自 7,671 起 -619）。PcTeleportStateTest 12 邊界值 PASS。
  Commit `ed16464`，Build 50444363435（JDK 17/21，含新測試）／
  Smoke 50444366523 雙模式流程全串 success。tag `0.a.b`。
- 第二十輪（完成）：doll 計時組 → `PcDollTimerState`
  （doll hpr/mpr/get 值與計算/來源時間、_doll_get 陣列；
  get_doll_get 回內部陣列本體的既有行為保留，舊方法轉呼叫）。
  L1PcInstance 7,052 → 7,045 行（-7，累計自 7,671 起 -626）。
  PcDollTimerStateTest 23 邊界值 PASS。Commit `1b18629`，
  Build 50444906436（JDK 17/21，含新測試）／
  Smoke 50444909864 雙模式流程全串 success。tag `0.a.c`。
- 第二十一輪（完成）：chat 組 → `PcChatState`
  （密語/買賣/世界頻道接收旗標初始 true＋洗畫面計數/時間；
  checkInterval 判定逐字：間隔以第一則時間為基準、>2000 重置
  且本次不計數、count>=3 禁言後 count=1/time=0；禁言副作用
  留原處。過程 Build 50445363381 抓到測試期望誤把間隔當滑動
  窗口，修正測試 `117fd11` 後雙綠，production 未改）。
  L1PcInstance 7,045 → 7,026 行（-19，累計自 7,671 起 -645；
  本批十二～二十一輪 7,396 → 7,026，-370）。
  PcChatStateTest 24 邊界值 PASS。Commit `98d7ca5`＋`117fd11`，
  Build 50445706398（JDK 17/21，含新測試）／
  Smoke 50445709844 雙模式流程全串 success。tag `0.a.d`。
- 第二十二輪（完成）：fishing/cooking 組 → `PcFishingCookingState`
  （_isFishing/_fishX/_fishY 初始 -1、_cookingId 與緊鄰的
  _dessertId；setFishing 一次寫旗標＋座標，flag=false 座標照寫
  不歸 -1 的既有行為保留；onPerceive 內部直讀改走 isFishing()，
  釣魚封包副作用留原處）。
  L1PcInstance 7,025 → 7,017 行（wc -l，累計自 7,671 起 -654；
  先前文件 7,026 為含尾行差異）。
  PcFishingCookingStateTest 17 邊界值 PASS。Commit `5545fc8`，
  Build 50447328400（JDK 17/21，含新測試）／
  Smoke 50447482231 雙模式流程全串 success。tag `0.a.e`。
- 第二十三輪（完成）：renwu 任務計數組 → `PcRenwuState`
  （_renwu1.._renwu5 初始 0、原值存取；怪癖保留：全 repo 無
  setrenwu5，_renwu5 恆 0，零件同樣不提供 setter；
  存取方法亦無外部呼叫者）。
  L1PcInstance 7,017 → 7,015 行（累計自 7,671 起 -656）。
  PcRenwuStateTest 14 邊界值 PASS。Commit `b6bed5c`，
  Build 50448085677（JDK 17/21，含新測試）／
  Smoke 50448229473 雙模式流程全串 success。tag `0.a.f`。
- 第二十四輪（完成）：正義/邪惡守護旗標組 → `PcGuardianState`
  （_jl1.._jl3/_el1.._el3 初始 false；guardianEncounter 優先序
  逐字搬為 guardianIndex()，overUpdate 的 else-if 鏈逐字搬為
  clearFirstActive()——多旗標同時 true 一次只清第一個、回傳
  index 供呼叫端發封包；lawfulUpdate/overUpdate 封包副作用
  留原處）。
  L1PcInstance 7,015 → 6,986 行（累計自 7,671 起 -685）。
  PcGuardianStateTest 20 邊界值 PASS。Commit `098d523`，
  Build 50448834173（JDK 17/21，含新測試）／
  Smoke 50448974454 雙模式流程全串 success。tag `0.a.g`。
- 第二十五輪（完成）：rocksPrison 計時組 → `PcRocksPrisonState`
  （_rocksPrisonTime 奇岩地監、Time2/Time3 限制時間地圖，
  初始 0 原值存取；_rocksPrisonActive 全 repo 無存取者，
  死欄位照搬不刪、零件補存取方法供測試鎖定）。
  L1PcInstance 6,986 → 6,985 行（累計自 7,671 起 -686）。
  PcRocksPrisonStateTest 13 邊界值 PASS。Commit `6e26c17`，
  Build 50449526677（JDK 17/21，含新測試）／
  Smoke 50449676030 雙模式流程全串 success。tag `0.a.h`。
- 第二十六輪（完成）：spr 封包時間組 → `PcSprTimeState`
  （_spr_move_time/_spr_attack_time/_spr_skill_time，long 初始 0
  原值存取；與 SprTable 的速度判定留呼叫端，C_MoveChar/
  C_UseSkill 現為註解死碼，零件只存時間戳）。
  L1PcInstance 6,985 → 6,985 行（累計自 7,671 起 -686）。
  PcSprTimeStateTest 10 邊界值 PASS。Commit `4300210`，
  Build 50450296490（JDK 17/21，含新測試）／
  Smoke 50450484788 雙模式流程全串 success。tag `0.a.i`。
- 第二十七輪（完成）：private shop 組 → `PcPrivateShopState`
  （_sellList/_buyList/_shopChat 初始 null/_isPrivateShop/
  _isTradingInPrivateShop/_partnersPrivateShopItemCount；
  怪癖保留：清單與 shopChat getter 回傳內部物件本體、
  setShopChat 直接換參照不複製；登出清理改經 getter clear）。
  L1PcInstance 6,985 → 6,979 行（累計自 7,671 起 -692）。
  PcPrivateShopStateTest 20 邊界值 PASS。Commit `fe6a28d`，
  Build 50451118099（JDK 17/21，含新測試）／
  Smoke 50451308958 雙模式流程全串 success。tag `0.a.j`。
- 第二十八輪（完成）：trade 組 → `PcTradeState`
  （_tradeID/_tradeOk/_trade_items；怪癖逐字保留：
  add_trade_item 只在 size==16 時擋、經回傳清單本體繞過到
  17 後判定失效不再擋；get_trade_clear 名 get 實清理，
  tradeID 歸 0＋清單清空但不動 tradeOk）。
  L1PcInstance 6,979 → 6,974 行（累計自 7,671 起 -697）。
  PcTradeStateTest 14 邊界值 PASS。Commit `fd60af6`，
  Build 50451872813（JDK 17/21，含新測試）／
  Smoke 50452035638 雙模式流程全串 success。tag `0.a.k`。
- 第二十九輪（完成）：mazu 組 → `PcMazuState`
  （_mazu/_mazu_time 初始 false/0 原值存取；2400 秒到期判定
  留呼叫端 C_Windows/Item_Mazu/Npc_Mazu，零件只存旗標與時間）。
  L1PcInstance 6,974 → 6,975 行（累計自 7,671 起 -696）。
  PcMazuStateTest 9 邊界值 PASS。Commit `ea33067`，
  Build 50452558119（JDK 17/21，含新測試）／
  Smoke 50452728490 雙模式流程全串 success。tag `0.a.l`。
- 第三十輪（完成）：adven/highLevel/bonus/elixir 組 → `PcAdvenStatsState`
  （_advenHp/_advenMp/_highLevel/_bonusStats/_elixirStats 初始 0
  原值存取無夾取；highLevel 只升不降邏輯在 levelUp 呼叫端
  比較後 set，零件不強制，set 更小照收）。
  L1PcInstance 6,975 → 6,973 行（累計自 7,671 起 -698）。
  PcAdvenStatsStateTest 15 邊界值 PASS。Commit `7b4d7f1`，
  Build 50453444796（JDK 17/21，含新測試）／
  Smoke 50453595163 雙模式流程全串 success。tag `0.a.m`。
- 第三十一輪（完成）：profile 雜項組 → `PcProfileState`
  （掃描後選 adven 組之後連續九欄：_elfAttr/_expRes/_partnerId/
  _onlineStatus/_homeTownId/_contribution/_hellTime/_banned/_food；
  怪癖保留：set_food 只夾上限 225 不夾下限、addContribution
  累加且 synchronized 留 L1PcInstance 舊方法、regen 判定改經
  get_food() 讀取）。
  L1PcInstance 6,973 → 6,964 行（累計自 7,671 起 -707；
  本批二十二～三十一輪 7,025 → 6,964，-61，Pc 零件 21→31 個，
  新增邊界測試 160 檢查全進 CI Build）。
  PcProfileStateTest 28 邊界值 PASS。Commit `8c15041`，
  Build 50454267705（JDK 17/21，含新測試）／
  Smoke 50454412725 雙模式流程全串 success。tag `0.a.n`。
- 第三十二輪（完成）：掛機組 → `PcGuajiState`
  （_gongji/_gjsy/_DmgMessage1/_isAutoHpType/_HpPercent/
  _lslocx/_lslocy/_guajikg/_sanchong/_lieyang/_guanj/_limao/
  _gjslz 十三欄初始 0/false 原值存取無夾取；_pvp 非掛機留原處）。
  L1PcInstance 6,964 → 6,954 行（累計自 7,671 起 -717）。
  PcGuajiStateTest 31 邊界值 PASS。Commit `e536be5`，
  Build 50455685780（JDK 17/21，含新測試）／
  Smoke 50455689206 雙模式流程全串 success。tag `0.a.o`。
- 第三十三輪（完成）：board 留言組 → `PcBoardState`
  （_board_title/_board_content 初始 null 原值存取、set null 照收）。
  L1PcInstance 6,954 → 6,955 行（累計自 7,671 起 -716，邊界隔離輪）。
  PcBoardStateTest 9 邊界值 PASS。Commit `1336d0f`；首跑 Build
  50456342239 JDK17 job 因 Maven Central 429 紅（JDK21 綠、Smoke
  50456344966 success），空 commit `2b90cb8` 重觸發 Build
  50456580020（JDK 17/21，含新測試）／Smoke 50456582918
  雙模式流程全串 success。tag `0.a.p`。
- 第三十四輪（完成）：temp_adena 組 → `PcTempAdenaState`
  （_temp_adena/_shopAdenaRecord 初始 0 原值存取無夾取）。
  L1PcInstance 6,955 → 6,956 行（累計自 7,671 起 -715，邊界隔離輪）。
  PcTempAdenaStateTest 9 邊界值 PASS。Commit `98f3ce0`，
  Build 50457064035（JDK 17/21，含新測試）／
  Smoke 50457066675 雙模式流程全串 success。tag `0.a.q`。
- 第三十五輪（完成）：PK/clan/sex 組 → `PcPkClanState`
  （_PKcount/_PkCountForElf/_clanid/clanname/_clanRank/_sex；
  set_sex (byte) 截斷怪癖保留，getClan() 查 WorldClan 留原處）。
  L1PcInstance 6,956 → 6,953 行（累計自 7,671 起 -718）。
  PcPkClanStateTest 19 邊界值 PASS。Commit `6f8ea91`，Build
  50457655372（JDK 17/21）success；首跑 Smoke 50457658947 mysql
  job 因 Maven Central 429 紅（sqlite 綠），空 commit `4cf370a`
  重觸發 Build 50457910734／Smoke 50457914185 雙模式流程全串
  success。tag `0.a.r`。
- 第三十六輪（完成）：mobdrop 組 → `PcMobDropState`
  （mobdrop_list/mobdropIndex/drop_monster_name/hp/max_index＋
  mobDropPage 組頁純邏輯；setMobDropList 頁碼歸 0＋清單參照
  不複製、pageSize length/10 整除、越界拋例外，怪癖保留；
  封包留 showMobDropPage）。
  L1PcInstance 6,953 → 6,945 行（累計自 7,671 起 -726）。
  PcMobDropStateTest 14 邊界值 PASS。Commit `838e08a`，
  Build 50458432895（JDK 17/21，含新測試）／
  Smoke 50458436102 雙模式流程全串 success。tag `0.a.s`。
- 第三十七輪（完成）：bossDmg/pvpDmg 組 → `PcDamageRecordState`
  （怪癖保留：addBossDmg 名 add 實賦值覆蓋、addPVPDmg 才累加）。
  L1PcInstance 6,945 → 6,946 行（累計自 7,671 起 -725，邊界隔離輪）。
  PcDamageRecordStateTest 10 邊界值 PASS。Commit `ac88fca`，
  Build 50459088369（JDK 17/21，含新測試）／
  Smoke 50459091499 雙模式流程全串 success。tag `0.a.t`。
- 第三十八輪（完成）：hardDelay 旗標組 → `PcHardDelayState`
  （_isHardDelay/_isskillHardDelay/_firstAttack；
  skillHardDelay.onHardUse(this) 副作用留舊方法）。
  L1PcInstance 6,946 → 6,946 行（累計自 7,671 起 -725，邊界隔離輪）。
  PcHardDelayStateTest 12 邊界值 PASS。Commit `ef8ada9`，
  Build 50459751938（JDK 17/21，含新測試）／
  Smoke 50459754269 雙模式流程全串 success。tag `0.a.u`。
- 第三十九輪（完成）：fafurion 組 → `PcFafurionState`
  （_elitePlateMail_Fafurion/_fafurion_hpmin/_fafurion_hpmax＋
  rollHeal 受擊回復擲骰；nextInt(1000) <= rate 含等號怪癖保留，
  封包副作用以 onTrigger 保持兩次擲骰之間時機；鄰近
  package-private _venom_resist 跳過不動，理由見下）。
  L1PcInstance 6,946 → 6,939 行（累計自 7,671 起 -732；
  commit message 誤記 6,942，以此更正）。
  PcFafurionStateTest 18 邊界值 PASS。Commit `f124990`，
  Build 50460598209（JDK 17/21，含新測試）／
  Smoke 50460601495 雙模式流程全串 success。tag `0.a.v`。
- 第四十輪（完成）：CardUseCount 組 → `PcCardLimitState`
  （_CardUseCount/_ExpNotLose/_ItemNotLose 原值存取無夾取）。
  L1PcInstance 6,939 → 6,939 行（累計自 7,671 起 -732，邊界隔離輪）。
  PcCardLimitStateTest 10 邊界值 PASS。Commit `932610d`，
  Build 50461111935（JDK 17/21，含新測試）／
  Smoke 50461115847 雙模式流程全串 success。tag `0.a.w`。
- 第四十一輪（完成）：old_lawful/old_exp 組 → `PcChangeTrackState`
  （markLawfulChanged/markExpChanged 比對＋更新；初始 0 與傳入 0
  相同不算變更，封包留 onChangeLawful/onChangeExp）。
  L1PcInstance 6,939 → 6,938 行（累計自 7,671 起 -733；
  本批三十二～四十一輪 6,964 → 6,938，-26，Pc 零件 31→41 個，
  新增邊界測試 149 檢查全進 CI Build）。
  PcChangeTrackStateTest 17 邊界值 PASS。Commit `f0b2c47`，
  Build 50461634208（JDK 17/21，含新測試）／
  Smoke 50461637566 雙模式流程全串 success。tag `0.a.x`。
- 第四十二輪（完成）：頂部旗標組 → `PcTopFlagState`
  （_isKill/charSelect/moveErrorCount/moveStatus/
  useSkillPacketTick/shopObjectId/isFV/dropPartyMsg/superFlyRing；
  charSelect 無 setter 恆 false、shopObjectId 初始 -1、
  技能封包間隔 <150ms 擋且不更新、dropPartyMsg toggle
  封包留原處、isSuprtFlyRing 拼字保留）。
  L1PcInstance 6,938 → 6,920 行（累計自 7,671 起 -751）。
  PcTopFlagStateTest 27 邊界值 PASS。Commit `d4182a1`，
  Build 50463501636（JDK 17/21，含新測試）／
  Smoke 50463663674 雙模式流程全串 success。tag `0.a.y`。
- 第四十三輪（完成）：_isCHAOTIC → `PcChaoticState`
  （原值存取無夾取；混亂效果封包留 sendVisualEffectAtTeleport）。
  L1PcInstance 6,920 → 6,922 行（累計自 7,671 起 -749，邊界隔離輪）。
  PcChaoticStateTest 6 邊界值 PASS。Commit `1acaf55`，
  Build 50464262555（JDK 17/21，含新測試）／
  Smoke 50464428892 雙模式流程全串 success。tag `0.a.z`。
- 第四十四輪（完成）：fight/callClan 組 → `PcFightClanState`
  （_fightId/_callClanId/_callClanHeading 原值存取無夾取，
  面向範圍不驗證）。
  L1PcInstance 6,922 → 6,922 行（累計自 7,671 起 -749，
  邊界隔離輪；commit message 誤記 6,921，以此更正）。
  PcFightClanStateTest 12 邊界值 PASS。Commit `46483a7`，
  Build 50465070712（JDK 17/21，含新測試）／
  Smoke 50465205864 雙模式流程全串 success。tag `0.b.a`。
- 第四十五輪（完成）：_text 組 → `PcTextState`
  （_text/_textByte 初始 null；參照原樣存取不複製，
  getTextByte 回傳本體、外部改內容即改零件內值）。
  L1PcInstance 6,922 → 6,923 行（累計自 7,671 起 -748，邊界隔離輪）。
  PcTextStateTest 12 邊界值 PASS。Commit `7ebac98`，
  Build 50465827268（JDK 17/21，含新測試）／
  Smoke 50466117445 雙模式流程全串 success。tag `0.b.b`。
- 第四十六輪（完成）：rname/retitle/repass 組 → `PcResetFlagState`
  （_rname/pcShopReName/_retitle/_repass；rename/retitle/repass
  與 is_rname/is_retitle/is_repass 命名不對稱、_repass 為 int
  非 boolean，原樣保留）。
  L1PcInstance 6,923 → 6,922 行（累計自 7,671 起 -749）。
  PcResetFlagStateTest 14 邊界值 PASS。Commit `25ea626`，
  Build 50466737955（JDK 17/21，含新測試）／
  Smoke 50466894861 雙模式流程全串 success。tag `0.b.c`。
- 第四十七輪（完成）：_pvp → `PcPvpState`
  （原值存取無夾取；setPVP/isPVP 全大寫保留）。
  L1PcInstance 6,922 → 6,924 行（累計自 7,671 起 -747，邊界隔離輪）。
  PcPvpStateTest 6 邊界值 PASS。Commit `948e429`，
  Build 50467518506（JDK 17/21，含新測試）／
  Smoke 50467643072 雙模式流程全串 success。tag `0.b.d`。
- 第四十八輪（完成）：_lastPk 組 → `PcLastPkState`
  （_lastPk/_lastPkForElf＋isWanted/isWantedForElf 到期判定；
  嚴格大於門檻才到期、恰等於 1 小時／24 小時仍算手配中、
  到期清除為 null，now 由呼叫端傳入）。
  L1PcInstance 6,924 → 6,910 行（累計自 7,671 起 -761）。
  PcLastPkStateTest 20 邊界值 PASS。Commit `d05a64e`，
  Build 50468259887（JDK 17/21，含新測試）／
  Smoke 50468435215 雙模式流程全串 success。tag `0.b.e`。
- 第四十九輪（完成）：_oleLocX/Y → `PcOleLocState`
  （移動前座標暫存，原值存取無夾取，Ole 拼字保留）。
  L1PcInstance 6,910 → 6,911 行（累計自 7,671 起 -760，邊界隔離輪）。
  PcOleLocStateTest 8 邊界值 PASS。Commit `01912b3`，
  Build 50469091923（JDK 17/21，含新測試）／
  Smoke 50469271180 雙模式流程全串 success。tag `0.b.f`。
- 第五十輪（完成）：_actionId/_unfreezingTime → `PcActionState`
  （表情動作代號初始 -1＋解除卡點，原值存取無夾取）。
  L1PcInstance 6,911 → 6,912 行（累計自 7,671 起 -759，邊界隔離輪）。
  PcActionStateTest 9 邊界值 PASS。Commit `e6bb694`，
  Build 50469973231（JDK 17/21，含新測試）／
  Smoke 50470146698 雙模式流程全串 success。tag `0.b.g`。
- 第五十一輪（完成）：delete_time/up_hp_potion 組 → `PcDeathPotionState`
  （死亡時間＋藥水 HP 恢復增加，原值存取無夾取）。
  L1PcInstance 6,912 → 6,913 行（累計自 7,671 起 -758，
  邊界隔離輪；本批四十二～五十一輪 6,938 → 6,913，-25，
  Pc 零件 41→51 個，新增邊界測試 121 檢查全進 CI Build）。
  PcDeathPotionStateTest 10 邊界值 PASS。Commit `728da96`；
  首跑 Build 50470803044 JDK21 因 Maven Central 429 紅
  （JDK17 綠，commons-codec pom），空 commit `5dae454`
  重觸發 Build 50470963508（JDK 17/21，含新測試）／
  Smoke 50471081011 雙模式流程全串 success。tag `0.b.h`。
- 第五十二輪（完成）：charReset/召喚/變身選單組 → `PcCharResetState`。
  L1PcInstance 6,913 → 6,911 行（累計自 7,671 起 -760）。
  PcCharResetStateTest 19 邊界值 PASS；首跑 Build 50481723756 JDK21 因 Maven Central 429 紅（JDK17 綠、Smoke 50481730421 success），空 commit `6b2ef90` 重觸發。Commit `746f003`，
  Build 50482776060（JDK 17/21，含新測試）／
  Smoke 50482779731 雙模式流程全串 success。tag `0.b.i`。
- 第五十三輪（完成）：mode_id/check_item/global_time 組 → `PcModeCheckState`。
  L1PcInstance 6,911 → 6,911 行（累計自 7,671 起 -760，邊界隔離輪）。
  PcModeCheckStateTest 12 邊界值 PASS（commit message 誤記 6,910 更正於此）；首跑 Build 50483443252 success、Smoke 50483446811 mysql 因 Maven Central 429 紅（sqlite 綠），空 commit `209a90d` 重觸發。Commit `ec88153`，
  Build 50484151828（JDK 17/21，含新測試）／
  Smoke 50484158202 雙模式流程全串 success。tag `0.b.j`。
- 第五十四輪（完成）：OtherExpByItem/OtherName 組 → `PcOtherState`。
  L1PcInstance 6,911 → 6,911 行（累計自 7,671 起 -760，邊界隔離輪）。
  PcOtherStateTest 11 邊界值 PASS。Commit `fdddb33`，
  Build 50484681108（JDK 17/21，含新測試）／
  Smoke 50484685263 雙模式流程全串 success。tag `0.b.k`。
- 第五十五輪（完成）：fwgj/craftkey 組 → `PcCraftState`。
  L1PcInstance 6,911 → 6,912 行（累計自 7,671 起 -759，邊界隔離輪）。
  PcCraftStateTest 11 邊界值 PASS。Commit `103586c`，
  Build 50485244119（JDK 17/21，含新測試）／
  Smoke 50485247339 雙模式流程全串 success。tag `0.b.l`。
- 第五十六輪（完成）：Chack_game/check_plugin_tick/BossSeachPage 組 → `PcCheckGameState`。
  L1PcInstance 6,912 → 6,912 行（累計自 7,671 起 -759，邊界隔離輪）。
  PcCheckGameStateTest 12 邊界值 PASS（commit message 誤記 6,911 更正於此）。Commit `1a4c8bf`，
  Build 50485735131（JDK 17/21，含新測試）／
  Smoke 50485738192 雙模式流程全串 success。tag `0.b.m`。
- 第五十七輪（完成）：tempID/teleport/drink/gres/pinkName 組 → `PcTempFlagState`。
  L1PcInstance 6,912 → 6,910 行（累計自 7,671 起 -761）。
  PcTempFlagStateTest 18 邊界值 PASS（setTeleport 解除目標副作用留舊方法）。Commit `eebf01a`，
  Build 50486456888（JDK 17/21，含新測試）／
  Smoke 50486459997 雙模式流程全串 success。tag `0.b.n`。
- 第五十八輪（完成）：invisDelayCounter → `PcInvisDelayState`。
  L1PcInstance 6,910 → 6,912 行（累計自 7,671 起 -759，邊界隔離輪）。
  PcInvisDelayStateTest 10 邊界值 PASS（counter>0 才 active、恰 0 inactive、負值不夾取；monitor/排程留原處）。Commit `605f36e`，
  Build 50487052460（JDK 17/21，含新測試）／
  Smoke 50487055114 雙模式流程全串 success。tag `0.b.o`。
- 第五十九輪（完成）：hasteItemEquipped/gresValid 組 → `PcHasteGresState`。
  L1PcInstance 6,912 → 6,913 行（累計自 7,671 起 -758，邊界隔離輪）。
  PcHasteGresStateTest 11 邊界值 PASS（haste 只有累加無 setter、可成負值；setGresValid 仍 private）；首跑 Build 50487610473 success、Smoke 50487613181 sqlite 因 Maven Central 429 紅（mysql 綠），空 commit `c22f061` 重觸發。Commit `cf4a1d8`，
  Build 50487924260（JDK 17/21，含新測試）／
  Smoke 50487927557 雙模式流程全串 success。tag `0.b.p`。
- 第六十輪（完成）：tempCharGfxAtDead → `PcTempCharGfxState`。
  L1PcInstance 6,913 → 6,915 行（累計自 7,671 起 -756，邊界隔離輪）。
  PcTempCharGfxStateTest 5 邊界值 PASS（setter 仍 private；commit message 誤記 6,914 更正於此）。Commit `e532205`，
  Build 50488455358（JDK 17/21，含新測試）／
  Smoke 50488458739 雙模式流程全串 success。tag `0.b.q`。
- 第六十一輪（完成）：isLoginToServer/isBigChat 組 → `PcLoginChatState`。
  L1PcInstance 6,915 → 6,915 行（累計自 7,671 起 -756，邊界隔離輪）。
  PcLoginChatStateTest 11 邊界值 PASS（本批五十二～六十一輪 6,913→6,915，+2，邊界隔離為主，Pc 零件 51→61 個，新增邊界測試 120 檢查全進 CI Build）。Commit `d5ebde0`，
  Build 50489009911（JDK 17/21，含新測試）／
  Smoke 50489013365 雙模式流程全串 success。tag `0.b.r`。
- 第六十二輪（完成）：_dmgbl → `PcDmgblState`。
  L1PcInstance 6,915 → 6,917 行（累計自 7,671 起 -754，邊界隔離輪）。
  PcDmgblStateTest 6 邊界值 PASS。Commit `25fbfeb`，
  Build 50489905978（JDK 17/21，含新測試）／
  Smoke 50489910156 雙模式流程全串 success。tag `0.b.s`。
- 第六十三輪（完成）：lookPlayerInstance/clanStatData 參照組 → `PcCustomRefState`。
  L1PcInstance 6,917 → 6,918 行（累計自 7,671 起 -753，邊界隔離輪）。
  PcCustomRefStateTest 10 邊界值 PASS。Commit `b323eb1`，
  Build 50490762537（JDK 17/21，含新測試）／
  Smoke 50490770573 雙模式流程全串 success。tag `0.b.t`。
- 第六十四輪（完成）：GM 旗標組 → `PcGmState`。
  L1PcInstance 6,918 → 6,916 行（累計自 7,671 起 -755）。
  PcGmStateTest 16 邊界值 PASS。Commit `5b80ba9`，
  Build 50491381721（JDK 17/21，含新測試）／
  Smoke 50491385897 雙模式流程全串 success。tag `0.b.u`。
- 第六十五輪（完成）：AI 組 → `PcAiState`。
  L1PcInstance 6,916 → 6,914 行（累計自 7,671 起 -757）。
  PcAiStateTest 18 邊界值 PASS。Commit `f6217f6`，
  Build 50491985837（JDK 17/21，含新測試）／
  Smoke 50491989146 雙模式流程全串 success。tag `0.b.v`。
- 第六十六輪（完成）：_currentWeapon/_partyID → `PcWeaponPartyState`。
  L1PcInstance 6,914 → 6,914 行（累計自 7,671 起 -757，邊界隔離輪）。
  PcWeaponPartyStateTest 10 邊界值 PASS。Commit `6d86ad2`，
  Build 50492619557（JDK 17/21，含新測試）／
  Smoke 50492629962 雙模式流程全串 success。tag `0.b.w`。
- 第六十七輪（完成）：_skillList → `PcSkillListState`。
  L1PcInstance 6,914 → 6,911 行（累計自 7,671 起 -760）。
  PcSkillListStateTest 19 邊界值 PASS；首跑 CI 紅（Death 內部類別
  this 解析）以 `22e8e3e` 修復，次跑 Build 因 Maven Central 429 紅、
  空 commit `2cde3b3` 重觸發。Commit `b7d025a`，
  Build 50493701720（JDK 17/21，含新測試）／
  Smoke 50493710362 雙模式流程全串 success。tag `0.b.x`。
- 第六十八輪（完成）：_party/_chatParty 參照組 → `PcPartyRefState`。
  L1PcInstance 6,911 → 6,912 行（累計自 7,671 起 -759，邊界隔離輪）。
  PcPartyRefStateTest 10 邊界值 PASS；首跑 Build 因 Maven Central
  429 紅、空 commit `0712596` 重觸發。Commit `9b4c805`，
  Build 50494563415（JDK 17/21，含新測試）／
  Smoke 50494572936 雙模式流程全串 success。tag `0.b.y`。
- 第六十九輪（完成）：元件參照組 → `PcComponentRefState`。
  L1PcInstance 6,912 → 6,910 行（累計自 7,671 起 -761）。
  PcComponentRefStateTest 14 邊界值 PASS。Commit `c544c8a`，
  Build 50495091041（JDK 17/21，含新測試）／
  Smoke 50495094023 雙模式流程全串 success。tag `0.b.z`。
- 第七十輪（完成）：_target/_tomb 參照組 → `PcTargetRefState`。
  L1PcInstance 6,910 → 6,911 行（累計自 7,671 起 -760，邊界隔離輪）。
  PcTargetRefStateTest 10 邊界值 PASS。Commit `0744306`，
  Build 50495759077（JDK 17/21，含新測試）／
  Smoke 50495765885 雙模式流程全串 success。tag `0.c.a`。
- 第七十一輪（完成）：_karma/_excludingList 組 → `PcKarmaExcludingState`。
  L1PcInstance 6,911 → 6,909 行（累計自 7,671 起 -762；本批
  六十二～七十一輪 6,915→6,909，-6，Pc 零件 61→71 個，新增
  邊界測試 128 檢查全進 CI Build）。
  PcKarmaExcludingStateTest 15 邊界值 PASS。Commit `3d3fe3c`，
  Build 50496282660（JDK 17/21，含新測試）／
  Smoke 50496287643 雙模式流程全串 success。tag `0.c.b`。
- 第七十二輪（完成）：轉其他大類別，L1Character 元素抗性組
  → `CharacterElementalResistState`。邊界掃描：L1Character 多組
  私有真值/顯示值成對欄位僅 accessor 存取；C_NPCAction 4,290 行
  無狀態欄位（封包分派）跳過；L1SkillUse 小旗標組、L1NpcInstance
  AI/速度組、L1ItemInstance 魔法修正組、World 旗標組排入本批。
  L1Character 2,580 → 2,544 行（-36）。
  CharacterElementalResistStateTest 22 邊界值 PASS。Commit `5e57e9c`，
  Build 50503180647（JDK 17/21，含新測試）／
  Smoke 50503184032 雙模式流程全串 success。tag `0.c.c`。
- 第七十三輪（完成）：L1Character regist 抗性組
  → `CharacterRegistState`（六組成對夾 -128..127）。
  L1Character 2,544 → 2,493 行（-51）。
  CharacterRegistStateTest 17 邊界值 PASS。Commit `00a1674`，
  Build 50503806633（JDK 17/21，含新測試）／
  Smoke 50503810560 雙模式流程全串 success。tag `0.c.d`。
- 第七十四輪（完成）：L1Character 戰鬥修正組
  → `CharacterCombatModifierState`。
  L1Character 2,493 → 2,446 行（-47）。
  CharacterCombatModifierStateTest 26 邊界值 PASS。Commit `6befa50`，
  Build 50504396362（JDK 17/21，含新測試）／
  Smoke 50504400438 雙模式流程全串 success。tag `0.c.e`。
- 第七十五輪（完成）：L1Character 基礎能力組
  → `CharacterBaseStatState`。L1Character 2,446 → 2,417 行
  （-29；本批累計 2,580 → 2,417，-163）。
  CharacterBaseStatStateTest 28 邊界值 PASS。Commit `408b2de`，
  Build 50505065409（JDK 17/21，含新測試）／
  Smoke 50505068734 雙模式流程全串 success。tag `0.c.f`。
- 第七十六輪（完成）：L1ItemInstance 魔法修正組
  → `ItemMagicModifierState`。L1ItemInstance 1,958 → 1,957 行
  （邊界隔離輪）。ItemMagicModifierStateTest 10 邊界值 PASS；
  首跑 Build 因 Maven Central 429 紅、空 commit `f4b726e`
  重觸發。Commit `97e1a5a`，Build 50505924058（JDK 17/21，
  含新測試）／Smoke 50505927185 雙模式流程全串 success。tag `0.c.g`。
- 第七十七輪（完成）：L1ItemInstance 保護組
  → `ItemProtectState`。L1ItemInstance 1,957 → 1,955 行。
  ItemProtectStateTest 12 邊界值 PASS。Commit `f580773`，
  Build 50506517880（JDK 17/21，含新測試）／
  Smoke 50506521579 雙模式流程全串 success。tag `0.c.h`。
- 第七十八輪（完成）：L1NpcInstance AI 旗標組
  → `NpcAiState`。L1NpcInstance 2,779 → 2,776 行。
  NpcAiStateTest 13 邊界值 PASS。Commit `32a4231`，
  Build 50507127273（JDK 17/21，含新測試）／
  Smoke 50507130712 雙模式流程全串 success。tag `0.c.i`。
- 第七十九輪（完成）：L1NpcInstance 速度組
  → `NpcSpeedState`。L1NpcInstance 2,776 → 2,774 行。
  NpcSpeedStateTest 10 邊界值 PASS。Commit `43f8b78`，
  Build 50507831115（JDK 17/21，含新測試）／
  Smoke 50507833918 雙模式流程全串 success。tag `0.c.j`。
- 第八十輪（完成）：World 旗標組 → `WorldFlagState`。
  World 1,102 → 1,101 行。WorldFlagStateTest 8 邊界值 PASS。
  Commit `5eca4ed`，Build 50508423142（JDK 17/21，含新測試）／
  Smoke 50508429928 雙模式流程全串 success。tag `0.c.k`。
- 第八十一輪（完成）：L1SkillUse 旗標組
  → `SkillUseFlagState`。L1SkillUse 3,126 → 3,122 行。
  SkillUseFlagStateTest 13 邊界值 PASS。Commit `eb2af53`，
  Build 50509099781（JDK 17/21，含新測試）／
  Smoke 50509103031 雙模式流程全串 success。tag `0.c.l`。
  本批七十二～八十一輪（轉其他大類別）：L1Character
  2,580 → 2,417（-163，4 零件）、L1ItemInstance 1,958 →
  1,955（2 零件）、L1NpcInstance 2,779 → 2,774（2 零件）、
  World 1,102 → 1,101、L1SkillUse 3,126 → 3,122，新增
  邊界測試 159 檢查全進 CI Build。
- 第八十二輪（完成）：L1Character lawful/heading 組
  → `CharacterLawfulHeadingState`。L1Character 2,417 → 2,411 行。
  CharacterLawfulHeadingStateTest 13 邊界值 PASS。Commit `03d9eb0`，
  Build 50512363981（JDK 17/21，含新測試）／
  Smoke 50512374329 雙模式流程全串 success。tag `0.c.m`。
- 第八十三輪（完成）：L1Character 速度/外型/亮度組
  → `CharacterSpeedGfxState`。L1Character 2,411 → 2,407 行。
  CharacterSpeedGfxStateTest 16 邊界值 PASS。Commit `cd83f1c`，
  Build 50512948418（JDK 17/21，含新測試）／
  Smoke 50512951781 雙模式流程全串 success。tag `0.c.n`。
- 第八十四輪（完成）：L1Character 清單組
  → `CharacterListState`。L1Character 2,407 → 2,404 行。
  CharacterListStateTest 17 邊界值 PASS；首跑 Build 因
  Maven Central 429 紅、空 commit `8aa4bda` 重觸發。
  Commit `9a02c95`，Build 50513776037（JDK 17/21，含新測試）／
  Smoke 50513780116 雙模式流程全串 success。tag `0.c.o`。
- 第八十五輪（完成）：L1NpcInstance spawn 組
  → `NpcSpawnState`。L1NpcInstance 2,774 → 2,770 行。
  NpcSpawnStateTest 16 邊界值 PASS。Commit `d3a9f0d`，
  Build 50514439173（JDK 17/21，含新測試）／
  Smoke 50514443598 雙模式流程全串 success。tag `0.c.p`。
- 第八十六輪（完成）：L1ItemInstance enchant 組
  → `ItemEnchantState`。L1ItemInstance 1,955 → 1,953 行。
  ItemEnchantStateTest 14 邊界值 PASS。Commit `d8f7ce3`，
  Build 50515052771（JDK 17/21，含新測試）／
  Smoke 50515055781 雙模式流程全串 success。tag `0.c.q`。
- 第八十七輪（完成）：L1SkillUse consume 組
  → `SkillUseConsumeState`。L1SkillUse 3,122 → 3,122 行
  （邊界隔離輪）。SkillUseConsumeStateTest 14 邊界值 PASS。
  Commit `13502d8`，Build 50515709486（JDK 17/21，含新測試）／
  Smoke 50515714304 雙模式流程全串 success。tag `0.c.r`。
- 第八十八輪（完成）：L1SkillUse duration 組
  → `SkillUseDurationState`。L1SkillUse 3,122 → 3,120 行。
  SkillUseDurationStateTest 12 邊界值 PASS（鎖 _shockStunDuration
  恆 0 怪癖）。Commit `77583d9`，Build 50516344777
  （JDK 17/21，含新測試）／Smoke 50516349604 雙模式
  流程全串 success。tag `0.c.s`。
- 第八十九輪（完成）：L1ItemInstance attach/gem/ability 組
  → `ItemAttachState`。L1ItemInstance 1,953 → 1,948 行。
  ItemAttachStateTest 21 邊界值 PASS。Commit `4f15912`，
  Build 50516900588（JDK 17/21，含新測試）／
  Smoke 50516904515 雙模式流程全串 success。tag `0.c.t`。
- 第九十輪（完成）：L1AttackPc 掃描＋自有狀態組
  → `AttackPcState`（掃描：自有私有欄位僅 3 個，其餘為
  L1AttackMode protected 狀態跳過＋計算行為；三欄位
  恆值怪癖保留）。L1AttackPc 2,037 → 2,031 行。
  AttackPcStateTest 14 邊界值 PASS。Commit `6870e5f`，
  Build 50517467197（JDK 17/21，含新測試）／
  Smoke 50517470940 雙模式流程全串 success。tag `0.c.u`。
- 第九十一輪（完成，評估文件輪）：C_NPCAction 行為拆分
  評估 → `docs/C_NPCAction_Decomposition_Assessment.md`
  （無狀態欄位、巨型建構子分派、共享區域變數與無特徵
  測試為主要風險；定 context 化先行的拆分順序，估
  8–15 輪）。本批八十二～九十一輪：L1Character
  2,417 → 2,404（3 零件）、L1NpcInstance 2,774 → 2,770、
  L1ItemInstance 1,955 → 1,948（2 零件）、L1SkillUse
  3,122 → 3,120（2 零件）、L1AttackPc 2,037 → 2,031，
  新增邊界測試 137 檢查全進 CI Build。tag `0.c.v`。
- 第九十二輪（完成）：L1Character knownObjects/knownPlayer 組
  → `CharacterKnownState`。L1Character 2,404 → 2,395 行。
  CharacterKnownStateTest 21 邊界值 PASS；首跑 Build 因
  Maven Central 429 紅、空 commit `64d1dd3` 重觸發。
  Commit `401db86`，Build 50520986550（JDK 17/21，含新測試）／
  Smoke 50520989370 雙模式流程全串 success。tag `0.c.w`。
- 第九十三輪（完成）：L1Character currentHp/Mp 組
  → `CharacterCurrentHpMpState`。L1Character 2,395 → 2,388 行。
  CharacterCurrentHpMpStateTest 18 邊界值 PASS。Commit `5570dd7`，
  Build 50521632848（JDK 17/21，含新測試）／
  Smoke 50521636489 雙模式流程全串 success。tag `0.c.x`。
- 第九十四輪（完成）：L1NpcInstance randomMove 組
  → `NpcRandomMoveState`。L1NpcInstance 2,770 → 2,768 行。
  NpcRandomMoveStateTest 13 邊界值 PASS。Commit `b398b8d`，
  Build 50522285377（JDK 17/21，含新測試）／
  Smoke 50522290240 雙模式流程全串 success。tag `0.c.y`。
- 第九十五輪（完成）：L1ItemInstance durability/charge 組
  → `ItemDurabilityChargeState`。L1ItemInstance 1,948 → 1,939 行。
  ItemDurabilityChargeStateTest 13 邊界值 PASS。Commit `e5fb60e`，
  Build 50523036052（JDK 17/21，含新測試）／
  Smoke 50523039509 雙模式流程全串 success。tag `0.c.z`。
  （更正第九十四輪 L1NpcInstance 2,770 → 2,767。）
- 第九十六輪（完成）：L1SkillUse 目標座標組
  → `SkillUseTargetCoordState`（參照組約 247 處存取留後續）。
  L1SkillUse 3,120 → 3,119 行。SkillUseTargetCoordStateTest
  11 邊界值 PASS。Commit `7660e24`，Build 50523679751
  （JDK 17/21，含新測試）／Smoke 50523683043 雙模式流程
  全串 success。tag `0.d.a`。
- 第九十七輪（完成）：L1SkillUse 施放類型組
  → `SkillUseTypeState`。L1SkillUse 3,119 → 3,117 行。
  SkillUseTypeStateTest 13 邊界值 PASS；首跑正則誤改
  item_type 致 Build/Smoke 紅，修正 `2f92043` 後
  Build 50526748207（JDK 17/21，含新測試）／
  Smoke 50526752210 雙模式流程全串 success。tag `0.d.b`。
- 第九十八輪（完成）：L1NpcInstance Agro/home 組
  → `NpcAgroHomeState`。L1NpcInstance 2,767 → 2,763 行。
  NpcAgroHomeStateTest 15 邊界值 PASS。Commit `fac00ba`，
  Build 50533166786（JDK 17/21，含新測試）／
  Smoke 50533170324 雙模式流程全串 success。tag `0.d.c`。
- 第九十九輪（完成）：World 集合邊界
  → `WorldRegistryState`。World 1,101 → 1,081 行。
  WorldRegistryStateTest 17 邊界值 PASS。Commit `2d75854`，
  Build 50534322335（JDK 17/21，含新測試）／
  Smoke 50534326257 雙模式流程全串 success。tag `0.d.d`。
- 第一百輪（完成）：L1Character 狀態旗標組
  → `CharacterStatusFlagState`。L1Character 2,388 → 2,384 行。
  CharacterStatusFlagStateTest 14 邊界值 PASS。Commit `6488f21`，
  Build 50534978367（JDK 17/21，含新測試）／
  Smoke 50534982071 雙模式流程全串 success。tag `0.d.e`。
- 第一百零一輪（完成，文件輪）：C_NPCAction 特徵測試作法
  → `docs/C_NPCAction_Characterization_Test_Plan.md`
  （三層定案：純 helper 先行、context 封包紀錄測試縫、
  handler 主題組最小特徵案例；無 code 變更）。本批
  九十二～一百零一輪：L1Character 2,404 → 2,384（3 零件）、
  L1NpcInstance 2,770 → 2,763（2 零件）、L1ItemInstance
  1,948 → 1,939、L1SkillUse 3,120 → 3,117（2 零件）、
  World 1,101 → 1,081，新增邊界測試 135 檢查。tag `0.d.f`。
- 第一百零二輪（完成）：C_NPCAction 純 helper 先行
  → `NpcActionKarmaHtml`。C_NPCAction 4,290 → 4,277 行。
  NpcActionKarmaHtmlTest 11 邊界值 PASS。Commit `5ed57ed`，
  Build 50570092537（JDK 17/21，含新測試）／
  Smoke 50570094877 雙模式流程全串 success。tag `0.d.g`。
- 第一百零三輪（完成）：C_NPCAction 攻城時間格式化
  → `NpcActionWarTime`。C_NPCAction 4,277 → 4,262 行。
  NpcActionWarTimeTest 13 邊界值 PASS。Commit `88b2b71`，
  Build 50570608461（JDK 17/21，含新測試）／
  Smoke 50570611209 雙模式流程全串 success。tag `0.d.h`。
- 第一百零四輪（完成）：L1Character 基本資料組
  → `CharacterProfileState`。L1Character 2,384 → 2,380 行。
  CharacterProfileStateTest 16 邊界值 PASS。Commit `2825b19`，
  Build 50571202916（JDK 17/21，含新測試）／
  Smoke 50571205756 雙模式流程全串 success。tag `0.d.i`。
- 第一百零五輪（完成）：L1Character 生命/雜項組
  → `CharacterLifeState`。L1Character 2,380 → 2,360 行。
  CharacterLifeStateTest 26 邊界值 PASS。Commit `5c27db5`，
  Build 50571674441（JDK 17/21，含新測試）／
  Smoke 50571677714 雙模式流程全串 success。tag `0.d.j`。
- 第一百零六輪（完成）：L1NpcInstance 顯示/行動組
  → `NpcDisplayState`。L1NpcInstance 2,763 → 2,760 行。
  NpcDisplayStateTest 13 邊界值 PASS。Commit `6b5e79c`，
  Build 50572146283（JDK 17/21，含新測試）／
  Smoke 50572149916 雙模式流程全串 success。tag `0.d.k`。
- 第一百零七輪（完成）：L1NpcInstance 雜項組
  → `NpcMiscState`。L1NpcInstance 2,760 → 2,738 行。
  NpcMiscStateTest 28 邊界值 PASS；首跑 Build 因 Maven
  Central 429 紅、空 commit `862db7b` 重觸發。Commit `0dba776`，
  Build 50572922978（JDK 17/21，含新測試）／
  Smoke 50572925338 雙模式流程全串 success。tag `0.d.l`。
- 第一百零八輪（完成）：L1SkillUse 傷害值組
  → `SkillUseDamageState`。L1SkillUse 3,117 → 3,118 行。
  SkillUseDamageStateTest 10 邊界值 PASS。Commit `213728d`，
  Build 50573581335（JDK 17/21，含新測試）／
  Smoke 50573584869 雙模式流程全串 success。tag `0.d.m`。
- 第一百零九輪（完成）：L1ItemInstance 核心組
  → `ItemCoreState`。L1ItemInstance 1,939 → 1,933 行。
  ItemCoreStateTest 18 邊界值 PASS。Commit `deb4a91`，
  Build 50574116236（JDK 17/21，含新測試）／
  Smoke 50574119815 雙模式流程全串 success。tag `0.d.n`。
- 第一百一十輪（完成）：C_NPCAction context 化首輪
  → `NpcActionContext`。C_NPCAction 4,262 → 4,256 行。
  NpcActionContextTest 16 邊界值 PASS；反向代換 diff
  逐字等價。Commit `c1fb2f6`，
  Build 50574631116（JDK 17/21，含新測試）／
  Smoke 50574634139 雙模式流程全串 success。tag `0.d.o`。
- 第一百一十一輪（完成，文件輪）：L1PcInstance facade 化
  評估 → `docs/L1PcInstance_Facade_Assessment.md`
  （狀態零件到邊際、參照端小介面逐群切換、先補流程
  測試；無 code 變更）。本批一百零二～一百一十一輪：
  C_NPCAction 4,290 → 4,256、L1Character 2,384 → 2,360、
  L1NpcInstance 2,763 → 2,738、L1SkillUse 3,117 → 3,118、
  L1ItemInstance 1,939 → 1,933，新增邊界測試 151 檢查。
  tag `0.d.p`。
- 第一百一十二輪（完成）：C_NPCAction 前置分派判斷
  → `NpcActionPreDispatch`。C_NPCAction 4,256 → 4,240 行。
  NpcActionPreDispatchTest 44 邊界值 PASS；分派順序、
  guard、條件式 readS 與 fallthrough 不變。
  Commit `8f78253`，
  Build 50575835494（JDK 17/21，含新測試）／
  Smoke 50576601925 雙模式流程全串 success。tag `0.d.q`。
- 第一百一十三輪（完成）：C_NPCAction craft handler
  → `NpcActionCraftHandler`。C_NPCAction 4,240 → 4,163 行。
  NpcActionCraftHandlerTest 12 邊界值 PASS；提前 return
  語意以回傳值保留，分派順序不變。
  Commit `9c0259b`，
  Build 50577134925（JDK 17/21，含新測試）／
  Smoke 50577137333 雙模式流程全串 success。tag `0.d.r`。
- 第一百一十四輪（完成）：C_NPCAction npcId 主題組第一組
  次元之門 → `NpcActionDimensionDoor`。
  C_NPCAction 4,163 → 4,084 行。
  NpcActionDimensionDoorTest 37 邊界值 PASS；
  主鏈優先序不變。Commit `9b11b6b`，
  Build 50577734298（JDK 17/21，含新測試）／
  Smoke 50577737653 雙模式流程全串 success。tag `0.d.s`。
- 第一百一十五輪（完成）：L1SkillUse NPC 參照組
  → `SkillUseNpcRefState`。L1SkillUse 3,118 → 3,116 行。
  SkillUseNpcRefStateTest 11 邊界值 PASS。
  Commit `a924be9`，
  Build 50578306345（JDK 17/21，含新測試）／
  Smoke 50578308982 雙模式流程全串 success。tag `0.d.t`。
- 第一百一十六輪（完成）：L1NpcInstance template 參照組
  → `NpcTemplateRefState`。L1NpcInstance 2,738 → 2,739 行。
  NpcTemplateRefStateTest 7 邊界值 PASS。
  Commit `d722425`，
  Build 50578845914（JDK 17/21，含新測試）／
  Smoke 50578849335 雙模式流程全串 success。tag `0.d.u`。
- 第一百一十七輪（完成）：流程測試擴充 g-chat 一般頻道
  聊天 echo。無 production code 變更，移動/戰鬥未覆蓋。
  Commit `20bc6ab`，
  Build 50579534689（JDK 17/21）／
  Smoke 50579538002 雙模式流程全串 success。tag `0.d.v`。
- 第一百一十八輪（完成，文件輪）：L1PcInstance 參照端
  呼叫分群掃描 → `docs/L1PcInstance_Caller_Scan.md`。
  無 code 變更。Commit `521e524`，
  Build 50580211832（JDK 17/21）／
  Smoke 50580214980 雙模式流程全串 success。tag `0.d.w`。
- 第一百一十九輪（完成）：L1SkillUse 技能模板參照組
  → `SkillUseSkillRefState`。L1SkillUse 3,116 → 3,116 行。
  SkillUseSkillRefStateTest 10 邊界值 PASS。
  Commit `cfce4f4`，
  Build 50580684886（JDK 17/21，含新測試）／
  Smoke 50580687609 雙模式流程全串 success。tag `0.d.x`。
- 第一百二十輪（完成）：L1ItemInstance 旅館資料組
  → `ItemInnState`。L1ItemInstance 1,933 → 1,932 行。
  ItemInnStateTest 13 邊界值 PASS。Commit `1b2feab`，
  Build 50581274838（JDK 17/21，含新測試）／
  Smoke 50581278235 雙模式流程全串 success。tag `0.d.y`。
- 第一百二十一輪（完成）：L1ItemInstance 使用狀態組
  → `ItemUseState`。L1ItemInstance 1,932 → 1,926 行。
  ItemUseStateTest 13 邊界值 PASS。Commit `3e8e493`，
  Build 50581728132（JDK 17/21，含新測試）／
  Smoke 50581730787 雙模式流程全串 success。tag `0.d.z`。
- 本批一百一十二～一百二十一輪總結：C_NPCAction
  4,256 → 4,084、L1SkillUse 3,118 → 3,116、
  L1NpcInstance 2,738 → 2,739、L1ItemInstance
  1,933 → 1,926，新增邊界測試 147 檢查；
  L1PcInstance 6,909 行/71 零件不變（參照端掃描
  文件輪），流程測試新增 g-chat。
- 第一百二十二輪（完成）：C_NPCAction UB/鬼屋主題組
  → `NpcActionUbHandler`。C_NPCAction 4,084 → 4,035 行。
  NpcActionUbHandlerTest 16 邊界值 PASS；入場拒絕判定
  順序鎖定（UB colos2→colos1→colos4、鬼屋 1182→1184），
  主鏈分派優先序不變。首跑 Build 因 Maven Central 429
  紅、空 commit `8edf0fe` 重觸發。Commit `7dfefb3`，
  Build 50614139683（JDK 17/21，含新測試）／
  Smoke 50614143344 雙模式流程全串 success。tag `0.e.a`。
- 第一百二十三輪（完成）：C_NPCAction karma 水晶主題組
  → `NpcActionKarmaCrystal`。C_NPCAction 4,035 → 3,961 行。
  NpcActionKarmaCrystalTest 18 邊界值 PASS；選項參數表
  與未知選項全 0 無事發生鎖定，主鏈優先序不變。首跑
  Build 因 Maven Central 429 紅、空 commit `e578f2d`
  重觸發。Commit `f831649`，Build 50614987860
  （JDK 17/21，含新測試）／Smoke 50614992183 雙模式
  流程全串 success。tag `0.e.b`。
- 第一百二十四輪（完成）：L1SkillUse 施放者參照組
  → `SkillUseUserRefState`。L1SkillUse 3,116 → 3,113 行。
  SkillUseUserRefStateTest 11 邊界值 PASS；user/player
  連動留呼叫端、零件不強制同步。Commit `d744ef6`，
  Build 50615562644（JDK 17/21，含新測試）／
  Smoke 50615566373 雙模式流程全串 success。tag `0.e.c`。
- 第一百二十五輪（完成）：L1SkillUse 目標參照組
  → `SkillUseTargetRefState`。L1SkillUse 3,113 → 3,112 行。
  SkillUseTargetRefStateTest 13 邊界值 PASS；targetList
  注入時機與清單本體回傳保留。Commit `cc0b1ed`，
  Build 50616060398（JDK 17/21，含新測試）／
  Smoke 50616063183 雙模式流程全串 success。tag `0.e.d`。
- 第一百二十六輪（完成）：L1ItemInstance timer/attach
  參照組 → `ItemTimerRefState`。L1ItemInstance
  1,926 → 1,923 行。ItemTimerRefStateTest 15 邊界值
  PASS；首跑測試建構子參數錯誤致 Build 紅，修正
  `fc45100` 後綠。Commit `879e8a2`，Build 50616845878
  （JDK 17/21，含新測試）／Smoke 50616850149 雙模式
  流程全串 success。tag `0.e.e`。
- 第一百二十七輪（完成）：流程測試擴充 h-move 移動階。
  無 production code 變更；desync 錯誤回覆
  S_OwnCharPack 為座標 oracle（名字欄位辨識自身 pack，
  移動廣播不回送本人）。Commit `3bfa484`＋修正三筆，
  Build 50618473956（JDK 17/21）／Smoke 50618477997
  雙模式流程全串 success。tag `0.e.f`。
- 第一百二十八輪（完成）：Pc 封包出口小介面
  → `PcPacketOutlet`（只定義、L1PcInstance 實作，
  不改呼叫點）。L1PcInstance 6,909 → 6,910 行。
  PcPacketOutletTest 11 邊界值 PASS。Commit `ac6b2e0`，
  Build 50619042167（JDK 17/21，含新測試）／
  Smoke 50619045643 雙模式流程全串 success。tag `0.e.g`。
- 第一百二十九輪（完成）：C_NPCAction 變身主題組
  → `NpcActionPolyHandler`。C_NPCAction 3,961 → 3,940 行。
  NpcActionPolyHandlerTest 13 邊界值 PASS；參數表與
  morphType 差異鎖定。Commit `25039c5`，
  Build 50619610679（JDK 17/21，含新測試）／
  Smoke 50619614540 雙模式流程全串 success。tag `0.e.h`。
- 第一百三十輪（完成）：C_NPCAction 房屋主題組
  → `NpcActionHouseHandler`。C_NPCAction 3,940 → 3,887 行。
  NpcActionHouseHandlerTest 20 邊界值 PASS；賣屋判定
  順序與稅字串格式鎖定。Commit `5fef83f`，
  Build 50620108293（JDK 17/21，含新測試）／
  Smoke 50620112414 雙模式流程全串 success。tag `0.e.i`。
- 第一百三十一輪（完成）：C_NPCAction karma 飾品主題組
  → `NpcActionKarmaAccessory`。C_NPCAction 3,887 → 3,805 行。
  NpcActionKarmaAccessoryTest 24 邊界值 PASS；選項 id 表
  與低階回收怪癖鎖定。Commit `3454454`，
  Build 50620608172（JDK 17/21，含新測試）／
  Smoke 50620611711 雙模式流程全串 success。tag `0.e.j`。
- 本批一百二十二～一百三十一輪總結：C_NPCAction
  4,084 → 3,805（五主題組）、L1SkillUse 3,116 → 3,112
  （參照兩零件）、L1ItemInstance 1,926 → 1,923、
  流程 h-move 新增、PcPacketOutlet 介面定義
  （L1PcInstance 6,909 → 6,910、71 零件不變），
  新增邊界測試 141 檢查；兩次 Maven Central 429、
  一次測試參數錯誤、h-move oracle 三次修正。
- 第一百三十二輪（完成）：C_NPCAction 城堡門主題組
  → `NpcActionCastleDoor`。C_NPCAction 3,805 → 3,737 行。
  NpcActionCastleDoorTest 11 邊界值 PASS；doorAction
  判定與四門上限怪癖鎖定。Commit `05b9e33`，Build
  50623750206（JDK 17/21，含新測試）／Smoke
  50623753775 雙模式流程全串 success。tag `0.e.k`。
- 第一百三十三輪（完成）：C_NPCAction 城門柵欄主題組
  → `NpcActionCastleGate`。C_NPCAction 3,737 → 3,637 行。
  NpcActionCastleGateTest 20 邊界值 PASS；keeper 對照表
  與未知 keeper 行為鎖定。Commit `a61cbf8`，Build
  50624079424（JDK 17/21，含新測試）／Smoke
  50624083197 雙模式流程全串 success。tag `0.e.l`。
- 第一百三十四輪（完成）：C_NPCAction 血盟驅逐/修理組
  → `NpcActionClanGate`。C_NPCAction 3,637 → 3,589 行。
  NpcActionClanGateTest 10 邊界值 PASS；驅逐與修理
  訊息判定鎖定。Commit `059ab54`，Build
  50624450405（JDK 17/21，含新測試）／Smoke
  50624453760 雙模式流程全串 success。tag `0.e.m`。
- 第一百三十五輪（完成）：C_NPCAction 血盟小屋稅金組
  → `NpcActionHouseTax`。C_NPCAction 3,589 → 3,555 行。
  NpcActionHouseTaxTest 12 邊界值 PASS；稅期計算
  怪癖鎖定。Commit `3862303`，Build
  50624986310（JDK 17/21，含新測試）／Smoke
  50624990067 雙模式流程全串 success。tag `0.e.n`。
- 第一百三十六輪（完成）：C_NPCAction 製作清單組
  → `NpcActionCraftList`。C_NPCAction 3,555 → 3,443 行。
  NpcActionCraftListTest 18 邊界值 PASS；空清單與
  缺鍵 null 怪癖鎖定。Commit `c526d1b`，Build
  50625285350（JDK 17/21，含新測試）／Smoke
  50625288972 雙模式流程全串 success。tag `0.e.o`。
- 第一百三十七輪（完成）：L1ItemInstance 模板參照組
  → `ItemTemplateRefState`。L1ItemInstance 1,923 → 1,924 行。
  ItemTemplateRefStateTest 7 邊界值 PASS。Commit
  `eb7810e`，Build 50625767159（JDK 17/21，含新測試）／
  Smoke 50625771473 雙模式流程全串 success。tag `0.e.p`。
- 第一百三十八輪（完成）：L1ItemInstance 裝備計時組
  → `ItemEquipmentTimerRefState`。L1ItemInstance
  1,924 → 1,927 行。ItemEquipmentTimerRefStateTest 6
  邊界值 PASS。Commit `b3769c7`，Build 50626149002
  （JDK 17/21，含新測試）／Smoke 50626153320 雙模式
  流程全串 success。tag `0.e.q`。
- 第一百三十九輪（完成）：L1ItemInstance 凹槽/寶石組
  → `ItemNameRefState`。L1ItemInstance 1,927 → 1,928 行。
  ItemNameRefStateTest 9 邊界值 PASS。Commit
  `152d739`，Build 50626547871（JDK 17/21，含新測試）／
  Smoke 50626550694 雙模式流程全串 success。tag `0.e.r`。
- 第一百四十輪（完成）：PcPacketOutlet 參照端小群
  切換（信件三類 sendLetter）。PcPacketOutletLetterSwitchTest
  6 邊界值 PASS；呼叫點不變、行為等價。Commit
  `12e7fe9`，Build 50626947326（JDK 17/21，含新測試）／
  Smoke 50626954219 雙模式流程全串 success。tag `0.e.s`。
- 第一百四十一輪（完成）：C_NPCAction 攻城時間查找組
  → `NpcActionWarTime.makeWarTimeStrings`。C_NPCAction
  3,443 → 3,423 行，尾段 private helper 清空。
  NpcActionWarTimeLookupTest 9 邊界值 PASS。Commit
  `b308797`，Build 50627450287（JDK 17/21，含新測試）／
  Smoke 50627457193 雙模式流程全串 success。tag `0.e.t`。
- 本批一百三十二～一百四十一輪總結：C_NPCAction
  3,805 → 3,423（六主題組）、L1ItemInstance
  1,923 → 1,928（三參照零件，私有參照全抽完）、
  PcPacketOutlet 參照端首群切換（信件三類），
  新增邊界測試 108 檢查；流程戰鬥階未排入本批。
- 第一百四十二輪（完成）：C_NPCAction 商店 buy/sell 組
  → `NpcActionShop`。C_NPCAction 3,423 → 3,363 行。
  NpcActionShopTest 12 邊界值 PASS；sell 分流與房屋
  NPC 清單鎖定。Commit `6837989`，Build
  50627965667（JDK 17/21，含新測試）／Smoke
  50627973076 雙模式流程全串 success。tag `0.e.u`。
- 第一百四十三輪（完成）：C_NPCAction 倉庫 retrieve 組
  → `NpcActionWarehouse`。C_NPCAction 3,363 → 3,287 行。
  NpcActionWarehouseTest 12 邊界值 PASS；密碼與
  rank/稱謂判定鎖定。Commit `c748dfb`，Build
  50630188667（JDK 17/21，含新測試）／Smoke
  50630192832 雙模式流程全串 success。tag `0.e.v`。
- 第一百四十四輪（完成）：C_NPCAction 旅館 room/hall 組
  → `NpcActionInnRent`。C_NPCAction 3,287 → 3,190 行。
  NpcActionInnRentTest 12 邊界值 PASS；已租/滿房
  判定鎖定。Commit `a449f12`，Build
  50630565949（JDK 17/21，含新測試）／Smoke
  50630570769 雙模式流程全串 success。tag `0.e.w`。
- 第一百四十五輪（完成）：C_NPCAction 旅館 return/enter 組
  → `NpcActionInnReturn`。C_NPCAction 3,190 → 3,093 行。
  NpcActionInnReturnTest 12 邊界值 PASS；座標表鎖定。
  Commit `0cdb3f7`，Build 50630921132（JDK 17/21，
  含新測試）／Smoke 50630925114 雙模式流程全串
  success。tag `0.e.x`。
- 第一百四十六輪（完成）：C_NPCAction askwartime 組
  → `NpcActionWarTime` 對照表。C_NPCAction
  3,093 → 3,054 行。NpcActionWarTimeGuardTest 13
  邊界值 PASS。Commit `903b738`，Build
  50631237129（JDK 17/21，含新測試）／Smoke
  50631245385 雙模式流程全串 success。tag `0.e.y`。
- 第一百四十七輪（完成）：C_NPCAction 城堡財務組
  → `NpcActionCastleFinance`。C_NPCAction
  3,054 → 3,030 行。NpcActionCastleFinanceTest 12
  邊界值 PASS。Commit `b0a6e9c`＋`a29c32d`，Build
  50631970433（JDK 17/21，含新測試）／Smoke
  50631974313 雙模式流程全串 success。tag `0.e.z`。
- 第一百四十八輪（完成）：C_NPCAction 強化/寵物組
  → `NpcActionEnchantPet`。C_NPCAction
  3,030 → 2,995 行。NpcActionEnchantPetTest 10
  邊界值 PASS；首跑 Build 真紅（測試型別）修正後
  雙綠。Commit `f65a72e`＋`2500af1`，Build
  50632688858（JDK 17/21，含新測試）／Smoke
  50632695265 雙模式流程全串 success。tag `0.f.a`。
- 第一百四十九輪（完成）：C_NPCAction 小屋 keeper 組
  → `NpcActionHouseKeeper`。C_NPCAction
  2,995 → 2,900 行。NpcActionHouseKeeperTest 10
  邊界值 PASS。Commit `36424dd`，Build
  50632983088（JDK 17/21，含新測試）／Smoke
  50632986582 雙模式流程全串 success。tag `0.f.b`。
- 第一百五十輪（完成）：PcPacketOutlet 小群切換
  （技能訊息兩方法）。PcPacketOutletSkillSwitchTest
  5 邊界值 PASS；呼叫點不變、行為等價。Commit
  `265eb82`，Build 50633334733（JDK 17/21，含新
  測試）／Smoke 50633341390 雙模式流程全串
  success。tag `0.f.c`。
- 第一百五十一輪（完成）：流程戰鬥 oracle 評估＋
  i-attack 空擊階（真打怪命中/傷害未覆蓋，理由與
  前置見 Game_Flow_Test_Plan）。Commit `d0d475e`＋
  `1a9c9aa`，Build 50634016708（JDK 17/21）／Smoke
  50634024361 雙模式流程全串 success。tag `0.f.d`。
- 本批一百四十二～一百五十一輪總結：C_NPCAction
  3,423 → 2,900（八主題組）、PcPacketOutlet 技能
  訊息小群切換、流程 i-attack 空擊階，新增邊界
  測試 98 檢查；真打怪命中/傷害、NPC 對話副作用
  仍未覆蓋。
- 第一百五十二輪（完成）：C_NPCAction 精靈屬性組
  → `NpcActionElfAttr`。C_NPCAction 2,900 → 2,845 行。
  NpcActionElfAttrTest 12 邊界值 PASS；首跑真紅
  （pc.save throws）修正後雙綠。Commit `0752682`＋
  `18c4767`，Build 50635740149（JDK 17/21，含新
  測試）／Smoke 50635744011 雙模式流程全串 success。
  tag `0.f.e`。
- 第一百五十三輪（完成）：C_NPCAction exp 恢復組
  → `NpcActionExpRestore`。C_NPCAction 2,845 → 2,828 行。
  NpcActionExpRestoreTest 10 邊界值 PASS。Commit
  `8c6be6a`，Build 50636166880（JDK 17/21，含新
  測試）／Smoke 50636170570 雙模式流程全串 success。
  tag `0.f.f`。
- 第一百五十四輪（完成）：C_NPCAction get 油布斗篷組
  → `NpcActionGetReward`。C_NPCAction 2,828 → 2,802 行。
  NpcActionGetRewardTest 10 邊界值 PASS。Commit
  `8df6127`，Build 50636521724（JDK 17/21，含新
  測試）／Smoke 50636526774 雙模式流程全串 success。
  tag `0.f.g`。
- 第一百五十五輪（完成）：C_NPCAction UB ent/par/info/sco
  組 → `NpcActionUbHandler` 分派殼。C_NPCAction
  2,802 → 2,780 行。NpcActionUbEntRouteTest 12 邊界值
  PASS。Commit `31fae71`，Build 50636913301
  （JDK 17/21，含新測試）／Smoke 50636917458 雙模式
  流程全串 success。tag `0.f.h`。
- 第一百五十六輪（完成）：C_NPCAction haste/nbmorph 組
  → `NpcActionHasteMorph`。C_NPCAction 2,780 → 2,747 行。
  NpcActionHasteMorphTest 12 邊界值 PASS；Smoke 首跑
  Maven 429 重觸發後雙綠。Commit `c536e05`＋`047040f`，
  Build 50637771390（JDK 17/21，含新測試）／Smoke
  50637775441 雙模式流程全串 success。tag `0.f.i`。
- 第一百五十七輪（完成）：C_NPCAction 調查團 npcId 群
  → `NpcActionOrcInvestigation`。C_NPCAction
  2,747 → 2,631 行。NpcActionOrcInvestigationTest 14
  邊界值 PASS。Commit `693b1c3`，Build 50638097395
  （JDK 17/21，含新測試）／Smoke 50638101085 雙模式
  流程全串 success。tag `0.f.j`。
- 第一百五十八輪（完成）：PcPacketOutlet 小群切換
  （crown＋兩 sendErrorMessage）。PcPacketOutletHelperSwitchTest
  5 邊界值 PASS；呼叫點不變、行為等價。Commit
  `670708c`，Build 50638584600（JDK 17/21，含新
  測試）／Smoke 50638588159 雙模式流程全串 success。
  tag `0.f.k`。
- 第一百五十九輪（完成）：C_NPCAction karma 會面 npcId 群
  → `NpcActionKarmaMeet`。C_NPCAction 2,631 → 2,544 行。
  NpcActionKarmaMeetTest 13 邊界值 PASS。Commit
  `15bed81`，Build 50638946215（JDK 17/21，含新
  測試）／Smoke 50638950311 雙模式流程全串 success。
  tag `0.f.l`。
- 第一百六十輪（完成）：C_NPCAction 軍師/鍛冶屋 npcId 群
  → `NpcActionAliceSmith`。C_NPCAction 2,544 → 2,415 行。
  NpcActionAliceSmithTest 14 邊界值 PASS。Commit
  `4b112be`，Build 50639293428（JDK 17/21，含新
  測試）／Smoke 50639297710 雙模式流程全串 success。
  tag `0.f.m`。
- 第一百六十一輪（完成）：C_NPCAction 巴洛古會面 npcId 群
  → `NpcActionBarlogMeet`。C_NPCAction 2,415 → 2,325 行。
  NpcActionBarlogMeetTest 10 邊界值 PASS。Commit
  `b10d014`，Build 50639641013（JDK 17/21，含新
  測試）／Smoke 50639644267 雙模式流程全串 success。
  tag `0.f.n`。
- 本批一百五十二～一百六十一輪總結：C_NPCAction
  2,900 → 2,325（九主題組）、PcPacketOutlet helper
  小群切換，新增邊界測試 112 檢查；NPC 對話副作用
  仍未覆蓋（Smoke 不觸發），真打怪命中/傷害未覆蓋。
- 第一百六十二輪（完成）：C_NPCAction 雅希尾群 npcId 群
  → `NpcActionYaheeTail`。C_NPCAction 2,325 → 2,289 行。
  NpcActionYaheeTailTest 10 邊界值 PASS。Commit
  `0862124`，Build 50643843435（JDK 17/21，含新
  測試）／Smoke 50643847155 雙模式流程全串 success。
  tag `0.f.o`。
- 第一百六十三輪（完成）：C_NPCAction 巴洛古鍛冶屋 npcId 群
  → `NpcActionBarlogSmith`。C_NPCAction 2,289 → 2,198 行。
  NpcActionBarlogSmithTest 14 邊界值 PASS。Commit
  `7c1148e`，Build 50644267101（JDK 17/21，含新
  測試）／Smoke 50644271612 雙模式流程全串 success。
  tag `0.f.p`。
- 第一百六十四輪（完成）：C_NPCAction 業管理者/次元扉/物價稅率組
  → `NpcActionKarmaDoorTax`。C_NPCAction 2,198 → 2,168 行。
  NpcActionKarmaDoorTaxTest 13 邊界值 PASS。Commit
  `a12c731`，Build 50644665203（JDK 17/21，含新
  測試）／Smoke 50644669254 雙模式流程全串 success。
  tag `0.f.q`。
- 第一百六十五輪（完成）：C_NPCAction 村莊管理人 set/clear/ask 組
  → `NpcActionTownMaster`。C_NPCAction 2,168 → 2,078 行。
  NpcActionTownMasterTest 12 邊界值 PASS。Commit
  `b09d21f`，Build 50645046194（JDK 17/21，含新
  測試）／Smoke 50645049646 雙模式流程全串 success。
  tag `0.f.r`。
- 第一百六十六輪（完成）：C_NPCAction 村莊顧問/治療師 npcId 群
  → `NpcActionAdvisorHealer`。C_NPCAction 2,078 → 2,000 行。
  NpcActionAdvisorHealerTest 14 邊界值 PASS。Commit
  `03cad4f`，首跑 Build 50645331150 JDK17 紅（JDK21 綠）、
  空 commit `4d5cae0` 重觸發後 Build 50645684908
  （JDK 17/21，含新測試）／Smoke 50645687770 雙模式
  流程全串 success。tag `0.f.s`。
- 第一百六十七輪（完成）：C_NPCAction 取消師/任務起點 npcId 群
  → `NpcActionCancelQuestStart`。C_NPCAction 2,000 → 1,956 行。
  NpcActionCancelQuestStartTest 11 邊界值 PASS。Commit
  `6b4c8d7`，Build 50646108669（JDK 17/21，含新
  測試）／Smoke 50646112010 雙模式流程全串 success。
  tag `0.f.t`。
- 第一百六十八輪（完成）：C_NPCAction 寶箱/Simizz/Doil npcId 群
  → `NpcActionTreasureSimizz`。C_NPCAction 1,956 → 1,864 行。
  NpcActionTreasureSimizzTest 16 邊界值 PASS。Commit
  `8f1898a`，Build 50646457747（JDK 17/21，含新
  測試）／Smoke 50646461719 雙模式流程全串 success。
  tag `0.f.u`。
- 第一百六十九輪（完成）：C_NPCAction 海賊島任務 npcId 群
  → `NpcActionPirateQuest`。C_NPCAction 1,864 → 1,762 行。
  NpcActionPirateQuestTest 13 邊界值 PASS。Commit
  `cf7ce68`，Build 50646836567（JDK 17/21，含新
  測試）／Smoke 50646841025 雙模式流程全串 success。
  tag `0.f.v`。
- 第一百七十輪（完成）：C_NPCAction 水晶試練/蜥蜴長老 npcId 群
  → `NpcActionCrystalLizard`。C_NPCAction 1,762 → 1,673 行。
  NpcActionCrystalLizardTest 16 邊界值 PASS。Commit
  `8983107`，Build 50647266624（JDK 17/21，含新
  測試）／Smoke 50647270619 雙模式流程全串 success。
  tag `0.f.w`。
- 第一百七十一輪（完成）：C_NPCAction 占星術師 Keplisha npcId 群
  → `NpcActionKeplisha`。C_NPCAction 1,673 → 1,568 行。
  NpcActionKeplishaTest 14 邊界值 PASS。Commit
  `a1101c4`，Build 50647760546（JDK 17/21，含新
  測試）／Smoke 50647763947 雙模式流程全串 success。
  tag `0.f.x`。
- 本批一百六十二～一百七十一輪總結：C_NPCAction
  2,325 → 1,568（十主題組 handler），新增邊界測試
  133 檢查；166 首跑 JDK17 紅空 commit 重觸發，
  167–171 首跑皆雙綠。NPC 對話副作用仍未覆蓋
  （Smoke 不觸發）。
- 第一百七十二輪（完成）：C_NPCAction Arum/騎馬團頭盔 npcId 群
  → `NpcActionArumHelmet`。C_NPCAction 1,568 → 1,526 行。
  NpcActionArumHelmetTest 8 邊界值 PASS。Commit
  `d44210c`，Build 50656297165（JDK 17/21，含新
  測試）／Smoke 50656308275 雙模式流程全串 success。
  tag `0.f.y`。
- 第一百七十三輪（完成）：C_NPCAction Eris/航海士 npcId 群
  → `NpcActionErisVoyager`。C_NPCAction 1,526 → 1,392 行。
  NpcActionErisVoyagerTest 11 邊界值 PASS。Commit
  `3bcbc37`，Build 50656796027（JDK 17/21，含新
  測試）／Smoke 50656803117 雙模式流程全串 success。
  tag `0.f.z`。
- 第一百七十四輪（完成）：C_NPCAction 煉金術師 Perita npcId 群
  → `NpcActionPerita`。C_NPCAction 1,392 → 1,129 行。
  NpcActionPeritaTest 11 邊界值 PASS。Commit
  `92550f2`，Build 50658105409（JDK 17/21，含新
  測試）／Smoke 50658109437 雙模式流程全串 success。
  tag `0.g.a`。
- 第一百七十五輪（完成）：C_NPCAction 寶石細工師 Rumtis npcId 群
  → `NpcActionRumtis`。C_NPCAction 1,129 → 978 行。
  NpcActionRumtisTest 10 邊界值 PASS。Commit
  `b98b185`，Build 50658857878（JDK 17/21，含新
  測試）／Smoke 50658867269 雙模式流程全串 success。
  tag `0.g.b`。
- 第一百七十六輪（完成）：C_NPCAction 歷史書/真冥王 npcId 群
  → `NpcActionLasHistory`。C_NPCAction 978 → 948 行。
  NpcActionLasHistoryTest 11 邊界值 PASS。Commit
  `4fff86c`，Build 50659562118（JDK 17/21，含新
  測試）／Smoke 50659574113 雙模式流程全串 success。
  tag `0.g.c`。
- 第一百七十七輪（完成）：C_NPCAction 慾望諜報員 npcId 群
  → `NpcActionDesireAgent`。C_NPCAction 948 → 888 行。
  NpcActionDesireAgentTest 8 邊界值 PASS。Commit
  `4f87d77`，Build 50660113785（JDK 17/21，含新
  測試）／Smoke 50660121626 雙模式流程全串 success。
  tag `0.g.d`。
- 第一百七十八輪（完成）：C_NPCAction 影諜報員 npcId 群
  → `NpcActionShadowAgent`。C_NPCAction 888 → 828 行。
  NpcActionShadowAgentTest 8 邊界值 PASS。Commit
  `498e7f3`，Build 50660617106（JDK 17/21，含新
  測試）／Smoke 50660630687 雙模式流程全串 success。
  tag `0.g.e`。
- 第一百七十九輪（完成）：C_NPCAction Joe 石像鬼 npcId 群
  → `NpcActionJoeGolem`。C_NPCAction 828 → 755 行。
  NpcActionJoeGolemTest 12 邊界值 PASS。Commit
  `fc18431`，Build 50661312425（JDK 17/21，含新
  測試）／Smoke 50661321352 雙模式流程全串 success。
  tag `0.g.f`。
- 第一百八十輪（完成）：C_NPCAction Tebe/祭壇守門 npcId 群
  → `NpcActionTebeGate`。C_NPCAction 755 → 719 行。
  NpcActionTebeGateTest 7 邊界值 PASS。Commit
  `a4be00e`，Build 50661715714（JDK 17/21，含新
  測試）／Smoke 50661720478 雙模式流程全串 success。
  tag `0.g.g`。
- 第一百八十一輪（完成）：C_NPCAction Rarson/Kuen npcId 群
  → `NpcActionRarsonKuen`。C_NPCAction 719 → 623 行。
  NpcActionRarsonKuenTest 5 邊界值 PASS。Commit
  `e37811c`，Build 50663073470（JDK 17/21，含新
  測試）／Smoke 50663076684 雙模式流程全串 success。
  tag `0.g.h`。
- 本批一百七十二～一百八十一輪總結：C_NPCAction
  1,568 → 623（十主題組 handler，主鏈 npcId 長尾
  全數抽完），新增邊界測試 92 檢查；十輪首跑
  皆雙綠。NPC 對話副作用仍未覆蓋（Smoke 不觸發）。
  下一步候選：C_NPCAction 主鏈分派殼整理、
  PcPacketOutlet 逐群切換、singleton 介面小步、
  NPC pack 解析評估。
- 第一百八十二輪（完成）：C_NPCAction craft/ACTION
  前置分派去重 → `NpcActionCraftDispatch`（商店/一般
  兩分支逐字相同區塊合一，returnAfterFinalAction
  保留 fallthrough 差異）。C_NPCAction 623 → 540 行。
  NpcActionCraftDispatchTest 9 邊界值 PASS。Commit
  `5c712e9`（暫停前已推送），Build 50668072124
  （JDK 17/21，含新測試）／Smoke 50820474433
  雙模式流程全串 success。tag `0.g.i`。
- 第一百八十三輪（完成）：C_NPCAction action 字串鏈
  基本段 → `NpcActionBasicDispatch`（route 純判斷、
  HANDLED/RETURN 語意保留原 else-if 鏈）。
  C_NPCAction 540 → 520 行。NpcActionBasicDispatchTest
  14 邊界值 PASS。Commit `a70dfb9`，Build 50821053291
  （JDK 17/21，含新測試）／Smoke 50821060052
  雙模式流程全串 success。tag `0.g.j`。
- 第一百八十四輪（完成）：C_NPCAction action 字串鏈
  城堡段 → `NpcActionCastleDispatch`（含註解死碼
  select/map/apply 移除）。C_NPCAction 520 → 469 行。
  NpcActionCastleDispatchTest 17 邊界值 PASS。Commit
  `7fc0134`，Build 50821974844（JDK 17/21，含新
  測試）／Smoke 50821982074 雙模式流程全串 success。
  tag `0.g.k`。
- 第一百八十五輪（完成）：C_NPCAction action 字串鏈
  房屋段 → `NpcActionHouseDispatch`。
  C_NPCAction 469 → 441 行。NpcActionHouseDispatchTest
  15 邊界值 PASS。Commit `7540dac`，Build 50822577580
  （JDK 17/21，含新測試）／Smoke 50822584262
  雙模式流程全串 success。tag `0.g.l`。
- 第一百八十六輪（完成）：C_NPCAction action 字串鏈
  精靈/UB/加速變身段 → `NpcActionElfUbDispatch`；
  分段鏈改循序 NOT_MATCHED 呼叫、段序不變。
  C_NPCAction 441 → 421 行。NpcActionElfUbDispatchTest
  13 邊界值 PASS。Commit `970bf8e`，Build 50823586114
  （JDK 17/21，含新測試）／Smoke 50823592168
  雙模式流程全串 success。tag `0.g.m`。
- 第一百八十七輪（完成）：C_NPCAction npcId 主題組
  分派段（24 組）→ `NpcActionNpcIdDispatch`，順序
  不重排。首跑紅：TownMaster.handle throws Exception
  未宣告，補 throws 修復。C_NPCAction 421 → 325 行。
  NpcActionNpcIdDispatchTest 28 邊界值 PASS。Commit
  `19e1832`＋`b6dbb06`，Build 50824786256
  （JDK 17/21，含新測試）／Smoke 50824796558
  雙模式流程全串 success。tag `0.g.n`。
- 第一百八十八輪（完成）：C_NPCAction 前置 guard
  去重 → `NpcActionPreDispatch.handleGuards`
  （兩分支順序不重排）。C_NPCAction 325 → 303 行。
  NpcActionPreDispatchTest +8 檢查 PASS。Commit
  `c0067aa`，Build 50825706838（JDK 17/21）／
  Smoke 50825716826 雙模式流程全串 success。
  tag `0.g.o`。
- 第一百八十九輪（完成）：C_NPCAction 收尾 html
  出口 → `NpcActionHtmlTail`＋註解死碼/未用 import
  清理。C_NPCAction 303 → 200 行，分派殼整理完成
  （182-189 八輪 623 → 200）。NpcActionHtmlTailTest
  7 邊界值 PASS。Commit `ced7937`，Build 50826318949
  （JDK 17/21，含新測試）／Smoke 50826324877
  雙模式流程全串 success。tag `0.g.p`。
- 第一百九十輪（完成）：PcPacketOutlet 參照端小群
  切換 L1Party/L1ChatParty sendLeftMessage。
  PcPacketOutletPartySwitchTest 4 檢查 PASS。Commit
  `81edf45`，Build 50827032005（JDK 17/21）；首跑
  Smoke mysql 腿 Maven Central 429 紅，空 commit
  `b68087c` 重觸發 Smoke 50827773383 雙模式全串
  success。tag `0.g.q`。
- 第一百九十一輪（完成）：singleton 介面小步
  `BlendTable`（L1BlendTable 實作、getInstance
  入口不變、CraftDispatch 首切）。BlendTableInterfaceTest
  6 檢查 PASS。Commit `a4bf605`，Build 50828367773
  （JDK 17/21，含新測試）／Smoke 50828374223
  雙模式流程全串 success。tag `0.g.r`。
- 本批第十八批一百八十二～一百九十一輪總結：
  C_NPCAction 623 → 200（分派殼整理完成，58 個
  NpcAction* 檔）、PcPacketOutlet 小群、BlendTable
  介面；新增邊界測試 121 檢查。187 throws 紅修復、
  190 Maven 429 重觸發。NPC 對話副作用仍未覆蓋
  （Smoke 不觸發）。下一步候選：PcPacketOutlet
  逐群、singleton 介面逐個、NPC pack 解析評估、
  L1PcInstance facade 小步。
- 第一百九十二輪（完成）：BlendTable 參照端續切
  C_Amount／NpcActionCraftList。BlendTableReferrerSwitchTest
  4 檢查 PASS。Commit `d43ae64`，Build 52319606193
  （JDK 17/21，含新測試）／Smoke 52319614908
  雙模式流程全串 success。tag `0.g.s`。
- 第一百九十三輪（完成）：BlendTable 參照端切換完成
  L1MerchantInstance／GameServer。BlendTableReferrerSwitch2Test
  4 檢查 PASS。Commit `01e9e33`，Build 52320240914
  （JDK 17/21，含新測試）／Smoke 52320247190
  雙模式流程全串 success。tag `0.g.t`。
- 第一百九十四輪（完成）：PcPacketOutlet 小群切換
  C_Mail clientPackB/F/G。PcPacketOutletMailSwitchTest
  5 檢查 PASS。Commit `eb56168`，Build 52320830963
  （JDK 17/21，含新測試）／Smoke 52320838658
  雙模式流程全串 success。tag `0.g.u`。
- 第一百九十五輪（完成）：PcPacketOutlet 小群切換
  L1Search find_object 兩 overload。PcPacketOutletSearchSwitchTest
  4 檢查 PASS。Commit `3b96f5f`，Build 52321463087
  （JDK 17/21，含新測試）／Smoke 52321471935
  雙模式流程全串 success。tag `0.g.v`。
- 第一百九十六輪（完成）：PcPacketOutlet 小群切換
  Npc_Gambling reading／Npc_Dspy spawnAssassin。
  PcPacketOutletNpcSwitchTest 4 檢查 PASS。Commit
  `1fbce50`，Build 52321938464（JDK 17/21，含新
  測試）／Smoke 52321944731 雙模式流程全串
  success。tag `0.g.w`。
- 第一百九十七輪（完成）：singleton 介面小步
  `PetTypeStorage`（PetTypeTable 實作、入口不變、
  C_GiveItem 首切）。PetTypeStorageInterfaceTest 4
  檢查 PASS。Commit `1369c4a`，Build 52322583145
  （JDK 17/21，含新測試）／Smoke 52322589938
  雙模式流程全串 success。tag `0.g.x`。
- 第一百九十八輪（完成）：singleton 介面小步
  `MobSkillStorage`（MobSkillTable 實作、入口不變、
  L1MobSkillUse 切換）。MobSkillStorageInterfaceTest
  4 檢查 PASS。Commit `03ef702`，Build 52323353420
  （JDK 17/21，含新測試）／Smoke 52323360007
  雙模式流程全串 success。tag `0.g.y`。
- 第一百九十九輪（完成）：singleton 介面小步
  `NpcActionStorage`（NpcActionTable 實作、入口
  不變、C_NPCTalk 首切）。NpcActionStorageInterfaceTest
  4 檢查 PASS。Commit `bb39841`，Build 52323989127
  （JDK 17/21，含新測試）／Smoke 52323994195
  雙模式流程全串 success。tag `0.g.z`。
- 第二百輪（完成）：singleton 介面小步
  `UBStorage`（UBTable 實作、入口不變、
  NpcActionUbHandler 首切）。UBStorageInterfaceTest
  7 檢查 PASS。Commit `5787940`，Build 52324596060
  （JDK 17/21，含新測試）／Smoke 52324602882
  雙模式流程全串 success。tag `0.h.a`。
- 第二百零一輪（完成）：singleton 介面小步
  `CardUseStorage`（CardUseTalble 實作、入口不變、
  Appraisal_Reel 首切）。CardUseStorageInterfaceTest
  3 檢查 PASS。Commit `3fa86bd`，Build 52325226655
  （JDK 17/21，含新測試）／Smoke 52325232558
  雙模式流程全串 success。tag `0.h.b`。
- 本批第十九批一百九十二～二百零一輪總結：BlendTable
  參照端全數切換完成、PcPacketOutlet 三小群、singleton
  新介面五個（PetType/MobSkill/NpcAction/UB/CardUse
  Storage）；新增邊界測試 43 檢查；十輪首跑皆雙綠。
  NPC 對話副作用仍未覆蓋（Smoke 不觸發）。下一步
  候選：新介面參照端續切、PcPacketOutlet 逐群、
  singleton 介面逐個、NPC pack 解析評估、L1PcInstance
  facade 小步、npctemp 死變數清理評估。
- 第二百零二輪（完成）：PetTypeStorage 參照端續切
  L1PetInstance 四處。PetTypeReferrerSwitchTest 4
  檢查 PASS。Commit `eda8337`，Build 52325956300
  （JDK 17/21，含新測試）／Smoke 52327532329
  雙模式流程全串 success。tag `0.h.c`。
- 第二百零三輪（完成）：PetTypeStorage 參照端切換完成
  PetTable。PetTypeReferrerSwitch2Test 3 檢查 PASS。
  Commit `e9ab7af`，Build 52329027591（JDK 17/21，含新測試）／
  Smoke 52329036986 雙模式流程全串 success。tag `0.h.d`。
- 第二百零四輪（完成）：NpcActionStorage 參照端切換完成
  C_NPCAction／C_Amount。NpcActionReferrerSwitchTest 3
  檢查 PASS。Commit `2fa4fed`，Build 52329655523（JDK
  17/21，含新測試）／Smoke 52330194302 雙模式流程全串
  success（首跑 Smoke 52329668300 sqlite 腿 429 紅、
  空 commit 重觸發）。tag `0.h.e`。
- 第二百零五輪（完成）：UBStorage 參照端切換完成
  L1MonsterInstance／L1UbSpawn／UbTime／UbSet。
  UBReferrerSwitchTest 4 檢查 PASS。Commit `4d388e3`，
  Build 52330590790（JDK 17/21，含新測試）／Smoke 52330603712
  雙模式流程全串 success。tag `0.h.f`。
- 第二百零六輪（完成）：CardUseStorage 參照端續切
  CardSet 四處。CardUseReferrerSwitchTest 3 檢查
  PASS。Commit `ccd87e1`，Build 52331109343（JDK 17/21，含
  新測試）／Smoke 52331121523 雙模式流程全串 success。
  tag `0.h.g`。
- 第二百零七輪（完成）：CardUseStorage 參照端切換完成
  L1ItemStatus。CardUseReferrerSwitch2Test 3 檢查
  PASS。Commit `b29620f`，Build 52331888249（JDK 17/21，含新
  測試）／Smoke 52331901264 雙模式流程全串 success。
  tag `0.h.h`。
- 第二百零八輪（完成）：singleton 介面小步
  `NpcTeleportActionStorage`（NpcTeleportActionTable
  實作、入口不變、Npc_Teleport 切換）。
  NpcTeleportActionStorageInterfaceTest 4 檢查 PASS。
  Commit `a70ab24`，Build 52332515716（JDK 17/21，含新測試）／
  Smoke 52332527185 雙模式流程全串 success。tag `0.h.i`。
- 第二百零九輪（完成）：singleton 介面小步
  `BeginnerStorage`（BeginnerTable 實作、入口不變、
  C_CreateChar 首切）。BeginnerStorageInterfaceTest 4
  檢查 PASS。Commit `2033477`，Build 52333053018（JDK 17/21，
  含新測試）／Smoke 52333064442 雙模式流程全串 success。
  tag `0.h.j`。
- 第二百一十輪（完成）：singleton 介面小步
  `CastleWarGiftStorage`（CastleWarGiftTable 實作、
  入口不變、ServerWarExecutor 首切）。
  CastleWarGiftStorageInterfaceTest 5 檢查 PASS。
  Commit `ddeb831`，Build 52333674924（JDK 17/21，含新測試）／
  Smoke 52333687123 雙模式流程全串 success。tag `0.h.k`。
- 第二百一十一輪（完成，評估輪）：bot 玩家／NPC
  shadow／夥伴互動＋常駐居民評估
  （docs/Bot_Npc_Partner_Test_Assessment.md，只評估
  不實作）。Commit `2083cfd`，Build 52334423260（JDK 17/21）／
  Smoke 52334437128 雙模式流程全串 success。tag `0.h.l`。
- 本批第二十批二百零二～二百一十一輪總結：四介面
  參照端全數切換完成、singleton 新介面三個、評估
  輪一輪；新增邊界測試 33 檢查；204 Smoke 429 空
  commit 重觸發，其餘首跑雙綠。NPC 對話副作用仍未
  覆蓋。完成定義定案：全部 singleton/呼叫點切完＋
  相依方向乾淨（估 80–100 輪），完成時才 checkpoint
  tag＋preserve branch 供評估，之後才進 Kotlin。
  下一步候選：singleton 介面逐個、GameServer load
  參照端、PcPacketOutlet 逐群、NPC pack 解析、
  L1PcInstance facade 小步。本批停、等再授權。
- 第二百一十二輪（完成）：singleton 介面小步
  `DungeonRStorage`（DungeonRTable 實作、入口不變、
  C_MoveChar 首切（GameServer load 未切））。DungeonRStorageInterfaceTest
  4 檢查 PASS。Commit `b57195c`，Build 52342388600
  （JDK 17/21，含新測試）／Smoke 52343002799
  雙模式流程全串 success。tag `0.h.m`。
- 第二百一十三輪（完成）：singleton 介面小步
  `GetBackRestartStorage`（GetBackRestartTable 實作、入口不變、
  C_LoginToServer 首切（GameServer load 未切））。GetBackRestartStorageInterfaceTest
  6 檢查 PASS。Commit `61dd64d`，Build 52343579636
  （JDK 17/21，含新測試）／Smoke 52343588552
  雙模式流程全串 success。tag `0.h.n`。
- 第二百一十四輪（完成）：singleton 介面小步
  `ItemMsgStorage`（ItemMsgTable 實作、入口不變、
  DropShare 首切（GameServer load 未切））。ItemMsgStorageInterfaceTest
  4 檢查 PASS。Commit `3169ce0`，Build 52344180337
  （JDK 17/21，含新測試）／Smoke 52344186729
  雙模式流程全串 success。tag `0.h.o`。
- 第二百一十五輪（完成）：singleton 介面小步
  `ResolventStorage`（ResolventTable 實作、入口不變、
  Dissolution 首切（GameServer load 未切））。ResolventStorageInterfaceTest
  4 檢查 PASS。Commit `3153e46`，Build 52345190048
  （JDK 17/21，含新測試）／Smoke 52345196031
  雙模式流程全串 success。tag `0.h.p`。
- 第二百一十六輪（完成）：singleton 介面小步
  `MobGroupStorage`（MobGroupTable 實作、入口不變、
  L1MobGroupSpawn 首切（GameServer load 未切））。MobGroupStorageInterfaceTest
  4 檢查 PASS。Commit `39a1968`，Build 52345774631
  （JDK 17/21，含新測試）／Smoke 52345781313
  雙模式流程全串 success。tag `0.h.q`。
- 第二百一十七輪（完成）：singleton 介面小步
  `TrapTableStorage`（TrapTable 實作、入口不變、
  TrapsSpawn 首切（GameServer load 未切、static reload
  不變）；名稱避開既有 TrapStorage）。TrapTableStorageInterfaceTest
  4 檢查 PASS。Commit `c1efa36`，Build 52346890953
  （JDK 17/21，含新測試）／Smoke 52346898175
  雙模式流程全串 success。tag `0.h.r`。
- 第二百一十八輪（完成）：singleton 介面小步
  `NpcScoreStorage`（NpcScoreTable 實作、入口不變、
  L1MonsterInstance 首切（GameServer load 未切））。NpcScoreStorageInterfaceTest
  5 檢查 PASS。Commit `998f967`，Build 52928000054
  （JDK 17/21，含新測試）／Smoke 52928009291
  雙模式流程全串 success。tag `0.h.s`。
- 第二百一十九輪（完成）：singleton 介面小步
  `ItemTeleportStorage`（ItemTeleportTable 實作、入口不變、
  SOR_UserSet 首切（GameServer load 未切））。ItemTeleportStorageInterfaceTest
  4 檢查 PASS。Commit `1684fb3`，Build 52929507321
  （JDK 17/21，含新測試）／Smoke 52929512065
  雙模式流程全串 success。tag `0.h.t`。
- 第二百二十輪（完成）：singleton 介面小步
  `WeaponSkillStorage`（WeaponSkillTable 實作、入口不變、
  L1WeaponSkill 首切（GameServer load 未切））。WeaponSkillStorageInterfaceTest
  4 檢查 PASS。Commit `572f94e`，Build 52930235293
  （JDK 17/21，含新測試）／Smoke 52930244465
  雙模式流程全串 success。tag `0.h.u`。
- 第二百二十一輪（完成）：singleton 介面小步
  `CommandsStorage`（CommandsTable 實作、入口不變、
  L1CommandHelp 首切（GameServer load 未切））。CommandsStorageInterfaceTest
  5 檢查 PASS。Commit `f6494ea`，Build 52931141735
  （JDK 17/21，含新測試）／Smoke 52931146001
  雙模式流程全串 success。tag `0.h.v`。
- 本批第二十一批二百一十二～二百二十一輪總結：
  singleton 新介面十個（DungeonR/GetBackRestart/
  ItemMsg/Resolvent/MobGroup/TrapTable/NpcScore/
  ItemTeleport/WeaponSkill/Commands，各含首個參照端
  切換，GameServer load 未切）；新增邊界測試 44 檢查；
  215、217 首跑紅（同名碰撞）修正後雙綠，其餘首跑
  雙綠。217–221 於 2026-12-31 額度重置後續行完成。
  下一步候選：singleton 介面逐個（Poly/MapLevel/
  MapExp/ArmorSet/QuestMap/Exp/NpcChat/Getback 等）、
  已定義介面參照端續切、GameServer load 參照端、
  PcPacketOutlet 逐群、NPC pack 解析、L1PcInstance
  facade 小步。本批停、等再授權。
- 第二百二十二輪（完成）：singleton 介面小步
  `PolyStorage`（PolyTable 實作、入口不變、
  Sosc_PolyReel 首切（GameServer load 未切））。PolyStorageInterfaceTest
  5 檢查 PASS。Commit `5686a11`，Build 52933774330
  （JDK 17/21，含新測試）／Smoke 52933790857
  雙模式流程全串 success。tag `0.h.w`。
- 第二百二十三輪（完成）：singleton 介面小步
  `MapLevelStorage`（MapLevelTable 實作、入口不變、
  L1PcInstance 首切（GameServer load 未切））。MapLevelStorageInterfaceTest
  4 檢查 PASS。Commit `46e2bc4`，Build 52934689457
  （JDK 17/21，含新測試）／Smoke 52934700137
  雙模式流程全串 success。tag `0.h.x`。
- 第二百二十四輪（完成）：singleton 介面小步
  `MapExpStorage`（MapExpTable 實作、入口不變、
  CalcExp 首切（GameServer load 未切））。MapExpStorageInterfaceTest
  5 檢查 PASS。Commit `ea48453`，Build 52935401812
  （JDK 17/21，含新測試）／Smoke 52935411009
  雙模式流程全串 success。tag `0.h.y`。
- 第二百二十五輪（完成）：singleton 介面小步
  `ArmorSetStorage`（ArmorSetTable 實作、入口不變、
  ArmorSet 首切（GameServer load 未切））。ArmorSetStorageInterfaceTest
  4 檢查 PASS。Commit `2b98691`，Build 52936140998
  （JDK 17/21，含新測試）／Smoke 52936150985
  雙模式流程全串 success。tag `0.h.z`。
- 第二百二十六輪（完成）：singleton 介面小步
  `QuestMapStorage`（QuestMapTable 實作、入口不變、
  Ring 首切（GameServer load 未切））。QuestMapStorageInterfaceTest
  7 檢查 PASS。Commit `32d615a`，Build 52936712969
  （JDK 17/21，含新測試）／Smoke 52936718408
  雙模式流程全串 success。tag `0.i.a`。
- 第二百二十七輪（完成）：singleton 介面小步
  `NpcChatStorage`（NpcChatTable 實作、入口不變、
  NpcChatTimer 首切（GameServer load 未切））。NpcChatStorageInterfaceTest
  9 檢查 PASS。Commit `ef23068`，Build 52937291914
  （JDK 17/21，含新測試）／Smoke 52937302252
  雙模式流程全串 success。tag `0.i.b`。
- 第二百二十八輪（完成）：singleton 介面小步
  `DoorSpawnStorage`（DoorSpawnTable 實作、入口不變、
  L1CrownInstance 首切（GameServer load 未切））。DoorSpawnStorageInterfaceTest
  4 檢查 PASS。Commit `4b594a4`，Build 52937683357
  （JDK 17/21，含新測試）／Smoke 52937690399
  雙模式流程全串 success。tag `0.i.c`。
- 第二百二十九輪（完成）：singleton 介面小步
  `DungeonStorage`（DungeonTable 實作、入口不變、
  C_EnterPortal 首切（GameServer load 未切））。DungeonStorageInterfaceTest
  4 檢查 PASS。Commit `5df6533`，Build 52938081219
  （JDK 17/21，含新測試）／Smoke 52938088088
  雙模式流程全串 success。tag `0.i.d`。
- 第二百三十輪（完成）：singleton 介面小步
  `EventStorage`（EventTable 實作、入口不變、
  EventSpawnTable 首切（GameServer load 未切））。EventStorageInterfaceTest
  6 檢查 PASS。Commit `27f6c85`，Build 52938659226
  （JDK 17/21，含新測試）／Smoke 52938671185
  雙模式流程全串 success。tag `0.i.e`。
- 第二百三十一輪（完成）：singleton 介面小步
  `PetItemStorage`（PetItemTable 實作、入口不變、
  C_UsePetItem 首切（GameServer load 未切））。PetItemStorageInterfaceTest
  4 檢查 PASS。Commit `c12cd6f`，Build 52939331322
  （JDK 17/21，含新測試）／Smoke 52939338143
  雙模式流程全串 success。tag `0.i.f`。
- 本批第二十二批二百二十二～二百三十一輪總結：
  singleton 新介面十個（Poly/MapLevel/MapExp/
  ArmorSet/QuestMap/NpcChat/DoorSpawn/Dungeon/
  Event/PetItem，各含首個參照端切換，GameServer
  load 未切；Exp/Getback 多 static 跳過）；新增
  邊界測試 52 檢查；十輪首跑雙綠。下一步候選：
  singleton 介面逐個（BadIp/CharObjid/DollPower/
  Maps/Npc/Quest/SkillsItem/Spr/Item 等）、已定義
  介面參照端續切、GameServer load 參照端、
  PcPacketOutlet 逐群、NPC pack 解析、L1PcInstance
  facade 小步。本批停、等再授權。
- 第二百三十二輪（完成）：singleton 介面小步
  `CharObjidStorage`（CharObjidTable 實作、入口不變、
  C_AddBuddy 首切（GameServer load 未切；BadIpDatabase
  全 static 跳過））。CharObjidStorageInterfaceTest
  11 檢查 PASS。Commit `7b122c9`，Build 52941460700
  （JDK 17/21，含新測試）／Smoke 52941484077
  雙模式流程全串 success。tag `0.i.g`。
- 第二百三十三輪（完成）：singleton 介面小步
  `DollPowerStorage`（DollPowerTable 實作、入口不變、
  DollSolution 首切（GameServer load 未切））。
  DollPowerStorageInterfaceTest 5 檢查 PASS。
  Commit `502bf5f`，Build 52941949164
  （JDK 17/21，含新測試）／Smoke 52941954249
  雙模式流程全串 success。tag `0.i.h`。
- 第二百三十四輪（完成）：singleton 介面小步
  `MapsStorage`（MapsTable 實作、入口不變、
  Clan_Teleprot 首切（GameServer load 未切））。
  MapsStorageInterfaceTest 25 檢查 PASS。
  Commit `2816747`＋修正 `e968553`（final class
  漏 implements，首跑紅後修正），Build 52942651355
  （JDK 17/21，含新測試）／Smoke 52942656539
  雙模式流程全串 success。tag `0.i.i`。
- 第二百三十五輪（完成）：singleton 介面小步
  `NpcStorage`（NpcTable 實作、入口不變、
  Pet_Collar 首切（GameServer load 未切））。
  NpcStorageInterfaceTest 9 檢查 PASS。
  Commit `b4b355d`＋修正 `ee14d34`（多載 @Override
  位置，首跑紅後修正），Build 52943510546
  （JDK 17/21，含新測試）／Smoke 52943515403
  雙模式流程全串 success。tag `0.i.j`。
- 第二百三十六輪（完成）：singleton 介面小步
  `QuestStorage`（QuestTable 實作、入口不變、
  QuestSet 首切（GameServer load 未切））。
  QuestStorageInterfaceTest 7 檢查 PASS。
  Commit `5712fa2`，Build 52943880900
  （JDK 17/21，含新測試）／Smoke 52943886945
  雙模式流程全串 success。tag `0.i.k`。
- 第二百三十七輪（完成）：singleton 介面小步
  `SkillsItemStorage`（SkillsItemTable 實作、入口不變、
  C_SkillBuyItemOK 首切（GameServer load 未切））。
  SkillsItemStorageInterfaceTest 4 檢查 PASS。
  Commit `b4fe98a`，Build 52944431897
  （JDK 17/21，含新測試）／Smoke 52944438758
  雙模式流程全串 success。tag `0.i.l`。
- 第二百三十八輪（完成）：singleton 介面小步
  `SprStorage`（SprTable 實作、入口不變、
  Npc_Aanon 首切（GameServer load 未切））。
  SprStorageInterfaceTest 12 檢查 PASS。
  Commit `d219da4`，Build 52944835550
  （JDK 17/21，含新測試）／Smoke 52944840907
  雙模式流程全串 success。tag `0.i.m`。
- 第二百三十九輪（完成）：singleton 介面小步
  `ItemStorage`（ItemTable 實作、入口不變、
  OnlineGiftSet 首切（GameServer load 未切））。
  ItemStorageInterfaceTest 9 檢查 PASS。
  Commit `b75f9c4`，Build 52945173407
  （JDK 17/21，含新測試）／Smoke 52945179183
  雙模式流程全串 success。tag `0.i.n`。
- 第二百四十輪（完成）：singleton 介面小步
  `CustomAttachStatStorage`（CustomAttachStatTable
  實作、入口不變、CustomArmorAttachStat 首切
  （GameServer load 未切））。
  CustomAttachStatStorageInterfaceTest 5 檢查 PASS。
  Commit `5fb753b`，Build 52945708962
  （JDK 17/21，含新測試）／Smoke 52945713781
  雙模式流程全串 success。tag `0.i.o`。
- 第二百四十一輪（完成）：singleton 介面小步
  `CustomSpecialStatStorage`（CustomSpecialStatTable
  實作、入口不變、CustomSpecialStat 首切
  （GameServer load 未切））。
  CustomSpecialStatStorageInterfaceTest 4 檢查 PASS。
  Commit `cd0d516`，Build 52946188530
  （JDK 17/21，含新測試）／Smoke 52946194844
  雙模式流程全串 success。tag `0.i.p`。
- 本批第二十三批二百三十二～二百四十一輪總結：
  singleton 新介面十個（CharObjid/DollPower/Maps/
  Npc/Quest/SkillsItem/Spr/Item/CustomAttachStat/
  CustomSpecialStat，各含首個參照端切換，GameServer
  load 未切；BadIpDatabase 全 static 跳過）；新增
  邊界測試 91 檢查；234/235 首跑紅修正後雙綠，
  其餘首跑雙綠。下一步候選：已定義介面參照端
  續切、GameServer load 參照端、PcPacketOutlet
  逐群、NPC pack 解析、L1PcInstance facade 小步。
  本批停、等再授權。
- 第二百四十二輪（完成）：ItemTeleportStorage 參照端切換完成
  （SOR_UserSet2/3/4 getLoc 與 GameServer load 改經 ItemTeleportStorage 型別，實例參照端全數切換完成）。
  ItemTeleportStorageReferrerSwitchTest 4 檢查 PASS。
  Commit `e0367b1`，Build 52950837148
  （JDK 17/21，含新測試）／Smoke 52950842581
  雙模式流程全串 success。tag `0.i.q`。
- 第二百四十三輪（完成）：WeaponSkillStorage 參照端切換完成
  （L1ReloadWeapon 與 GameServer load 改經 WeaponSkillStorage 型別，實例參照端全數切換完成）。
  WeaponSkillStorageReferrerSwitchTest 4 檢查 PASS。
  Commit `31c1678`，Build 52951161057
  （JDK 17/21，含新測試）／Smoke 52951166127
  雙模式流程全串 success。tag `0.i.r`。
- 第二百四十四輪（完成）：CommandsStorage 參照端切換完成
  （GMCommands 兩處 get 與 GameServer load 改經 CommandsStorage 型別，實例參照端全數切換完成）。
  CommandsStorageReferrerSwitchTest 5 檢查 PASS。
  Commit `079a4f3`，Build 52951537769
  （JDK 17/21，含新測試）／Smoke 52951542498
  雙模式流程全串 success。tag `0.i.s`。
- 第二百四十五輪（完成）：DungeonStorage 參照端切換完成
  （C_MoveChar dg、L1Reload 與 GameServer load 改經 DungeonStorage 型別，實例參照端全數切換完成）。
  DungeonStorageReferrerSwitchTest 4 檢查 PASS。
  Commit `94f2680`，Build 52952077758
  （JDK 17/21，含新測試）／Smoke 52952082801
  雙模式流程全串 success。tag `0.i.t`。
- 第二百四十六輪（完成）：EventStorage 參照端切換完成
  （L1Reload load 與 GameServer load/size 改經 EventStorage 型別，實例參照端全數切換完成）。
  EventStorageReferrerSwitchTest 6 檢查 PASS。
  Commit `5712827`，Build 52952506192
  （JDK 17/21，含新測試）／Smoke 52952512993
  雙模式流程全串 success。tag `0.i.u`。
- 第二百四十七輪（完成）：DollPowerStorage 參照端切換完成
  （Magic_Doll 三處 get_type（迴圈內兩處共用一次 get）與 GameServer load 改經 DollPowerStorage 型別，實例參照端全數切換完成）。
  DollPowerStorageReferrerSwitchTest 5 檢查 PASS。
  Commit `8c651cb`，Build 52953029005
  （JDK 17/21，含新測試）／Smoke 52953036807
  雙模式流程全串 success。tag `0.i.v`。
- 第二百四十八輪（完成）：PetItemStorage 參照端切換完成
  （L1PetInstance 兩處、L1ItemStatus getTemplate 與 GameServer load 改經 PetItemStorage 型別，實例參照端全數切換完成）。
  PetItemStorageReferrerSwitchTest 4 檢查 PASS。
  Commit `adf0257`，Build 52953573103
  （JDK 17/21，含新測試）／Smoke 52953578795
  雙模式流程全串 success。tag `0.i.w`。
- 第二百四十九輪（完成）：MapLevelStorage 參照端切換完成
  （L1PcInstance finally 段 get_level 與 GameServer load 改經 MapLevelStorage 型別，實例參照端全數切換完成）。
  MapLevelStorageReferrerSwitchTest 4 檢查 PASS。
  Commit `7020475`，Build 52954027840
  （JDK 17/21，含新測試）／Smoke 52954034048
  雙模式流程全串 success。tag `0.i.x`。
- 第二百五十輪（完成）：ArmorSetStorage 參照端切換完成
  （L1Reload、L1ReloadArmor 與 GameServer load
  改經 ArmorSetStorage 型別，實例參照端全數
  切換完成）。
  ArmorSetStorageReferrerSwitchTest 4 檢查 PASS。
  Commit `b639856`，Build 52955010944
  （JDK 17/21，含新測試）／Smoke 52955015903
  雙模式流程全串 success。tag `0.i.y`。
  （首跑 Build JDK 21 腿紅、空 commit 重觸發雙綠）
- 第二百五十一輪（完成）：MapExpStorage 參照端切換完成
  （GameServer load 改經 MapExpStorage 型別，實例參照端全數切換完成（Teleportation 註解內舊呼叫保留未動））。
  MapExpStorageReferrerSwitchTest 5 檢查 PASS。
  Commit `bdd247e`，Build 52958519116
  （JDK 17/21，含新測試）／Smoke 52958524319
  雙模式流程全串 success。tag `0.i.z`。
- 本批第二十四批二百四十二～二百五十一輪總結：
  十個既有介面參照端全數切換完成（含
  GameServer load 與 L1Reload 系列）；新增
  邊界測試 45 檢查，外部介面零改動。
  下一步候選：參照端續切小群、GameServer
  load 續切、PcPacketOutlet 逐群、NPC pack
  解析、L1PcInstance facade 小步。本批停、
  等再授權。
- 第二百五十二輪（完成）：BeginnerStorage 參照端切換完成
  （GameServer load 改經 BeginnerStorage 型別，實例參照端全數切換完成）。
  BeginnerStorageReferrerSwitchTest 4 檢查 PASS。
  Commit `93e6348`，Build 52972054407
  （JDK 17/21，含新測試）／Smoke 52972059961
  雙模式流程全串 success。tag `0.j.a`。
- 第二百五十三輪（完成）：CastleWarGiftStorage 參照端切換完成
  （GameServer load 改經 CastleWarGiftStorage 型別，實例參照端全數切換完成）。
  CastleWarGiftStorageReferrerSwitchTest 5 檢查 PASS。
  Commit `70ed321`，Build 52972719575
  （JDK 17/21，含新測試）／Smoke 52972724506
  雙模式流程全串 success。tag `0.j.b`。
- 第二百五十四輪（完成）：DungeonRStorage 參照端切換完成
  （GameServer load 改經 DungeonRStorage 型別，實例參照端全數切換完成）。
  DungeonRStorageReferrerSwitchTest 4 檢查 PASS。
  Commit `b631ede`，Build 52973254518
  （JDK 17/21，含新測試）／Smoke 52973258922
  雙模式流程全串 success。tag `0.j.c`。
- 第二百五十五輪（完成）：GetBackRestartStorage 參照端切換完成
  （GameServer load 改經 GetBackRestartStorage 型別，實例參照端全數切換完成）。
  GetBackRestartStorageReferrerSwitchTest 6 檢查 PASS。
  Commit `52b53ab`，Build 52973741643
  （JDK 17/21，含新測試）／Smoke 52973746421
  雙模式流程全串 success。tag `0.j.d`。
- 第二百五十六輪（完成）：ItemMsgStorage 參照端切換完成
  （GameServer load 改經 ItemMsgStorage 型別，實例參照端全數切換完成）。
  ItemMsgStorageReferrerSwitchTest 4 檢查 PASS。
  Commit `4cea3c0`，Build 52974221552
  （JDK 17/21，含新測試）／Smoke 52974226828
  雙模式流程全串 success。tag `0.j.e`。
- 第二百五十七輪（完成）：ResolventStorage 參照端切換完成
  （GameServer load 改經 ResolventStorage 型別，實例參照端全數切換完成）。
  ResolventStorageReferrerSwitchTest 4 檢查 PASS。
  Commit `17ef081`，Build 52975075468
  （JDK 17/21，含新測試）／Smoke 52975081792
  雙模式流程全串 success。tag `0.j.f`。（首跑 Build 52974615683 JDK 21 腿紅、JDK 17 腿與 Smoke 52974621920 綠，空 commit 重觸發雙綠）
- 第二百五十八輪（完成）：MobGroupStorage 參照端切換完成
  （GameServer load 改經 MobGroupStorage 型別，實例參照端全數切換完成）。
  MobGroupStorageReferrerSwitchTest 4 檢查 PASS。
  Commit `7f3384f`，Build 52975401893
  （JDK 17/21，含新測試）／Smoke 52975406204
  雙模式流程全串 success。tag `0.j.g`。
- 第二百五十九輪（完成）：TrapTableStorage 參照端切換完成
  （GameServer load 改經 TrapTableStorage 型別，實例參照端全數切換完成）。
  TrapTableStorageReferrerSwitchTest 4 檢查 PASS。
  Commit `8fd117d`，Build 52975873697
  （JDK 17/21，含新測試）／Smoke 52975878233
  雙模式流程全串 success。tag `0.j.h`。
- 第二百六十輪（完成）：NpcScoreStorage 參照端切換完成
  （GameServer load 改經 NpcScoreStorage 型別，實例參照端全數切換完成）。
  NpcScoreStorageReferrerSwitchTest 5 檢查 PASS。
  Commit `da7f691`，Build 52976561899
  （JDK 17/21，含新測試）／Smoke 52976567106
  雙模式流程全串 success。tag `0.j.i`。
- 第二百六十一輪（完成）：PolyStorage 參照端切換完成
  （C_UseSkill 與 L1PolyMorph 四處 getTemplate、GameServer load 改經 PolyStorage 型別，實例參照端全數切換完成）。
  PolyStorageReferrerSwitchTest 5 檢查 PASS。
  Commit `303c8ed`，Build 52977670932
  （JDK 17/21，含新測試）／Smoke 52977678801
  雙模式流程全串 success。tag `0.j.j`。
- 本批第二十五批二百五十二～二百六十一輪總結：
  十個既有介面參照端全數切換完成（含
  GameServer load）；新增邊界測試 45
  檢查，外部介面零改動。下一批候選：參照端
  續切小群、PcPacketOutlet 逐群、NPC pack
  解析、L1PcInstance facade 小步。本批停、
  等再授權。
- 跳過候選（需先處理外部介面）：public `_originalHpr`/`_originalMpr`、
  public `_oldTime`（public 欄位外部可直接存取，抽出即改介面）；
  package-private `_venom_resist`（同 package 類別可直接存取，
  雖現況 grep 無同 package 直接存取，仍屬介面變更，留待
  參照端小介面階段一併處理）。
- 之後候選（第九十一輪後掃描）：本批完成 L1Character
  3 零件（2,417→2,404）、L1NpcInstance spawn、
  L1ItemInstance 2 零件（1,955→1,948）、L1SkillUse
  2 零件（3,122→3,120）、L1AttackPc 自有狀態，
  C_NPCAction 評估定案。下一批候選：L1Character
  knownObjects/knownPlayer 與 currentHp/Mp 等剩餘組、
  L1NpcInstance randomMove/nameId/Agro/home 組、
  L1ItemInstance durability/charge 組、L1SkillUse
  target 參照組、World 集合邊界、C_NPCAction
  context 化（行為拆分首輪）、L1PcInstance facade 化
  評估；跳過 public/protected/package-private 欄位
  （含 L1AttackMode protected 狀態）。
- 參照端換小介面與繼承鏈處理仍排在零件抽取之後。
- 長期順序定案（2026-12-19）：先 Java 逐步全部拆解驗證
  （實體零件、參照端小介面、singleton 背後介面、模組化邊界），
  全部拆完、架構化、現代模組化、穩定通過測試後才轉 Kotlin；
  J Kotlin 延後到拆解完成之後。拆解剩餘清單與輪次估計見
  docs/Modernization_Roadmap.md 文末。
