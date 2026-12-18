package com.lineage.server.datatables.storage;

import com.lineage.server.datatables.*;

/**
 * SceneryTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface SceneryStorage {
	void load();
	String get_sceneryHtml(final int objid);
	void storeScenery(final String note, final int gfxid, final int locx, final int locy , final int heading, final int mapid, final String html);
}
