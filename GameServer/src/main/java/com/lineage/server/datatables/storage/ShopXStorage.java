package com.lineage.server.datatables.storage;

import java.util.Map;
import com.lineage.server.datatables.*;

/**
 * ShopXTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface ShopXStorage {
	void load();
	String getTemplate(final int itemid);
	Map<Integer, String> getList();
	int size();
}
