# L1PcInstance facade 化評估（實體拆解第一百一十一輪，文件輪）

日期：2026-12-20。範圍：只評估、不動 code。
現況：L1PcInstance 6,909 行、71 個 Pc 零件（第一至
七十一輪抽出），小狀態/參照組基本抽完。本輪掃描剩餘
欄位，判斷 facade 化（參照端改小介面）是否可開始。

## 剩餘欄位分類（掃描結果）

1. 連線/執行緒參照（不可抽成值零件）：
   `_out`、`_netConnection`（ClientExecutor）、
   `_hardin`（副本執行緒）、`_speed`
   （AcceleratorChecker）、`_showGm`（虛擬 GM）、
   `_pcMove`（protected NpcMoveExecutor）。
2. 核心身分/背包參照：`_classFeature`、`_classId`、
   `_type`、`_exp`、`_accountName`、`_inventory`、
   `_dwarf`、`_dwarfForElf`、`_weapon`、`_other`、
   `_otherList`、`_lastAttackObj`。
3. public 欄位（外部介面面，抽出即改介面）：
   `_originalHpr`、`_originalMpr`、`_oldTime`，
   及 package-private 組（lvup/deathchance 等，
   第六十八輪起比照跳過）。
4. 內部類別狀態：Death 的 `_lastAttacker`/`pinkName`。

## 結論

- 狀態零件階段對 L1PcInstance 已到邊際：剩餘多為
  連線/背包/身分參照，抽成零件只是搬參照、無邊界
  收益，且 `_inventory` 等 final 參照與建構順序耦合。
- facade 化真正的工作在參照端：呼叫端以 L1PcInstance
  型別傳遞（fan-in 極高），改小介面需逐呼叫群切換，
  風險不在本類別而在數百個呼叫點；且 Smoke 流程只
  覆蓋登入/建角/進遊戲，行為回歸覆蓋不足以支撐
  大面積介面切換。
- 建議順序（下一批候選，非本批授權範圍）：
  1. 先補流程測試覆蓋（移動/聊天/戰鬥）再動介面。
  2. 介面切換以唯讀小介面先行（如身分/座標/背包
     查詢），一群呼叫點一輪、CI 雙綠才下一群。
  3. public 欄位先加 accessor 並遷移呼叫端，最後
     才收欄位（兩階段，避免一次改介面）。
  4. 連線參照（_out/_netConnection）與封包出口
     介面化，與 C_NPCAction handler 抽取共用
     封包紀錄測試縫。
- Kotlin 轉換仍排在 Java 拆解/介面階段穩定之後
  （2026-12-19 定案不變）。

## 未驗證

- 呼叫點精確數量與分群未逐一盤點（本輪為欄位層
  掃描）；介面分群估計需下一批先做呼叫端掃描輪。
- 真客戶端、進遊戲後操作仍未驗證。
