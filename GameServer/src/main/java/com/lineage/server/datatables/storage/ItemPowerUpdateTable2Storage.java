package com.lineage.server.datatables.storage;

import com.lineage.server.templates.L1ItemPowerUpdate;
import java.util.Map;
import com.lineage.server.datatables.*;

/**
 * ItemPowerUpdateTable2 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface ItemPowerUpdateTable2Storage {
	void load();
	Map<Integer, L1ItemPowerUpdate> get_type_id(final int itemid);
	L1ItemPowerUpdate get(final int key);
	Map<Integer, L1ItemPowerUpdate> map();
}
