package com.lineage.server.datatables.storage;

import com.lineage.server.model.L1Object;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.npc.action.L1NpcAction;

/**
 * NpcActionTable 的資料存取介面（實體拆解第一百九十九輪，
 * singleton 介面小步）：NpcActionTable 實作之，load()／
 * getInstance() 靜態入口與回傳型別不變；兩個 get
 * overload 與既有公開方法簽名逐字一致。
 */
public interface NpcActionStorage {

	L1NpcAction get(final String actionName, final L1PcInstance pc,
			final L1Object obj);

	L1NpcAction get(final L1PcInstance pc, final L1Object obj);
}
