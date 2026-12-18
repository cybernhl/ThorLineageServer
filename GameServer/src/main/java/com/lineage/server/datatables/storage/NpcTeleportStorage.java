package com.lineage.server.datatables.storage;

import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.templates.L1TeleportLoc;
import java.util.HashMap;
import java.util.Map;
import com.lineage.server.datatables.*;

/**
 * NpcTeleportTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface NpcTeleportStorage {
	void load();
	Map<String, HashMap<Integer, L1TeleportLoc>> get_locs();
	Integer isPartyMap(final int mapid);
	Map<Integer, Integer> partyMaps();
	boolean isTimeMap(final int mapid);
	Map<Integer, Integer> timeMaps();
	HashMap<Integer, L1TeleportLoc> get_teles(final String orderid);
	L1TeleportLoc get_loc(final String orderid, final int id);
	boolean get_teleport(final L1PcInstance pc, final String orderid, final int npcid);
	void set(String orderid, int locx, int locy, int mapid, int price, String npcids);
}
