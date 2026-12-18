package com.lineage.server.datatables.storage;

import com.lineage.server.model.L1NpcTalkData;
import com.lineage.server.datatables.*;

/**
 * NPCTalkDataTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface NPCTalkDataStorage {
	void load();
	L1NpcTalkData getTemplate(final int i);
}
