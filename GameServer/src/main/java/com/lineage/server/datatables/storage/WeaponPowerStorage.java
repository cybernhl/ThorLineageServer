package com.lineage.server.datatables.storage;

import com.lineage.server.datatables.*;

/**
 * WeaponPowerTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface WeaponPowerStorage {
	void load();
	int[] getTemplate(final int weaponId);
}
