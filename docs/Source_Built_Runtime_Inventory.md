# 階段 G：原始碼編譯 runtime 盤點

目標：CI Smoke 改跑原始碼編譯出的完整 jar（shadowJar），淘汰
bundle fat jar + overlay 補丁類別機制。bundle 只繼續提供資料
（runtime Config/Data/maps + 182_user.sql），不進 repo。

## bundle fat jar 盤點（2026-12-19 本機量測）

bundle `runtime/GameServer.jar`（約 60MB）：

- entries 26,143，`.class` 23,925，top-level 類別 13,469。
- 其中 1,955 個 top-level 類別有對應 source（`GameServer/src/main/java`
  共 1,998 個 `.java`，差額為同檔多類與 source-only 新類）。
- 非 source 的 11,514 個幾乎全是第三方相依，最大宗：
  `com/sun` 2,604、`io/netty` 1,409、`kotlin/reflect` 1,043、
  `io/ktor` 831、`ch/qos` 599、`org/jboss` 543、`javafx/scene` 508、
  `org/apache` 494、`kotlinx/coroutines` 378、`com/mchange` 281、
  `com/alibaba` 188、`com/mysql` 186、`androidx/room` 115、
  `org/sqlite` 57、`org/slf4j` 36、`javolution` 約 80。
  即舊實驗（Kotlin/Ktor/Room/JavaFX）整包打進 fat jar，
  source 並未 import 這些（grep 確認無 androidx.room / io.ktor /
  kotlin / javolution / com.typesafe 參照）。
- `com.lineage` 非 source 類別僅 6 個，逐項判斷：
  - `Crazymeteorshowertime`、`L1NullMap`、`L1ShopBuyOrder`、
    `L1ShopSellOrder`：同檔 package-private 類，source 內存在，
    只是檔名不同，編譯產物自然包含。
  - `com/lineage/room/SqlToRoomImporter`、
    `server/datatables/room/AccountRoomTable`：Room 實驗殘留，
    source 無任何參照，不補、不需要。
- Manifest：`Main-Class: com.lineage.Server`、`Multi-Release: true`。

結論：source 是完整的，不缺類別；缺的是把正確相依打成
可啟動 fat jar 的 shadowJar 設定。

## source 實際相依（import 掃描）

- `org.apache.commons.logging`（942 檔）：由既有 `jcl-over-slf4j`
  提供，不需 commons-logging 本體。
- Mina、netty 3（`org.jboss.netty`）、c3p0、MySQL Connector/J、
  sqlite-jdbc、OSHI、SLF4J/Logback、JNA：build.gradle 已宣告
  implementation，shadowJar 會打包。
- `javax.servlet` compileOnly：source 無參照，不進 runtime。
- fastjson / javafx.util.Pair / me.aodamiao.pool：source 內 shim，
  隨 source 編譯。
- 資源：`src/main/resources/logback.xml` 一個，shadowJar 會包含。
  其餘 config/maps/data 由 bundle runtime 目錄提供（資料不進 repo）。

## HWID / patch jar 處理

- source 的 `Server.main` 直接呼叫 `custom.ServerHWID`。
- CI patch jar（secret）含舊版 `com/lineage/Server.class` +
  `custom/LicenseChecker` 等類別；舊 Server 以舊 descriptor
  呼叫 `DatabaseFactory.get()`，與 source 版（回傳 `Database`
  介面）binary-incompatible，不能覆蓋 source 的 Server。
- 做法：`LicenseChecker` 介面、`HwidLicenseChecker`（原行為）、
  `LicenseCheckers` 工廠抽進 source；dev 放行實作仍只在
  patch jar，工廠以反射載入（repo 內無放行邏輯）。
  Smoke classpath 順序改為 source jar 在前、patch jar 在後，
  patch 只提供 DevLicenseChecker，舊 Server.class 被遮蔽。

## 步驟

1. shadowJar 設定（manifest Main-Class、mergeServiceFiles、
   簽名檔排除）＋ Build workflow 加跑 shadowJar 驗證產出。
2. LicenseChecker 抽進 source，Server 改走介面（預設行為不變）。
3. Smoke 改跑 source-built shadowJar，移除 overlay 步驟；
   雙模式 + probe + 流程全串驗證。
