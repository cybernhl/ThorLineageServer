package com.lineage.server.datatables.storage;

import java.util.Map;
import com.lineage.server.datatables.CustomAttachStatTable;
/**
 * CustomAttachStatTable 的資料存取介面（實體拆解第二百四十輪，
 * singleton 介面小步）：CustomAttachStatTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface CustomAttachStatStorage {

	void load();
	Map<Integer, CustomAttachStatTable.CustomAttachStat> getWeaponDatas();
	Map<Integer, CustomAttachStatTable.CustomAttachStat> getArmorDatas();
}
