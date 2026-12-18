package com.lineage.server.datatables.storage;

import com.lineage.server.datatables.*;

/**
 * RecordTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface RecordStorage {
	void recordFailureArmor(String pcName, String itemName, String armorName, int armorObjid, String protection, String note, String ip);
	void recordDeleItem(String pcName, String itemName, int itemCount, int itemObjid, String ip);
	void recorddiu(String pcName, String itemName, int itemCount, int itemObjid, String ip);
	void recordjian(String pcName, String itemName, int itemCount, int itemObjid, String ip);
	void recordeWarehouse(String pcName, String action, String warehouse, String itemName, int itemCount, int itemObjid, String ip);
	void recordeTrade(String pcName, String targeName, String itemName, int itemCount, int itemObjid, String ipA, String ipB);
}
