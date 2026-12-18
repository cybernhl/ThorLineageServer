package com.lineage.server.datatables.storage;

import com.lineage.server.model.shop.L1Shop;
import com.lineage.server.datatables.*;

/**
 * ShopTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface ShopStorage {
	void restshop();
	void load();
	int getPrice(final int key);
	L1Shop get(final int npcId);
}
