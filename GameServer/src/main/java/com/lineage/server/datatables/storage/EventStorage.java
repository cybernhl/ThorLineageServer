package com.lineage.server.datatables.storage;

import java.util.Map;
import com.lineage.server.templates.L1Event;
/**
 * EventTable 的資料存取介面（實體拆解第二百三十輪，
 * singleton 介面小步）：EventTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface EventStorage {

	void load();

	L1Event getTemplate(final int id);

	Map<Integer, L1Event> getList();

	int size();
}
