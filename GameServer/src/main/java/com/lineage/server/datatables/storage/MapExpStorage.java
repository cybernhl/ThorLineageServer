package com.lineage.server.datatables.storage;

/**
 * MapExpTable 的資料存取介面（實體拆解第二百二十四輪，
 * singleton 介面小步）：MapExpTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface MapExpStorage {

	void load();

	boolean get_level(final int mapid, final int level);

	Double get_exp(final int mapid);
}
