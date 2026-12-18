# 階段 H 網路邊界盤點與決策

盤點時點：master `54240cd`（tag `0.0.m`）。方法：全 repo grep import／呼叫點／啟動路徑，
對照 `docs/Game_Flow_Test_Plan.md` 的協定結論與 CI Smoke 流程測試（probe＋a-db→g-db-verify）。
本文件先行，實作發現定案錯誤時先修本文件再改 code。

## 結論先行

1. **Mina 是唯一活路徑**：啟動、codec、handler、送包全部走 Mina，CI Smoke 雙模式
   probe＋遊戲流程全串驗證的就是這條。
2. **netty 3 是死路徑且已壞**：啟動呼叫被註解、包外零參照、就算取消註解也送不出包
   （`ClientExecutor.toSender` 只寫 Mina `IoSession`，netty `Channel` 從未被寫入）。
   處置：整包移除（5 個類別＋`ClientExecutor` 內的 netty 欄位/方法＋Gradle 相依），
   分一步做、CI Build＋Smoke 雙模式把關。
3. **封包 codec 抽純介面**：鏈式 XOR／框格式／dummy 注入／packet_crypt 遮罩是純
   `byte[]` 邏輯，目前埋在 Mina encoder/decoder 裡且直接讀寫 `ClientExecutor` 計數器。
   抽 `com.lineage.network.PacketCodec` 介面＋`ChainedXorPacketCodec` 實作
   （不依賴 Mina/netty/`ClientExecutor`），Mina encoder/decoder 改委派，行為不變。
   未來換傳輸層（netty 4／Ktor CIO 等）只需重寫薄 adapter。
4. **Blowfish 不在線路上**：`echo.encryptions.Encryption` 只剩 `ClientExecutor._keys`
   欄位與 get/set（全 repo 無呼叫者）＋`EncryptionCoreTest`。本階段不動，留後續清理。

## Mina 實際使用範圍（活路徑）

相依：`org.apache.mina:mina-core:2.2.9`（`GameServer/build.gradle`）。
`org.apache.mina` import 共 6 檔 20 處，全部在 `com.lineage.mina` 包＋`ClientExecutor`。

| 類別 | 行數 | 角色 |
|---|---|---|
| `mina/MinaCoreFactory` | 41 | `NioSocketAcceptor`＋codec filter＋`ExecutorFilter`，bind port |
| `mina/LineageCodecFactory` | 25 | Mina `ProtocolCodecFactory`，持有單一 encoder/decoder 實例 |
| `mina/LineagePacketEncoder` | 201 | `ProtocolEncoder`：dummy 注入＋鏈式 XOR 加密＋uint16le 框 |
| `mina/LineagePacketDecoder` | 117 | `CumulativeProtocolDecoder`：拆框＋長度上限 1440＋packet_crypt 遮罩＋鏈式 XOR 解密 |
| `mina/LineageProtocolHandler` | 216 | `IoHandlerAdapter`：IP 檢查/限流、建 `ClientExecutor`、推 `S_ServerVersion`、分派 `toPacket` |
| `mina/CustomSafeConnectIP` | 55 | 安全 IP 名單（無 Mina 型別，純資料） |

啟動證據：`server/GameServer.java:471` 對 `Config.GAME_SERVER_PORT` 每個 port
`new MinaCoreFactory(key).run()`；緊接的 `// LineageServer.load();`（474 行）是註解。
送包證據：`ClientExecutor.toSender`（grep 共 46 處含定義）只寫 `_session.write(o)`，
Mina codec filter 攔截 `ServerBasePacket` 編碼。收包：handler `messageReceived`
把 decoder 產出的 `byte[]` 交 `client.toPacket` → `ClientUseOP.execute`。
包外參照：`GameServer`（MinaCoreFactory、CustomSafeConnectIP）、`L1GM`
（`LineageProtocolHandler.ipcounts.clear()`）、`L1ReloadIPCount`（CustomSafeConnectIP）、
`ClientExecutor`（`IoSession` 型別＋handler 參照，僅註解內使用 ipcounts）。

## netty 3 實際使用範圍（死路徑）

相依：`io.netty:netty:3.6.2.Final`（`GameServer/build.gradle:216`），
shadowJar 目前會把整個 netty 3 打進 fat jar。
`org.jboss.netty` import 共 6 檔 26 處：`com.lineage.netty` 包 5 檔＋`ClientExecutor`。

| 類別 | 行數 | 角色 |
|---|---|---|
| `netty/login/LineageServer` | 147 | `ServerBootstrap` 啟動、client 清單 |
| `netty/CodecFactory` | 30 | pipeline：decoder→encoder→handler |
| `netty/Decoder` | 131 | 拆框＋鏈式 XOR 解密（累積 buffer 放在 `ClientExecutor`） |
| `netty/Encoder` | 159 | dummy 注入＋鏈式 XOR 加密＋框 |
| `netty/ProtocolHandler` | 168 | 連線檢查、分派 `toPacket` |

死路徑證據（grep，master `54240cd`）：

- `com.lineage.netty` 的 import 只出現在 netty 包內部（ProtocolHandler→LineageServer、
  LineageServer→CodecFactory）；包外零 import。
- 唯一啟動點 `LineageServer.load()` 在 `GameServer.java:474` 被註解；
  另一處 `//LineageServer.close();` 在 `ClientUseOP.java:121` 也是註解。
- `ClientExecutor` 的 netty 成員只被 netty 包使用：`update(Channel)` 唯一呼叫者
  `LineageServer.connect`；`getBuffer()` 唯一呼叫者 `netty.Decoder`（8 處）；
  `getSocket()` 唯一呼叫者 `LineageServer`（2 處）；無參數建構子唯一呼叫者
  `LineageServer.connect`（`C_AutoLogin` 內的是註解死碼）。
- 就算取消註解也壞：`LineageServer.connect` 建無參數 `ClientExecutor`（`_session`
  為 null）後呼叫 `c.toSender(new S_ServerVersion())`，而 `toSender` 只寫 Mina
  session、無 session 時直接 `close()`；netty `Channel` 全程沒有任何 write。
  即 netty 路徑與現行 `ClientExecutor` 早已脫節，不是可切換的備援。
- 無反射／設定檔參照：`*.properties`、`*.xml`、workflow 內無 netty 類別名；
  `netty/` 與 `mina_core/` 根層 stub 目錄未被 `settings.gradle.kts` include
  （只 include `:GameServer`），`GameServer/libs/netty-3.6.2.Final.jar` 不參與建置。

與 Mina 版的行為差異（移除時不需保留）：dummy opcode 用
`S_OPCODE_WEATHER`（Mina 版為 51）、無 packet_crypt 遮罩、無 1440 長度上限、
累積 buffer 放在 `ClientExecutor` 而非 decoder、encoder 額外做 opcode 廣播 log。
鏈式 XOR 演算法本體兩邊相同（同一協定）。

## 封包 codec 現況（Mina 路徑，CI 已驗證）

- 框格式：uint16le 總長（含 2 byte 長度本身）＋payload；payload 由
  `ServerBasePacket.getBytes()` 補齊 8 的倍數（補 0）。
- 加密：鏈式 XOR，位移＝該方向累計 payload 位元組數
  （`ClientExecutor.packet_send_size`／`packet_size`，每包後累加 payload 長度）；
  encoder `encrypt` 與 decoder `decrypt` 互為反函數。Blowfish 未被呼叫。
- dummy 注入：特定 opcode（POISON/SHOWHTML/ATTRIBUTE/ITEMAMOUNT/26/
  CHANGEHEADING/MOVEOBJECT/CURSEBLIND/TRUETARGET/PINKNAME/SKILLBRAVE/SOUND）
  在 `packet_send_size % 256` 命中各自門檻時，先送 8 byte dummy（opcode 51）
  再送本包；dummy 同樣加密並累計位移。
- packet_crypt（`ConfigOther.packet_crypt`，出貨預設 false）：decoder 端長度
  2 byte 與 payload 先 XOR 固定表 `xorValue`（payload 用 `(i+2)%10`，表長 16
  但只用前 10——既有行為，抽介面時原樣保留不「修正」）。encoder 端無對應遮罩。
- 長度防護：decoder 擋 payload >1440 或 <=0（kick）、TCP 切段未滿 2 byte
  長度時等下一段（階段 F 修復）。

## 決策與步驟

### H-1 本文件（盤點與決策）

commit 後 CI Build（JDK 17/21）＋Smoke 雙模式綠再續。

### H-2 codec 抽介面（行為不變）

新包 `com.lineage.network`（傳輸層中立，不 import Mina/netty/`ClientExecutor`）：

```java
public interface PacketCodec {
    // 本包送出前是否需先送 dummy；需則回傳 dummy payload（8 byte），否則 null
    byte[] dummyPayloadBefore(int opcode, long sendOffset);
    // 就地加密 payload，回傳新的累計送出位移（sendOffset + payload.length）
    long encrypt(byte[] payload, long sendOffset);
    // 就地解密 payload，回傳新的累計接收位移（recvOffset + payload.length）
    long decrypt(byte[] payload, long recvOffset);
    // uint16le 總長前綴＋payload 的完整 wire frame
    byte[] frame(byte[] payload);
    // packet_crypt 長度 byte 解遮罩（index 0/1）
    int unmaskLengthByte(int b, int index);
    // packet_crypt payload 就地解遮罩
    void unmaskPayload(byte[] payload);
}
```

實作 `ChainedXorPacketCodec`：演算法自 Mina encoder/decoder 原樣搬移；
dummy opcode 門檻表用字面值＋註解對照 `OpcodesServer` 常數名
（避免 network→serverpackets→echo→mina 的包循環；opcode 是線路常數）。
Mina encoder/decoder 改持有 `PacketCodec` 委派，計數器仍存 `ClientExecutor`
（呼叫端把 offset 傳入、把回傳值寫回），其餘行為（kick、log、切段等待）不動。

驗證：新增 `PacketCodecTest`（main 式、無 DB/server，CI Build 直接執行）——
encrypt/decrypt 往返（多種 offset×長度含 8/16/24 邊界）、frame 長度、
dummy 門檻命中/未命中、packet_crypt 遮罩往返；外加 Smoke probe＋流程全串。

### H-3 netty 退場移除

一步移除（死路徑、無活參照，不需分段遷移）：

- 刪 `com.lineage.netty` 5 檔（635 行）。
- `ClientExecutor` 刪 netty 成員：`_csocket`、`buffer` 欄位、`update(Channel)`、
  `getBuffer()`、`getSocket()`、無參數建構子、3 個 netty import。
- 刪兩處註解死呼叫（`GameServer.java` 的 `//LineageServer.load();`、
  `ClientUseOP.java` 的 `//LineageServer.close();`）。
- `GameServer/build.gradle` 移除 `io.netty:netty:3.6.2.Final` 相依，
  shadowJar 不再打包 netty 3。
- 不動：`GameServer/libs/*.jar` 與根層 stub 目錄（不參與建置，屬歷史檔案，
  另案清理）；Blowfish `Encryption` 與 `_keys`（另案）。

驗證：CI Build（JDK 17/21）＋Smoke 雙模式 probe＋流程全串；
grep 確認 `org.jboss.netty`／`com.lineage.netty` 零殘留。

### H-4 PROGRESS 更新與 tag

`docs/PROGRESS.md` 記錄 H 階段 commit/run 對照，完成後 tag `0.0.n`。

## 未驗證／風險

- 真客戶端（同前階段，CI 驗的是 probe＋流程測試 client）。
- packet_crypt=true 的實機行為（出貨 false；介面保留遮罩邏輯並以單元測試
  往返驗證，但無真 client 對照）。
- dummy 注入門檻的 opcode 字面值與 `OpcodesServer` 未來改版的同步
  （註解已標對照名；改 opcode 表時需同步檢查）。
