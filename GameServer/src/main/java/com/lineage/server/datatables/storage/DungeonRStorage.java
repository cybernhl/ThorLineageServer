package com.lineage.server.datatables.storage;

import com.lineage.server.model.Instance.L1PcInstance;

/**
 * DungeonRTable 的資料存取介面（實體拆解第二百一十二輪，
 * singleton 介面小步）：DungeonRTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface DungeonRStorage {

	void load();

	boolean dg(final int locX, final int locY, final int mapId, final L1PcInstance pc);
}
