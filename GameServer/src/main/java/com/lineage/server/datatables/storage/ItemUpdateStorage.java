package com.lineage.server.datatables.storage;

import com.lineage.server.templates.L1ItemUpdate;
import java.util.ArrayList;
import java.util.Map;
import com.lineage.server.datatables.*;

/**
 * ItemUpdateTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface ItemUpdateStorage {
	void load();
	ArrayList<L1ItemUpdate> get(final int key);
	Map<Integer, ArrayList<L1ItemUpdate>> map();
}
