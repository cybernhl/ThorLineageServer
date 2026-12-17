# Reference Code 來源比對

日期：2026-12-18
對象：ThorLineageServer master `2d80c50`（shadow 改寫版）
方法：本 repo 指紋以 grep 實測；公開對照只讀公開 repo／論壇 log，不下載客戶端資源。
證據強度標記：**實證**＝本 repo 或公開來源可直接核對；**推測**＝多項指紋指向但無直接文件；**未知**＝目前證據不足。

## 結論摘要

- **實證**：這份 code 自我標示為 **1.82 版**核心（`Config.VER="182"`、`SRCVER="Lineage1.82"`，啟動 banner「2020仿正」），不是 3.80/3.81。
- **實證**：它與公開 L1J 系譜同源——類別命名（`L1PcInstance`、`C_Attack`、`S_ServerMessage` 等）、`clientpackets/serverpackets/datatables/templates/model.Instance` 結構、資料表名（`etcitem`、`characters`、`npc`、`accounts`）都與公開 L1J 一致；一處註記直接寫 `@author L1jJP,Dexc,Tom`。
- **推測（強）**：直接來源不是任何公開開源 repo，而是台灣／華語圈商業套端分支：package 被改成 `com.lineage.*`（公開 L1J 是 `l1j.server.*`）、有 HWID 機碼綁定、作者群 dexc／daien／Warrior（QQ 759347094）、少數檔案留有反編譯註記。這是「L1J 開源骨幹 → 華語商業核心（1.82 懷舊版）→ 本 repo shadow 改寫」的系譜。
- **未知**：確切的套端名稱與版本號、與論壇上「大叔版／天M版」「7.60C」核心的關係，需使用者本機 ref 才能定案。

## 一、本 repo 指紋（實測）

### 版本與自我標示

| 指紋 | 位置 | 內容 |
|---|---|---|
| 核心版本 | `com/lineage/config/Config.java:20,23` | `VER = "182"`、`SRCVER = "Lineage1.82"` |
| 啟動 banner | `com/lineage/server/GameServer.java:488` | 「2020仿正」 |
| 版本顯示 | `Server.java:152`、`command/executor/L1Who.java` | 「核心版本:182/Lineage1.82」 |
| 預設 DB 名 | `config/ConfigSQL.java` | `URL2_LOGIN`／`URL2` 預設 `l1jsrc`（L1J 血統痕跡） |
| Opcode 表頭 | `echo/OpcodesClient.java` | 「182服務器封包編組設置」、創建人 Warrior、2017-10-03、修改人 QQ:759347094、ver:21212 |

### 作者註記統計（`@author`，共約 1,300 處）

| 作者 | 次數 |
|---|---|
| dexc | 942 |
| daien（含 DaiEn） | 276 |
| loli（含 LoLi） | 28 |
| xiaoxiao | 12 |
| Dragon Li | 12 |
| 其他（admin、阿國、juonena、Tom、terry0412、kzk 等） | 各 ≤6 |

另有 `QQ:759347094` 修改註記散布於 echo、netty、clientpackets、datatables 與 `L1PcInstance`（防變檔／尋路等註解），以及一處 `@author L1jJP,Dexc,Tom`——直接點名上游 L1J-JP。

### 反編譯與商業保護痕跡

- Jad v1.5.8e2 註記 3 處、Procyon v0.5.36 註記 1 處（檔案數少，屬局部反編譯補回，不是整包反編譯）。
- `Server.main` 啟動即做 HWID 機碼綁定檢查（`custom.ServerHWID`），失敗印出 HWID 後停住——商業套端的授權保護特徵，公開開源版沒有。
- Allatori 混淆整合（submodule `allatori`／`allatori_annotations`）——出貨保護用途。

### 結構指紋

- Java 檔 1,978 個；最大 package：`server.serverpackets` 209、`data.item_etcitem` 117、`server.clientpackets` 101、`command.executor` 97、`data.npc.mob` 93、`server.datatables` 74、`server.templates` 71。
- `com.lineage.data.*`（item_etcitem／npc／quest／event 等，合計約 770 檔）是把道具、NPC、任務行為寫成 Java 類別的「腳本層」，公開 L1J 沒有這一層（公開版多以 DB 資料＋少數腳本驅動）——這是商業核心的自有擴充。
- `com.lineage.echo`（OpcodesClient、PacketHandlerExecutor、ClientUseOP、encryptions）＋ `com.lineage.netty`／`com.lineage.mina` 並存：網路層被換過不只一次（MINA 與 Netty 3 兩套痕跡都在，各 6 個檔案引用）。
- config 拆成 14 個 `Config*` 類別，對應 `./config/` 下 server／sql／rates／altsettings／charsettings／other／record／ipcheck 等 properties——公開 L1J 是單一 `Config`＋`server.properties`，拆分是後期分支特徵。
- SQL 字串萃取的資料表：`etcitem`(40)、`characters`(32)、`character_items`(30)、`npc`(29)、`accounts`(16)、`character_quests`、`clan_data`、`spawnlist`、`weapon`、`armor`、`polymorphs` 等與公開 L1J 同名；另有商業功能表：`character_vip`、`character_gambling`、`server_event`、`etcitem_box`、`character_pc_shop_data`、`william_lv_armor_weapon` 等，公開版沒有。
- 相依：c3p0、mina-core 2.2.9、netty 3.6.2.Final、mysql-connector-j 8.4.0（後三者版本是本 repo 現代化後的結果）；javolution 已無引用（0 檔），只剩根目錄空佔位資料夾。
- 註解日期分布 2010–2021，集中在 2012 與 2017–2020，與「2012 年起的華語核心、2020 年 1.82 仿正版」的時間線吻合。

## 二、公開 reference 清單

### A. 公開開源（可合法對照閱讀）

| 專案 | 說明 | 授權 | URL |
|---|---|---|---|
| l1j-en/classic | 英文版 L1J，對應美版最後客戶端（2009）與 3.63 分支；package `l1j.server.*` | GitHub 標示 GPL-2.0；其 wiki 寫 GPLv3，兩處不一致，引用時需再核對 | https://github.com/l1j-en ；檔案例：https://github.com/l1j-en/classic/blob/141d202c/src/l1j/server/server/model/item/L1ItemId.java |
| jiansoft/l1j-tw | 台版 3.80c，Java 8、MySQL 5.x，package `l1j.server.server.*`，`clientpackets/serverpackets/datatables/templates` 結構與本 repo 對應 | CLAUDE.md 標示 CCPL（Creative Commons Public License），Team 為 L1JTW 99nets | https://github.com/jiansoft/l1j-tw/blob/HEAD/CLAUDE.md |
| l1j-tw-99nets（Google Code 封存的 GitHub 轉儲） | 台版分支，含 3.50c 與 3.80c 兩代原始碼；類別如 `L1PetInstance extends L1NpcInstance`、`C_Drawal` 等可直接對照本 repo 同名類別 | 原 Google Code 專案頁標示 GPLv3（見下方起源史整理）；檔案內含 CCPL 授權頭，兩者並存需注意 | https://www.javatips.net/api/l1j-tw-99nets-master/L1J-TW_3.80c/src/l1j/server/server/model/L1PolyMorph.java ；3.50c 例：https://www.javatips.net/api/l1j-tw-99nets-master/L1J-TW_3.50c/src/l1j/server/server/model/Instance/L1PetInstance.java |
| L1J 系譜起源史整理 | l1j-jp 為上游骨幹，分支出 l1j-en（2008 更名）與 l1j-tw 系列；Google Code Archive 封存專案標示 GPLv3；3.80C/3.81C 為後期主流，1.82C 為懷舊四職分支 | 文章本身為整理文，非原始碼 | https://maclineage.com/articles/lineage-private-server-origin-history/ |
| 1.82C 版本定位 | 1.82C 對應 2002 年火龍窟前後純四職業時代，與本 repo banner「1.82 歷史懷舊版火窟版」互證 | 整理文 | https://maclineage.com/articles/lineage-private-server-381c-vs-270c-vs-182c-choice/ |

### B. 商業套端流出／論壇痕跡（不是開源，只作指紋對照）

| 痕跡 | 內容 | URL |
|---|---|---|
| lineage45 論壇 log（2022） | stack trace 出現 `com.lineage.server.model.Instance.L1DollInstance`、`com.lineage.echo.PacketHandler`、`com.lineage.echo.PacketHc`，脈絡為 3.80 config、「大叔版／天M版」懶人包 | https://lineage45.com/forum.php?mod=viewthread&tid=155450&extra=page%3D2%26filter%3Dtypeid%26typeid%3D101%26orderby%3Ddateline&ordertype=1&page=5 |
| lineage45 論壇 log（2020） | 「Lineage核心版本:7.60C VER-160128200」「Copyright (C) 2012-2020 by 天堂同好會 <line: lin168xp>」，stack trace 有 `com.lineage.Server.main`、`DatabaseFactoryLogin`、c3p0——與本 repo 入口與 DB 層同名 | https://lineage45.com/forum.php?mod=viewthread&tid=67637&extra=page%3D1%26filter%3Dreply%26orderby%3Dviews%26dateline%3D7948800&ordertype=1&page=133 |

注意：本 repo 目前的 echo 層是 `PacketHandlerExecutor`（抽象類），論壇 log 是 `PacketHandler`＋`PacketHc`——同系但不同代，顯示本 repo 的網路層在套端基礎上又被改過（或來自不同分支）。

## 三、比對表

| 面向 | 公開 L1J（l1j-en／l1j-tw） | 本 repo | 判斷 |
|---|---|---|---|
| package | `l1j.server.*`／`l1j.server.server.*` | `com.lineage.*` | 改 package 的分叉（實證） |
| 客戶端版本 | 美版 2009／3.63；台版 3.50c、3.80c | 1.82（banner 與 opcode 表互證） | 不同客戶端世代，opcode 不可直接對照 3.80（實證） |
| 類別命名 | `L1PcInstance`、`C_*`、`S_*`、`datatables/templates` | 完全相同命名法 | 同源（實證） |
| 資料表 | `etcitem`、`characters`、`npc`、`accounts`、`spawnlist` 等 | 同名＋商業擴充表（vip、gambling、event、pc_shop） | 同源＋商業擴充（實證） |
| 腳本層 | DB 資料驅動為主 | `com.lineage.data.*` 約 770 個行為類別 | 商業核心自有（推測強） |
| 授權保護 | 無 | HWID 機碼綁定＋Allatori 混淆 | 商業套端特徵（實證） |
| config | 單一 Config＋server.properties | 14 個 Config*＋多個 properties | 後期分支拆分（實證） |
| 網路層 | l1j-en 現為 Netty 4；l1j-tw 為 thread-per-client | MINA＋Netty 3 痕跡並存，echo 自有 opcode 表 | 多次換層（推測） |
| 作者 | 各社群 | dexc／daien／Warrior(QQ)／loli，註記 L1jJP | 華語圈維護群（實證） |

## 四、結論與未知數

**結論（推測強，多項實證支撐）**：ThorLineageServer 的 reference 是華語圈商業 1.82 懷舊核心，系譜為 L1J-JP 開源骨幹 → 台灣分支（l1j-tw 一系）→ 商業套端改 package 為 `com.lineage.*`、加入 data 腳本層、VIP／賭博／活動等商業功能、HWID 綁定與混淆 → 2020 年「仿正 1.82 火窟版」→ 使用者 shadow 改寫（Gradle 化、dependency 替換、shim）。

**未知數**：

1. 套端的確切名稱／販售版本號，以及與「天堂同好會 7.60C」「大叔版／天M版」的先後關係。
2. `com.lineage.data.*` 腳本層與商業功能表是否為該套端原創，或另有上游。
3. opcode 表（ver:21212）與 1.82 客戶端的實際對應完整度——Python 連線測試通過不等於客戶端能進遊戲。
4. 授權狀態：上游開源部分（GPL／CCPL）與商業部分混雜，本 repo 對外公開前應先釐清，至少保留本文件標示來源。

**定案需要的使用者 ref 資訊**（任一即可大幅推進）：ref 的原始目錄結構與檔名清單、ref 的啟動 banner／版本字串、ref 是否含 `com.lineage.data` 與 HWID 檢查、ref 的 config 檔清單與 DB schema 表名清單。不需要上傳原碼本身，清單與字串就夠比對。

## 五、對後續改寫的意義

- **可對照公開版的部分**：`server.model`、`templates`、`datatables` 的基本形狀、`C_*/S_*` 封包類別命名與基本欄位，可拿 l1j-tw 3.80c／l1j-en 當行為參考，但 opcode 數值與封包欄位順序屬 1.82 世代，**不可**直接抄 3.80 的值。
- **獨有商業邏輯、需小心保留**：`com.lineage.data.*` 腳本層、VIP／賭博／活動／個人商店等商業功能、HWID 綁定、echo opcode 表。這些沒有公開對照，改寫時只能以現有 code 為規格，逐步改、逐步驗證。
- **授權提醒**：若日後要公開本 repo 或其中的改寫成果，應先處理上游 GPL／CCPL 授權頭保留與商業部分切割問題；本文件即為來源標示的第一步。
