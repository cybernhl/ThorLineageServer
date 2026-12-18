package com.lineage.server.datatables.storage;

import com.lineage.server.model.L1Spawn;
import com.lineage.server.datatables.*;

/**
 * EventSpawnTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface EventSpawnStorage {
	void load();
	L1Spawn getTemplate(final int Id);
}
