package com.lineage.server.datatables.storage;

import com.lineage.server.datatables.*;

/**
 * DropItemTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface DropItemStorage {
	void load();
	double getDropRate(final int itemId);
	double getDropAmount(final int itemId);
}
