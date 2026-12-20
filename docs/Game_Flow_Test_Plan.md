# 遊戲流程測試計畫（階段 F）

目的：把「HWID → DB 載入 → 連線 → 登入 → 創建人物 → 進遊戲」這條當初卡很久的路，
做成一整串可重跑的 test case，任一階壞掉時 CI 紅燈並指出卡在哪一階，
而不是只知道 server 有沒有起來。連線層的精簡版是階段 E 的 `ConnectionProbe`（tag `0.0.f`）；
本文件是完整流程串的協定盤點與計畫，實作在
`GameServer/src/test/java/com/lineage/flow/GameFlowTest.java`（封包流程）與
`tools/flow_db_check.py`（DB 筆數／孤兒參照／測試帳號 seed／事後驗證），
由 CI Smoke（mysql／sqlite 雙模式）在 server listening 後依序執行。

## 協定盤點

### 線路格式與加密

- 傳輸：Mina（`com.lineage.mina`），game port 2060。
  `LineageProtocolHandler.sessionOpened` 建 `ClientExecutor` 後主動推 `S_ServerVersion`。
- 框格式：`uint16le 總長（含 2 byte 長度本身） + payload`；
  payload 由 `ServerBasePacket.getBytes()` 補零到 8 的倍數，client 端比照補齊。
  decoder 拒絕 payload 長度 ≤0 或 >1440 並 kick。
- 加密：鏈式 XOR，key 為該方向累計 payload 位元組數（`ClientExecutor.packet_size`／
  `packet_send_size`，每連線從 0 起）。client 加密＝`LineagePacketEncoder.encrypt`、
  client 解密＝`LineagePacketDecoder.decrypt`，兩者互為反函數（已以模擬往返驗證）。
  **不是 Blowfish**：`echo.encryptions.Encryption`（Blowfish）在 Mina 路徑從未被呼叫，
  只有 `ClientExecutor._keys` 欄位留著。
- `ConfigOther.packet_crypt`（出貨設定 false）開啟時 decoder 另疊一張固定 XOR 表，
  且 encoder 沒有對應處理；測試假設 false，開啟時初始封包檢查會直接失敗、不會假過。
- encoder 有 dummy 封包注入：特定 opcode（毒素／HTML／屬性／物品數量／面向／移動／
  盲咒／真目標／粉名／勇敢／音效）且 `packet_send_size % 256` 命中特定值時，
  先送一包 8 byte 的 opcode 51。流程測試以「收集到目標 opcode 為止」讀取，
  不假設下一包就是預期回應（創角時 HP/MP 更新包也會插在中間，實測 op 13／77）。
- 連線數保護：同 IP 10 秒內連線計數 ≥5 會被關閉（`CustomSafeConnectIP` 白名單除外）。
  CI 每個 leg 只開 probe 1 條＋flow 1 條連線，刻意壓在門檻下。
- 字串編碼：`Config.CLIENT_LANGUAGE=3` → BIG5，`readS/writeS` 以 NUL 結尾。
  測試帳號／人物名用 ASCII，不受編碼影響。

### 封包分派

- client → server：`ClientExecutor.toPacket` → `ClientUseOP.execute`，
  以 `data[0] & 0xff` switch 到 `server/clientpackets/C_*.java`（共 101 個類別）。
- 注意：`OpcodesClient` 有一批負值 opcode（如 `C_OPCODE_CLIENTVERSION=-12`、
  `C_OPCODE_AUTO=-68`），switch 的是遮罩後的 0–255，**負值 case 永遠不會命中**，
  這些 handler（`C_ServerVersion`、`C_AutoLogin` 等）目前是死路；
  登入主流程的 opcode 都是正值，不受影響。是否修正留待後續階段，本串不碰。
- server → client：`server/serverpackets/S_*.java`（共 209 個類別），
  opcode 表在 `OpcodesServer`；同值重用存在（如 S_OPCODE_CHARLIST=4 與 TELEPORT=4、
  S_CreateDice 重用 OWNCHARSTATUS2=72、S_CharCreateStatus 重用 LOGINRESULT=2），
  判讀必須看流程上下文，不能只看 opcode。

### 登入／創角／進遊戲流程（handler 層）

| 步驟 | client 送 | server handler | server 回 | DB 前置／副作用 |
|---|---|---|---|---|
| 連線 | （TCP connect） | `LineageProtocolHandler.sessionOpened` | `S_ServerVersion` op0，wire 34 | IpTable 黑名單檢查；DataTables 已載入完才 listening |
| 登入 | `C_AuthLogin` op1：帳號 S、密碼 S | 帳號 ≤12、密碼 ≤13 且字元集檢查；`AccountReading.getAccount` 查 DB；查無且 `AutoCreateAccounts=true` 則建帳號；密碼比對；重複登入檢查 | `S_LoginResult` op2 reason 0=OK（失敗：8 查無／10 密碼錯／22 使用中）；OK 後 `News=true` 送 `S_CommonNews` op56，否則直接進人物列表 | accounts 需有測試帳號（CI 以 seed 建立，不用營運帳號、不依賴 auto-create）；`updateLastActive` 寫 accounts |
| 人物列表 | `C_CommonClick` op51（公告確認） | `C_CommonClick`：先清到期刪除人物，再查 characters | `S_CharAmount` op3（已創數／上限），有角色時每隻一包 `S_CharPacks` op4（名字、職業、性別、HP/MP、AC、等級、六圍） | characters 以 account_name 查；已創數在登入時由 DB 計數 |
| 進創角畫面 | `C_NewCharWin` op67：職業 C（0 王族 1 騎士 2 妖精 3 法師 4 黑妖） | `C_NewCharWin` | `S_CreateDice` op72：六圍（職業基礎＋隨機分配，總和 75） | 無 |
| 創建人物 | `C_CreateChar` op112：名字 S、職業 C、性別 C、六圍各 C | 名稱合法性／重名（`CharObjidTable`）／槽位上限／六圍下限與總和=75 檢查；`initNewChar`：IdFactory 取 objid、出生地 (32714,32877,map69)、HP/MP、存 DB、給新手道具、登記 CharObjid | `S_CharCreateStatus` op2 reason 2=OK（6 重名／9 名稱不合法／21 數量或屬性錯誤）；`S_NewCharPacket` op5（名字、職業、性別、HP/MP、AC、等級、六圍）；中間可能插 HP/MP 更新 op13／77 | characters INSERT、character_items 新手道具 INSERT；**回應先於 DB 寫入送出，寫入失敗 client 仍看到 OK**，所以必須另驗 DB 列與人物列表，不能只看回應 |
| 進遊戲 | `C_LoginToServer` op5：人物名 S | `L1PcInstance.load` 由 DB 載人物並核對帳號；登記 World、載道具／書籤／技能／buff、座標回村判斷 | `S_EnterGame` op7 byte 3、`S_Exp` op81、道具 `S_AddItem`、書籤、`S_OwnCharStatus` op12、`S_MapID` op40、`S_OwnCharPack` op11、SPMR、天氣、王冠、公告訊息等多包 | characters／character_items／技能／書籤等表可讀；`updateOnlineStatus`、`pc.save()` 寫回 characters |

## 測試串設計

分階串鏈，前階失敗後階跳過，報告指出卡住階段；每階一行
`FLOW-RESULT stage=<階> status=PASS|FAIL|EXPECTED-FAIL|SKIP ...`，
CI 轉成 `SMOKE-FLOW-*` annotation，失敗紅燈。

| 階 | 內容 | 預期（mysql） | 預期（sqlite） |
|---|---|---|---|
| a-init | server log：載入行數（基準 104）、掉落載入 549、ERROR 行 0；DB：etcitem 2548／weapon 167／armor 402／droplist 4724／npc_list 1483／spawnlist 8316 筆數，孤兒參照 droplist.itemId 131、droplist.mobId 6 為已知孤兒（明確列出、容忍），其餘孤兒檢查為 0 | PASS | PASS |
| b-connect | 初始封包 wire 34／opcode 0／版本 dword（同 probe） | PASS | PASS |
| c-login | seed 測試帳號 `flowtest01` 登入 → LoginResult OK → 公告（若有）→ CommonClick → CharAmount 已創 0 | PASS | PASS |
| d-create | NewCharWin 擲骰總和 75 → CreateChar `FlowHero`（騎士、六圍 17/13/15/9/12/9=75）→ CharCreateStatus OK＋NewCharPacket 名字／職業核對 | PASS | PASS |
| e-list | CommonClick → CharAmount 已創 1＋CharPacks 含 FlowHero | PASS | PASS（B3-1 方言清理後） |
| f-enter | LoginToServer FlowHero → 收到 EnterGame op7，續收集至 OwnCharStatus op12／MapID op40／OwnCharPack op11，統計封包數與 opcode 集合 | PASS | PASS |
| g-chat | C_Chat op19 type 0 一般頻道送 `FlowChatPing` → 自己收到 S_Chat op19 echo `FlowHero: FlowChatPing`（第一百一十七輪新增，進遊戲後操作首階；移動/戰鬥見 h-move/i-attack） | PASS | PASS |
| h-move | C_MoveChar 一步 → desync 第二包逼 S_OwnCharPack 權威座標核對 | PASS | PASS |
| i-attack | C_Attack 不存在 targetId 空擊 → S_ChangeHeading 朝東(2)＋S_AttackPacketPc target 0（第一百五十一輪新增；只證攻擊分派/面向，不證命中/傷害） | PASS | PASS |
| g-db-verify | DB 事後驗證：accounts 有 flowtest01、characters 有 FlowHero 且 account_name 正確、character_items 有該人物新手道具 ≥1 | PASS | PASS |

測試帳號／人物只建在 CI 臨時 DB（mysql service／sqlite 轉換檔），不 commit 任何營運資料；
帳密是寫死在測試碼的假帳號（`flowtest01`／`flowpass01`），不是真帳密。
本機重跑需全新 DB，否則重名／已創數會讓 c／d 階預期不符。

## 已知缺口（不硬湊假測試）

1. **SQLite 寫入方言（已於 B3-1 修復）**：創角與新手道具原走 MySQL 的
   `INSERT INTO ... SET ...`，SQLite 直接 syntax error，sqlite leg 曾標記
   e-list EXPECTED-FAIL、f-enter SKIP。B3-1 把全部寫入方言
   （`INSERT ... SET` 50 處、`SYSDATE()` 14 處、單數 `VALUE` 8 處）改為
   MySQL／SQLite 通用標準 SQL，兩 leg 皆預期全串 PASS，任一階失敗即紅燈。
   評估與定案見 `docs/Architecture_Assessment.md`。
2. **負值 client opcode 死路**（見上）：`C_ServerVersion`／自動登入等無法經分派到達，
   本串不測、不修。
3. **packet_crypt=true 未測**：出貨設定 false；開啟時 decoder 的 XOR 表與 encoder 不對稱，
   需另案確認真客戶端行為。
4. **真客戶端未測**：本串是協定層模擬 client；真客戶端的版本握手細節、
   創角畫面互動、進遊戲後操作僅 g-chat 驗一般頻道聊天 echo，
   移動已由 h-move 覆蓋；戰鬥僅 i-attack 空擊，命中/傷害未覆蓋。
5. **decoder 未擋長度切段（本串抓到、已修）**：`LineagePacketDecoder.doDecode`
   直接讀 2 byte 長度，TCP 把長度切成 1+1 segment 時 `BufferUnderflowException`
   經 `exceptionCaught` 關閉連線，表現為流程中隨機斷線（CI 前幾輪 mysql 分別卡
   f-enter／d-create、sqlite 卡 e-list 形式不一）。修法：decoder 加
   `remaining() < 2` 回傳 false 等下一段（進 overlay 讓 CI runtime 吃到），
   測試 client 改整框單次 write。真客戶端同樣可能切段，此修對正式連線亦有效。
6. bundle fat jar 與 repo source 有細部差異（例：帳號 auto-create 寫入失敗時
   bundle 仍回登入 OK，source 的 `AccountTable.create` 會回 null）；
   本串測的是 CI 實際跑的 bundle＋overlay runtime，seed 帳號避開 auto-create 差異。

## 戰鬥階 oracle 評估（第一百五十一輪）

- 空擊 oracle（已實作 i-attack）：`C_Attack` op23（targetId D、x H、y H）
  帶不存在 targetId 走空擊分支，確定性回 `S_ChangeHeading` op28
  （id＋heading）與 `S_AttackPacketPc` op35（attacker id、target 0），
  朝東一格 heading 必為 2。證攻擊分派、面向計算、廣播到自己；
  不證命中、傷害、受傷。
- 真打怪 oracle 尚不可行（不硬做假綠）：出生點 (32714,32877,map69)
  附近確定性可打目標不在 repo 資料內（spawn 在 CI bundle DB），
  NPC pack 與 OwnCharPack 共用 opcode 11 且欄位佈局不同、目前只解析
  自己名字定位；命中含隨機、加速檢查間隔、怪 AI 移動/仇恨，
  一級人物傷害/受傷數值皆非確定。硬湊「送攻擊沒斷線」會是假綠。
- 下一步前置：先解析 NPC pack 取得可見 NPC id/座標（或 seed 一隻
  確定位置的怪進 CI DB），再以多次攻擊收集 S_AttackPacketPc
  damage byte 與目標 HP 變化作統計 oracle，並處理攻擊間隔。
