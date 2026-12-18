package com.lineage.server.datatables.storage;

import com.lineage.server.model.L1UbPattern;
import com.lineage.server.model.L1UbSpawn;
import com.lineage.server.datatables.*;

/**
 * UBSpawnTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface UBSpawnStorage {
	void load();
	L1UbSpawn getSpawn(final int spawnId);
	int getMaxPattern(final int ubId);
	L1UbPattern getPattern(final int ubId, final int patternNumer);
}
