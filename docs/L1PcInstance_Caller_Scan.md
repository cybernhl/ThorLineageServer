# L1PcInstance 參照端呼叫分群掃描（實體拆解第一百一十八輪，文件輪）

日期：2026-12-20。範圍：只掃描、不動 code。前置評估見
`docs/L1PcInstance_Facade_Assessment.md`（第一百一十一輪：
6,909 行/71 零件、狀態零件到邊際、facade 化在參照端）。
本輪補上該評估未盤點的呼叫點數量與分群，作為參照端
小介面逐群切換的排程依據。流程覆蓋已先補 g-chat
（第一百一十七輪），移動/戰鬥仍未覆蓋。

## 量測（靜態 grep，GameServer/src/main/java）

- 引用 `L1PcInstance` 型別：1,429 個檔案、5,295 處。
  fan-in 極高，任何簽名層級的介面切換都不能一次做。
- 主要 package（檔案數）：server/model 117、
  data/item_etcitem 117、server/command/executor 99、
  data/npc/mob 93、server/clientpackets 92、
  server/serverpackets 77、data/npc/quest 68、
  model/skill/skillmode 41、model/doll 41、
  model/Instance 37。data/* 腳本類合計占近半，
  多為「拿到 pc 後讀狀態/發道具/送封包」的唯讀或
  單向副作用用法。
- `pc.` 方法呼叫熱點（全域計數）：sendPackets 4,015、
  getInventory 1,717、getId 864、getQuest 789、
  getName 369、hasSkillEffect 328、getLevel 314、
  getMapId 252、getY 172、getX 171、sendPacketsX8 122、
  sendPacketsAll 90。封包出口一項就占壓倒性多數。
- public 欄位 `_originalHpr`/`_originalMpr`/`_oldTime`：
  類別外零直接存取（只有註解提及），內部存取各
  2-3 處。收欄位前仍須先加 accessor 兩階段走，
  但遷移成本實際很低；本批依規則跳過、不硬做。

## 分群與切換順序建議（之後逐輪、一群一輪）

1. 封包出口介面（sendPackets/sendPacketsX8/
   sendPacketsAll/sendPacketsX10/sendPacketsXR，
   簽名皆 `void (OpcodesServer)`）：呼叫量最大、
   語意最單一，且與 C_NPCAction handler 的封包紀錄
   測試縫共用。先定義小介面由 L1PcInstance 實作
   （不改任何呼叫點），再逐 package 把參數型別
   換成介面；data/* 腳本群最後動。
2. 身分/座標唯讀介面（getId/getName/getLevel/
   getMapId/getX/getY/getHeading）：純讀、無副作用，
   適合 serverpackets 建構子先行試點。
3. 背包/任務存取（getInventory/getQuest）：回傳
   可變物件、呼叫端直接改狀態，介面化收益低，
   排在唯讀群之後，且需先定背包自身邊界。
4. 狀態查詢（hasSkillEffect/isElf/isCrown 等）：
   與 L1Character 繼承鏈耦合，介面應定義在
   Character 層而非 Pc 層，留繼承鏈階段。
5. 連線參照（_out/_netConnection/getNetConnection）：
   與封包出口介面同批設計，不單獨抽。

## 跳過與未驗證

- 本輪不動任何介面：public/package-private 欄位、
  protected 狀態、繼承鏈方法一律跳過，理由同前批。
- 計數為 grep 靜態值：`pc` 以外變數名（player 等）
  的呼叫未全計，實際呼叫量更高；分群比例僅供排序。
- 真客戶端、移動/戰鬥流程仍未驗證；介面切換前
  應再補移動流程階（g-chat 之後）。
- Kotlin 轉換仍排在 Java 拆解/介面階段穩定之後。
