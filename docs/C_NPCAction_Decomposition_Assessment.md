# C_NPCAction 行為拆分評估（實體拆解第九十一輪）

日期：2026-12-20。範圍：只評估、不動 code（本輪結論：
邊界尚不清楚到可安全單輪抽取，先立文件與拆分順序）。

## 現況量測（靜態掃描）

- `C_NPCAction.java` 4,290 行，`extends ClientBasePacket`。
- 無實例狀態欄位：只有 `static _log` 與 `static _random`。
  因此沒有可比照 Pc/Character 的「狀態零件」可抽，
  拆的是行為（封包分派），不是狀態。
- 建構子約第 82–3,468 行（約 3,387 行）是單一巨型
  分派函式；其後 23 個 private helper（第 3,470–4,290
  行：karmaLevelToHtmlId、watchUb/enterUb、
  enterHauntedHouse、poly/polyByKeplisha、sellHouse、
  openCloseDoor/Gate、repairGate、payFee、makeHouseTax/
  WarTimeStrings、getYaheeAmulet/getBarlogEarring、
  talkToDimensionDoor、getBlood/SoulCrystalByKarma、
  ShowCraftList 等）已是相對獨立的小函式。
- 分派層次（建構子內依序）：
  1. 前置 guard：ghost/dead/teleport/privateShop 直接 return。
  2. 玩家商店 NPC（`WorldPcShop`、npcId 3067888）特例，
     依 classname 決定是否多讀一個 `readS()`，距離檢查。
  3. 寵物/召喚獸 action（`getActionPet/Summon().action`）。
  4. NPC executor（`npc.ACTION.action`）。
  5. XML 驅動的 `L1NpcAction`（`NpcActionTable.get(s, pc, obj)`
     → `execute` 回 `L1NpcHtml`）——既有的行為外置框架。
  6. 硬編碼 npcId else-if 長鏈（約第 1,150–3,340 行）：
     `get_npcId() ==` 共 98 處，城堡守衛/keeper、次元之門
     （80059–80062）、各任務 NPC 等逐一比對，內部再以
     action 字串分派（`s.equals` 327 處、
     `s.equalsIgnoreCase` 282 處）。
  7. 製作（craft）尾段：materials/counts/createitem/
     createcount 檢查容量/重量、消費材料、產出道具、
     success/failure html。
  8. 收尾：`htmlid != null` 時送 `S_NPCTalkReturn`；
     例外整段 catch 吞掉（log 被註解）、finally `over()`。
- 共享區域變數貫穿全程：`htmlid/success_htmlid/
  failure_htmlid/htmldata/materials/counts/createitem/
  createcount/npctemp`（`htmlid =` 共 387 處），
  `sendPackets` 155 處、`return;` 52 處。
  分支多以「設定 htmlid 後落到收尾」或「直接 return」
  兩種方式結束，混雜使用。

## 為什麼不能直接照狀態零件節奏抽

- 無狀態可搬；行為抽取的風險在順序與共享區域變數：
  else-if 長鏈的先後即優先序，任一分支提前/延後都會
  改變命中行為；htmlid/materials 等是跨分支的隱含
  回傳通道，直接切函式會被迫改簽名或漏掉副作用。
- 無現成特徵測試（characterization test）覆蓋 NPC 對話
  路徑：CI Smoke 流程（a-db→g-db-verify）不觸發
  C_NPCAction 的任務/城堡/房屋分支，抽錯了 CI 不會紅。
  這與狀態零件「邊界測試鎖行為」的前提不同。
- 封包讀取有條件式多讀（classname 決定 readS 次數），
  讀取順序屬協定面，拆分時必須原樣保留在入口層。

## 建議拆分順序（之後逐輪、一輪一邊界）

1. 先立 context/result 物件：把 pc/obj/npc/action 字串
   與 htmlid/htmldata/materials 等共享區域變數收進
   一個 package-private context（純搬移、行為不變），
   這是後續所有 handler 抽取的前提，本身可算一輪，
   並以編譯＋Smoke 驗證（行為等價靠逐字搬移）。
2. 抽前置 guard＋商店 NPC＋寵物/召喚/executor/XML
   action 前置分派為入口層函式（回傳 handled 與否），
   封包讀取留在建構子。
3. 抽製作尾段為 craft handler（輸入 materials 組、
   輸出 success/failure html），邊界相對清楚。
4. npcId 長鏈依主題分組抽 handler（城堡/房屋、
   次元之門、karma 水晶、UB/鬼屋、變身等），每組一輪；
   handler 以「依原順序註冊的清單」依序詢問、
   回傳 handled/html，嚴禁重排優先序。
5. 純函式 helper（karmaLevelToHtmlId 等）可先行抽出
   並補邊界測試，作為行為拆分的第一批可驗證成果。
6. 每組 handler 抽取前，先為該組補最小特徵測試或
   至少記錄手動驗證路徑；無測試覆蓋的組不硬抽。

## 估計

- 行為拆分約 8–15 輪（context 1、前置分派 1、craft 1、
  npcId 主題組 4–8、helper/測試 1–2、收尾 1），
  且需要先決定特徵測試的作法（假 pc/npc harness 或
  流程測試擴充），這是開工前置決策，不在本批範圍。
- 在此之前 C_NPCAction 維持原樣；它不擋其他大類別
  的狀態零件抽取，也不擋 Kotlin 階段的介面設計
  （但轉 Kotlin 前應至少完成 context 化，否則巨型
  建構子會原樣搬過去）。

## 未驗證

- 本評估為靜態掃描，未實跑任何 NPC 對話路徑；
  npcId 分支的實際命中頻率、死分支（無此 npcId 的
  模板）未盤點，抽取前應先以 npc 模板表核對。
