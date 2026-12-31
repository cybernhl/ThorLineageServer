package com.lineage.server.datatables.storage;

import java.util.Map;
import com.lineage.server.datatables.CustomSpecialStatTable;
/**
 * CustomSpecialStatTable 的資料存取介面（實體拆解第二百四十一輪，
 * singleton 介面小步）：CustomSpecialStatTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface CustomSpecialStatStorage {

	void load();
	Map<Integer, CustomSpecialStatTable.CustomAttachStat> getSpecialDatas();
}
