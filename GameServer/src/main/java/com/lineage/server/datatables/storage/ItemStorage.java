package com.lineage.server.datatables.storage;

import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.templates.L1Item;
/**
 * ItemTable 的資料存取介面（實體拆解第二百三十九輪，
 * singleton 介面小步）：ItemTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface ItemStorage {

	void load();
	void se_mode();
	L1Item getTemplate(final int id);
	L1Item getTemplate(final String nameid);
	L1ItemInstance createItem(final int itemId);
	int findItemIdByName(final String name);
	int findItemIdByNameWithoutSpace(final String name);
}
