package com.lineage.server.datatables.storage;

import com.lineage.server.model.Instance.L1PcInstance;

/**
 * BeginnerTable 的資料存取介面（實體拆解第二百零九輪，
 * singleton 介面小步）：BeginnerTable 實作之，get()
 * 入口與回傳型別不變；兩個實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface BeginnerStorage {

	void load();

	void giveItem(final L1PcInstance pc);
}
