package com.lineage.server.datatables.storage;

import com.lineage.server.model.L1PolyMorph;
/**
 * PolyTable 的資料存取介面（實體拆解第二百二十二輪，
 * singleton 介面小步）：PolyTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface PolyStorage {

	void load();

	L1PolyMorph getTemplate(final String name);

	L1PolyMorph getTemplate(final int polyId);
}
