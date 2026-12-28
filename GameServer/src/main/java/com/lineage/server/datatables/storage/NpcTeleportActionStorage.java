package com.lineage.server.datatables.storage;

import com.lineage.server.templates.L1TeleportAction;

/**
 * NpcTeleportActionTable 的資料存取介面（實體拆解第二百零八輪，
 * singleton 介面小步）：NpcTeleportActionTable 實作之，
 * get() 入口與回傳型別不變；兩個實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface NpcTeleportActionStorage {

	void load();

	L1TeleportAction get_loc(final int npcid, final String cmd);
}
