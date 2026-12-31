package com.lineage.server.datatables.storage;

import com.lineage.server.model.Instance.L1PcInstance;
/**
 * MapLevelTable 的資料存取介面（實體拆解第二百二十三輪，
 * singleton 介面小步）：MapLevelTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface MapLevelStorage {

	void load();

	void get_level(final int mapid, final L1PcInstance pc);
}
