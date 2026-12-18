package com.lineage.server.datatables.storage;

import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.templates.L1Box;
import java.util.ArrayList;
import com.lineage.server.datatables.*;

/**
 * ItemBoxTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface ItemBoxStorage {
	void load();
	void load_box();
	ArrayList<L1Box> get(final L1PcInstance pc, final L1ItemInstance tgitem);
	void get_all(final L1PcInstance pc, final L1ItemInstance tgitem);
	boolean is_key(final int tgid, final int keyid);
	void get_key(final L1PcInstance pc, final L1ItemInstance tgitem, final int keyid);
	void set_box(final int box_item_id, final int get_item_id, final String name, final int randomint, final int random, final int min_count, final int max_count);
	void set_boxs(final int box_item_id, final int get_item_id, final String name, final int count);
}
