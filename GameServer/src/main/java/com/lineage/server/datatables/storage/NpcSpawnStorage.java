package com.lineage.server.datatables.storage;

import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.L1Spawn;
import com.lineage.server.templates.L1Npc;
import com.lineage.server.datatables.*;

/**
 * NpcSpawnTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface NpcSpawnStorage {
	void load();
	void storeSpawn(final L1PcInstance pc, final L1Npc npc);
	void storeSpawn2(final L1NpcInstance nnpc, final L1Npc npc);
	void updataNpc(int id, int x, int y, int h, int m);
	void updataEnd(int id, String pipei);
	void delete(final int npc_id);
	void deleteNpc(final int id);
	L1Spawn getTemplate(final int i);
	void deleteSize(int id);
	int getSize();
}
