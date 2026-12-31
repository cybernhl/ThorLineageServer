package com.lineage.server.datatables.storage;

import com.lineage.server.templates.L1ArmorSets;
/**
 * ArmorSetTable 的資料存取介面（實體拆解第二百二十五輪，
 * singleton 介面小步）：ArmorSetTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface ArmorSetStorage {

	void load();

	L1ArmorSets[] getAllList();
}
