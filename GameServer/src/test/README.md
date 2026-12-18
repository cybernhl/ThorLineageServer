# 手動測試／模擬工具

這些類別從 ref 前次改寫版搬回（階段 C），都是 `main` 手動測試，不是 JUnit 單元測試。
CI 會編譯全部（`compileTestJava`），並實際執行不需外部環境的 `EncryptionCoreTest`。
其餘需要 DB 或運行中的 server，屬手動整合測試，不在 CI 執行。

| 類別 | 用途 | 執行條件 |
|---|---|---|
| `EncryptionCoreTest` | Blowfish 加解密往返 + Base64 | 無，CI 直接跑：`./gradlew :GameServer:runEncryptionCoreTest` |
| `ClientSimulation` | 模擬客戶端連線 port 2060 送測試封包 | server 或 `QuickServer` 先啟動 |
| `QuickServer` | 最小模擬 server（驗 DB 連線後開 2060） | `config/sql.properties` 對齊可用 DB |
| `AccountLifecycleTest` | 帳號建立／更新／改密碼持久化 | DB 已匯入 schema，設定同上 |
| `DataMappingStabilityTest` | mapids／weapon 欄位型態映射 | DB 同上 |
| `DatabaseConcurrencyTest` | c3p0 連線池 20 執行緒併發壓力 | DB 同上 |
| `flow.ConnectionProbe` | 連線 probe：初始封包 S_ServerVersion 驗證＋加密往返（C_NewCharWin／C_AuthLogin 拒絕路徑），不建帳號、不碰 DB | server 已啟動監聽 2060；CI Smoke 雙模式皆跑，失敗紅燈 |
| `flow.LineageProtocol` | Mina 線路協定 client 端 codec（長度前綴＋累計位移鏈式 XOR，非 Blowfish），probe 與流程測試串共用 | 無（純 codec） |
| `flow.GameFlowTest` | 遊戲流程測試串：初始化 log→連線→登入→創角→人物列表→進遊戲，分階報告卡住階段（計畫見 `docs/Game_Flow_Test_Plan.md`） | server 已啟動＋`tools/flow_db_check.py init` seed 測試帳號；CI Smoke 雙模式皆跑（sqlite 預期卡 e-list，人物持久化方言缺口） |

手動執行方式（在 runtime 目錄、設定對齊後）：

```sh
./gradlew :GameServer:compileTestJava
java -cp GameServer/build/classes/java/test:GameServer/build/classes/java/main:<相依 jar> com.lineage.<類別名>
```

未搬回的 ref 測試類：`EncryptionSystemTest`（sun.misc BASE64Encoder 已於階段 A 移除，
由 `EncryptionCoreTest` 取代）、`DbExplorerTest`／`ServerSimulation`／`SqlTest`
（DB 探索重複功能，SqlTest 還寫死 root 空密碼）。
