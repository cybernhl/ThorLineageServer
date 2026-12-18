package com.lineage.server.datatables.storage;

import com.lineage.server.templates.L1Inn;
import com.lineage.server.datatables.*;

/**
 * InnTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface InnStorage {
	void updateInn(L1Inn inn);
	L1Inn getTemplate(int npcid, int roomNumber);
}
