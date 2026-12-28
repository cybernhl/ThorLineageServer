package com.lineage.server.datatables.storage;

/**
 * ResolventTable 的資料存取介面（實體拆解第二百一十五輪，
 * singleton 介面小步）：ResolventTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface ResolventStorage {

	void load();

	int getCrystalCount(final int itemId);
}
