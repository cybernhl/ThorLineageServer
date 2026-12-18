package com.lineage.server.datatables.storage;

import com.lineage.server.templates.L1SpawnTime;
import com.lineage.server.datatables.*;

/**
 * SpawnTimeTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface SpawnTimeStorage {
	L1SpawnTime get(final int id);
}
