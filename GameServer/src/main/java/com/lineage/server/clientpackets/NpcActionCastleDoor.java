package com.lineage.server.clientpackets;

import com.lineage.server.datatables.DoorSpawnTable;
import com.lineage.server.datatables.lock.HouseReading;
import com.lineage.server.model.L1Clan;
import com.lineage.server.model.Instance.L1DoorInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.templates.L1House;
import com.lineage.server.world.WorldClan;

/**
 * 血盟小屋門 handler（實體拆解第一百三十二輪自
 * C_NPCAction 抽出，城堡門/柵欄主題組第一組）：
 * 盟主血盟有小屋且對話 NPC 為該小屋 keeper 時，
 * 開/關 keeper 名下至多四扇門。主鏈分派位置不變，
 * 只換呼叫目標；open/close 判定抽純函式 doorAction
 * 供特徵測試鎖定（大小寫不敏感、其他字串無動作、
 * s 為 null 仍 NPE、第五扇起的門被忽略、未用
 * doorId=0 區域變數等怪癖逐字保留）。Smoke 不覆蓋
 * NPC 對話。
 */
public final class NpcActionCastleDoor {

	private NpcActionCastleDoor() {
	}

	/** 開門判定：open 回 1、close 回 -1、其他回 0。 */
	public static int doorAction(final String s) {
		if (s.equalsIgnoreCase("open")) {
			return 1;
		}
		if (s.equalsIgnoreCase("close")) {
			return -1;
		}
		return 0;
	}

	public static void openCloseDoor(final L1PcInstance pc, final L1NpcInstance npc,
			final String s) {
		final int doorId = 0;
		final L1Clan clan = WorldClan.get().getClan(pc.getClanname());
		if (clan != null) {
			final int houseId = clan.getHouseId();
			if (houseId != 0) {
				final L1House house = HouseReading.get().getHouseTable(houseId);
				final int keeperId = house.getKeeperId();
				if (npc.getNpcTemplate().get_npcId() == keeperId) {
					L1DoorInstance door1 = null;
					L1DoorInstance door2 = null;
					L1DoorInstance door3 = null;
					L1DoorInstance door4 = null;
					for (final L1DoorInstance door : DoorSpawnTable.get()
							.getDoorList()) {
						if (door.getKeeperId() == keeperId) {
							if (door1 == null) {
								door1 = door;
								continue;
							}
							if (door2 == null) {
								door2 = door;
								continue;
							}
							if (door3 == null) {
								door3 = door;
								continue;
							}
							if (door4 == null) {
								door4 = door;
								break;
							}
						}
					}
					if (door1 != null) {
						if (doorAction(s) > 0) {
							door1.open();
						} else if (doorAction(s) < 0) {
							door1.close();
						}
					}
					if (door2 != null) {
						if (doorAction(s) > 0) {
							door2.open();
						} else if (doorAction(s) < 0) {
							door2.close();
						}
					}
					if (door3 != null) {
						if (doorAction(s) > 0) {
							door3.open();
						} else if (doorAction(s) < 0) {
							door3.close();
						}
					}
					if (door4 != null) {
						if (doorAction(s) > 0) {
							door4.open();
						} else if (doorAction(s) < 0) {
							door4.close();
						}
					}
				}
			}
		}
	}
}
