package com.lineage.server.datatables.storage;

/**
 * ItemTeleportTable 的資料存取介面（實體拆解第二百一十九輪，
 * singleton 介面小步）：ItemTeleportTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface ItemTeleportStorage {

	void load();

	int[] getLoc(final int item_id);
}
