package com.lineage.server.datatables.storage;

import com.lineage.server.model.L1Spawn;
import com.lineage.server.templates.L1QuestMobSpawn;
import java.util.ArrayList;
import com.lineage.server.datatables.*;

/**
 * QuesttSpawnTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface QuesttSpawnStorage {
	void load();
	L1Spawn getTemplate(final int id);
	ArrayList<L1QuestMobSpawn> getMobSpawn(final int questid);
}
