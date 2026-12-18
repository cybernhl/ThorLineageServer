package com.lineage.server.datatables.storage;

import com.lineage.server.templates.L1ShopItem;
import java.util.ArrayList;
import com.lineage.server.datatables.*;

/**
 * ShopCnTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface ShopCnStorage {
	void restshopCn();
	void load();
	ArrayList<L1ShopItem> get(final int npcId);
	L1ShopItem getTemp(final int npcId, final int id);
}
