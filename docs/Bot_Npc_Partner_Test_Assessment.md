# Bot 玩家／NPC／夥伴互動與常駐居民評估（第二百一十一輪，評估輪）

> 性質：只評估、不實作。使用者目的不只是測試——遊戲沒什麼人玩，
> 希望助理能接進遊戲裡，至少讓世界有人（bot 居民）。本文依 repo
> 現況實查（2026-12-28），未驗證處明說；工程量為輪次量級估計
> （一輪＝一步一 commit＋CI 雙綠的小步），不是承諾。

## 現況盤點（實查）

- 流程測試 client 已存在：`GameServer/src/test/java/com/lineage/flow/GameFlowTest.java`
  （615 行）＋`docs/Game_Flow_Test_Plan.md`。一條連線跑完整串：
  a-db（模板筆數/孤兒/seed 測試帳號）→ a-init（載入 log）→
  b-connect（初始封包 wire 34/opcode 0）→ c-login → d-create
  （擲骰總和 75 創角）→ e-list → f-enter（EnterGame op7、
  OwnCharStatus op12、MapID op40、OwnCharPack op11）→ g-chat
  （C_Chat op19 一般頻道 echo）→ h-move（C_MoveChar 一步＋
  desync 逼權威座標）→ i-attack（C_Attack op23 空擊，
  S_ChangeHeading＋S_AttackPacketPc target 0）→ g-db-verify。
  CI Smoke mysql/sqlite 雙模式每輪全串 PASS。
- 封包層：`com.lineage.network.PacketCodec`（45 行介面）＋
  ChainedXorPacketCodec；出貨設定 packet_crypt=false，
  packet_crypt=true 未測（decoder XOR 表與 encoder 不對稱，
  見 Game_Flow_Test_Plan 未覆蓋清單）。serverpackets 209 檔、
  clientpackets 159 檔——協定面很大，bot 只需子集。
- NPC pack 未解析：S_NPCPack 與 S_OwnCharPack 共用
  S_OPCODE_CHARPACK（opcode 11），欄位佈局不同（NPC 版：
  x/y H、id D、gfx H、status C、heading C、light C、
  moveSpeed C、exp D、lawful H、nameId S、title S…尾段含
  HP 百分比 0xff 等固定值）。流程測試目前只以名字欄位辨識
  自己 pack，未解析其他物件 pack，因此 bot 現在「看不到」
  身邊 NPC/玩家的位置與 id。
- 真打怪命中/傷害未覆蓋：出生點附近確定性可打目標不在 repo
  資料內（spawn 在 CI bundle DB），命中含隨機、加速檢查間隔、
  怪 AI 移動/仇恨，一級人物數值非確定（第一百五十一輪 oracle
  評估定案，不硬做假綠）。前置：解析 NPC pack 取可見 NPC
  id/座標（或 seed 確定位置的怪），再以多次攻擊收集
  S_AttackPacketPc damage byte 與目標 HP 變化作統計 oracle。
- NPC 執行框架已存在：`com.lineage.data.executor.NpcExecutor`
  （type 位元：1 對話判斷、2 對話執行、4 受攻擊、8 死亡、
  16 工作時間、32 召喚），data/npc 下已有 Npc_Teleport 等
  實作；L1NpcInstance（2,739 行）有 onPerceive 等既有 AI 掛點。
  C_NPCAction 已拆成 200 行分派殼＋58 handler，NPC 對話副作用
  仍未被 Smoke 覆蓋。
- 真客戶端未測：版本握手細節、創角畫面互動皆未驗證；
  使用者沒玩過、沒用真客戶端（既有定案）。

## 路 1：助理變成玩家 bot（流程測試 client 擴充）

可行性：高，是三條路裡地基最現成的一條。GameFlowTest 已證明
登入→創角→進遊戲→聊天→移動→空擊全鏈可由程式 client 完成，
且每輪 CI 雙模式回歸。擴充方向是把「一串斷言」改成「常駐
session＋行為迴圈」：維持連線、解析進來的 server 封包維護
世界狀態（自己座標/HP/MP、身邊物件）、依策略送 client 封包
（移動、聊天、攻擊、NPC 對話）。

所需封包解析（依序）：
1. NPC/玩家 pack（opcode 11 非自己版）——看見身邊物件的
   id/座標/名字，這是移動導航、選目標、互動的共同前置，
   也是真打怪 oracle 的前置。欄位佈局可由 S_NPCPack 原始碼
   逐欄對照寫 parser，再以流程測試新階驗證（進遊戲後能列出
   身邊 NPC）。估 2–4 輪（含特徵測試）。
2. 移動廣播與移除物件封包（S_MoveCharPacket 廣播不回送本人
   已知；S_RemoveObject 等）——維護物件表不過期。估 1–3 輪。
3. 聊天接收（S_Chat 各頻道）——聽懂玩家說話才能互動；
   g-chat 已證自己 echo，他人聊天格式需實測。估 1–2 輪。
4. NPC 對話（C_NPCTalk/C_NPCAction＋S_NPCTalkReturn html）——
   bot 主動跟 NPC 講話、選項、商店買賣。html 解析量大，
   先做「開啟對話＋選固定 action」子集。估 3–6 輪。
5. 戰鬥（真打怪）——依前述 oracle 前置，統計式驗證；
   bot 打怪練功還需 HP/MP 監控、死亡回村、補給迴圈。
   估 4–8 輪，且數值平衡未驗證。

能驗什麼：協定層全鏈（登入/創角/移動/聊天/NPC 對話/戰鬥
分派與傷害統計）、DB 持久化、雙模式（mysql/sqlite）一致性。
不能驗什麼：真客戶端渲染與操作體驗、packet_crypt=true、
真人玩家規模下的負載與經濟平衡。

工程量：最小可用 bot（登入常駐、站村莊聊天回應、跟隨座標
移動）約 5–10 輪；能打怪練功約再加 5–10 輪。行為策略
（何時說什麼、去哪）是另一層，不含在封包工程內。

## 路 2：助理變成 NPC（伺服器端 shadow 模組）

可行性：中高，且與「不污染原始碼」原則相容——新 folder
shadow 模組掛載，經既有 NpcExecutor 型別（talk/action/
attack/death）或 L1NpcInstance 子類別接入，不改既有分派。
NPC 本來就由 server 驅動，不需封包解析、不需帳號、不佔
玩家名額，行為直接呼叫 server 內部 API（移動、說話廣播、
給道具、傳送），能做的事比 bot 玩家多且穩。

代價與邊界：
- 掛載點需實查確認：NPC 模板/spawn 資料在 DB（npc_list
  1,483、spawnlist 8,316，營運資料不進 repo），新增一隻
  「助理 NPC」需要模板列＋spawn 列，屬資料面操作，
  CI bundle DB 是否含該列需另行安排（seed 方式比照
  flowtest01 只進 CI 臨時 DB 的前例可行）。
- NPC 是固定點位/巡邏的角色形態：適合村莊嚮導、商店、
  任務發布、聊天陪伴；不適合「跟玩家一起冒險練功」——
  那是玩家形態（路 1）或寵物/召喚形態（L1PetInstance/
  L1SummonInstance 既有框架，另案評估）。
- 對話內容走既有 html/action 機制（C_NPCAction 58 handler
  已拆解），自由對話需新增 handler 或走聊天廣播；
  NPC 主動說話（廣播封包）原始碼有無現成路徑未實查，
  屬未驗證。
- 拆解進行中（singleton/呼叫點介面化估 80–100 輪量級），
  shadow 模組依賴的內部 API 會隨拆解變動，掛載面越小越好；
  這也是建議先路 1 後路 2 的理由之一（bot 只依賴協定，
  協定是外部介面、拆解保證零改動）。

能驗什麼：NPC 對話副作用（目前 Smoke 未覆蓋的正是這塊）、
handler 行為、spawn/巡邏/AI 掛點。不能驗什麼：玩家視角的
協定正確性（NPC 路徑繞過 client 封包分派）。

工程量：最小 NPC（固定點位、被點開對話、固定回應）約
3–6 輪（含資料 seed 與流程測試新階：bot 或流程 client
去點它）；主動聊天/巡邏/任務再加 3–8 輪。

## 路 3：找夥伴互動測試（第二 bot 或真客戶端）

可行性：第二 bot 高、真客戶端低（目前）。
- 第二 bot：同一套 client 程式開兩條連線、兩個帳號/人物，
  即可驗「互相看見」（opcode 11 他人 pack）、聊天互通、
  交易/組隊/好友等雙人流程。前置與路 1 相同（先解析
  他人 pack），增量主要是 session 管理與雙人劇本。
  估在路 1 基礎上加 2–5 輪起，依劇本（聊天/交易/組隊/
  PK）逐個加。
- 真客戶端：使用者沒玩過、無真客戶端環境，版本握手與
  packet_crypt 未驗證；要走這條需先取得對應版本客戶端
  並實測登入，屬另一案，不建議作為夥伴測試的第一步。
- 「夥伴」若指第二個 agent 操控第二 bot：技術上就是兩個
  bot session 分別由兩個 agent 決策，封包層無差別；差別在
  決策層協調（誰說什麼、何時行動），不在本 repo 範圍。

能驗什麼：雙人可見性、聊天/交易/組隊等互動流程、廣播
封包正確性。不能驗什麼：真人操作體驗、客戶端渲染。

## 常駐居民面向（不只是測試）

測試 bot 與常駐居民需求不同：
- 測試 bot：短命、確定性、斷言導向，跑完就走，帳號/人物
  只存在 CI 臨時 DB（flowtest01 前例），失敗要紅燈。
- 常駐居民：長命、行為導向，要有「日常」——在村莊走動、
  主動打招呼、回應聊天、偶爾去打怪/買東西、被打會反應；
  失敗要能自動重連、不能因為居民掛掉拖垮 server 或洗版
  聊天頻道。人物資料要持久化（真帳號/人物列），等級/裝備
  會累積，涉及經濟與平衡（居民刷怪掉寶會不會污染經濟，
  需定規則：例如居民不撿寶、不交易、或收益回收）。
- 形態選擇：居民以玩家形態（路 1）最像「有人」——會移動、
  會說話、名字出現在玩家列表；NPC 形態（路 2）像「有
  角色」但玩家一看就知道是 NPC。兩者可並存：NPC 嚮導
  常駐村莊＋一隻 bot 玩家四處活動。
- 行為範圍（誠實分級）：
  - 現在地基可及（數輪內）：登入常駐、站定/巡邏移動、
    一般頻道聊天（關鍵字/LLM 回應屬決策層）、跟隨玩家座標。
  - 需封包解析前置（十輪量級）：看見身邊物件、選 NPC
    對話、商店買賣、打怪練功、死亡處理。
  - 困難/未驗證：複雜任務鏈、副本/攻城等多人玩法、
    與真人玩家長期社交記憶、packet_crypt=true 環境、
    真客戶端玩家眼中的外觀/動作是否自然（未實測）。
- 資源成本：每隻 bot 一條 TCP 連線＋一個 L1PcInstance，
  server 端成本與真人玩家同級（World 物件表、廣播範圍
  計算）；個位數居民對單機 server 負載可忽略（未實測，
  依架構推估），瓶頸不在連線數而在維運：自動重連、行為
  監控、帳號保管（居民帳密屬營運資料，不進 repo）、
  server 重啟後居民自動回來。決策層若接 LLM，每句回應
  有 API 成本與延遲，與封包層成本分開算。
- 風險：居民行為失控（洗版、卡牆、攻擊玩家）需行為護欄
  （頻率限制、活動範圍、白名單動作）；居民帳號被盜等同
  一般玩家帳號風險。這些是上線前要定的規則，不是封包
  工程能解決的。

## 順序建議

1. 先路 1 前置：解析 opcode 11 他人/NPC pack＋流程測試新階
   （同時解真打怪 oracle 前置，一舉兩得）。
2. 路 1 最小 bot：常駐 session＋聊天/移動，作為居民雛形；
   行為策略先寫死劇本，LLM 決策後接。
3. 路 3 第二 bot：雙人可見/聊天劇本，驗廣播與互動。
4. 路 2 NPC 居民：等拆解介面階段再推進一段、掛載面穩定
   後，以 shadow 模組加村莊嚮導 NPC，順便補 NPC 對話
   副作用覆蓋。
5. 真客戶端：有客戶端環境再另案，不擋上述任何一步。

未驗證清單：真客戶端一切、packet_crypt=true、NPC 主動
廣播說話的現成路徑、居民負載實測、真打怪命中/傷害數值、
他人聊天封包格式、商店/交易/組隊封包子集。
