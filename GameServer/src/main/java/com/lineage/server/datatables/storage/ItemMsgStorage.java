package com.lineage.server.datatables.storage;

/**
 * ItemMsgTable 的資料存取介面（實體拆解第二百一十四輪，
 * singleton 介面小步）：ItemMsgTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface ItemMsgStorage {

	void load();

	boolean contains(final int item_id);
}
