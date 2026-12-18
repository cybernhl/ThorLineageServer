package com.lineage.server.datatables.storage;

import com.lineage.server.templates.L1Fishing;
import com.lineage.server.datatables.*;

/**
 * FishingTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface FishingStorage {
	void load();
	L1Fishing get_item();
}
