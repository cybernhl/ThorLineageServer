# C_NPCAction 特徵測試作法（實體拆解第一百零一輪，文件輪）

日期：2026-12-20。範圍：只定作法、不動 code。前置評估見
`docs/C_NPCAction_Decomposition_Assessment.md`（第九十一輪）：
4,290 行、無實例狀態、建構子約 3,387 行巨型分派、98 處
硬編碼 npcId、共享區域變數 htmlid 等貫穿、CI Smoke 不覆蓋
NPC 對話路徑。本輪把「先定特徵測試作法再動」定案如下，
之後 context 化與 handler 抽取依此驗證。

## 為什麼不能直接用現有邊界測試形狀

- 狀態零件的邊界測試是純物件進出；C_NPCAction 的輸入是
  加密封包 byte[]＋ClientExecutor，輸出是 sendPackets 副作用
  與 DB/背包/任務狀態變更，沒有回傳值可 assert。
- 建構子即執行：new 出來就跑完整分派，無法先注入假物件
  再呼叫；pc 由 client.getActiveChar() 取得、obj 由
  World.findObject 取得，兩者都是全域查找。
- 例外整段 catch 吞掉（log 被註解），測試失敗模式是
  「沒送封包」而非拋例外，assert 必須看封包紀錄。

## 定案作法（三層，依序）

1. 純 helper 先行（可立即做，下一批候選）：
   karmaLevelToHtmlId(level) 是純函式，先抽到獨立類別並補
   邊界測試（各 level 邊界與預設值），作為行為拆分第一個
   可驗證成果；makeWarTimeStrings/makeUbInfoStrings 需先
   確認是否碰全域狀態，純的比照辦理。
2. context 物件化時同步立「封包紀錄」測試縫：
   context 持有 pc/obj/npc/action 與 htmlid/htmldata/
   materials 等共享變數；sendPackets 收尾點（htmlid != null
   送 S_NPCTalkReturn）先抽成 context 的單一出口方法，
   測試以假出口紀錄 (npcId, htmlid, htmldata) 三元組，
   不必攔截 ClientExecutor 的網路層。此縫是 context 輪的
   一部分，不另改外部介面。
3. handler 主題組抽取前補最小特徵案例：
   每組至少 2–3 個代表案例（命中分支、action 不符落到
   收尾、guard 提前 return），以假 pc（L1PcInstance(null)
   或其子類覆寫 sendPackets 紀錄）＋假 npc template
   （只設 npcId/classname）＋World 登錄假 obj 驅動；
   封包 byte[] 以既有 ClientBasePacket 讀取格式組裝
   （objId、action 字串、classname 條件多讀的 readS 次數
   逐字保留）。案例只鎖「送出哪個 htmlid/是否 return」，
   不鎖 DB 副作用；碰 DB 的分支（房屋/城堡稅金）先標記
   跳過、留流程測試擴充。

## 不採用的作法與理由

- 流程測試（Smoke a-db→g-db-verify）擴充 NPC 對話：
  需要真客戶端封包序列與 DB 種子資料，成本高且覆蓋慢，
  留到 handler 抽完後的回歸，不作抽取前置。
- Mock 框架（Mockito 等）：專案目前零 mock 相依、邊界
  測試全是手寫 main；為單一類別引入框架與 CI 相依
  不划算，假物件手寫即可。
- 全分支覆蓋：98 處 npcId 多為任務腳本，逐一特徵化
  成本超過拆分收益；只鎖每組代表路徑＋優先序不變
  （handler 清單依原順序詢問）。

## 驗證門檻（之後每輪）

- context 輪：編譯＋Smoke 雙綠＋逐字搬移 diff 檢視；
  行為等價靠搬移紀律，不宣稱特徵覆蓋。
- helper 輪：邊界測試進 CI Build（比照狀態零件）。
- handler 輪：該組特徵案例進 CI Build 且全綠才算完成；
  無案例的組不抽。Smoke 雙模式仍每輪跑（防啟動回歸），
  但不宣稱它覆蓋對話路徑。

## 未驗證

- 本文件為靜態分析定案，未實作假 pc/npc harness；
  L1PcInstance(null) 建構與 sendPackets 覆寫可行性、
  World 登錄假 obj 的清理方式，待 context 輪實作時驗證。
- npcId 死分支（無對應模板）未盤點，handler 分組前
  以 npc 模板表核對後再決定是否保留分支。
