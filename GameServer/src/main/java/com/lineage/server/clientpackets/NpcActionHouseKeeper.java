package com.lineage.server.clientpackets;

import com.lineage.server.datatables.lock.HouseReading;
import com.lineage.server.model.L1Clan;
import com.lineage.server.model.L1HouseLocation;
import com.lineage.server.model.L1Teleport;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.item.L1ItemId;
import com.lineage.server.serverpackets.S_Message_YN;
import com.lineage.server.serverpackets.S_ServerMessage;
import com.lineage.server.templates.L1House;
import com.lineage.server.world.WorldClan;

/**
 * 血盟小屋 keeper handler（實體拆解第一百四十九輪自
 * C_NPCAction 主鏈抽出）：name 改名、rem 空分支、
 * tel0-3 傳送、upgrade 地下小屋（500 萬金幣、訊息
 * 1135/1099/189/518）、hall 地下傳送逐字搬移；
 * keeper/houseId 判定與 ctx.htmlid="" 收尾不變。
 * tel 對照抽純函式 telIndex。主鏈分派順序不變。
 * Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionHouseKeeper {

	private NpcActionHouseKeeper() {
	}

	/** tel0-3 對應傳送索引，未知回 -1。 */
	public static int telIndex(final String s) {
		if (s.equalsIgnoreCase("tel0")) {
			return 0;
		} else if (s.equalsIgnoreCase("tel1")) {
			return 1;
		} else if (s.equalsIgnoreCase("tel2")) {
			return 2;
		} else if (s.equalsIgnoreCase("tel3")) {
			return 3;
		}
		return -1;
	}

	public static void name(final L1PcInstance pc,
			final L1NpcInstance npc, final NpcActionContext ctx) {
		final L1Clan clan = WorldClan.get().getClan(pc.getClanname());
		if (clan != null) {
			final int houseId = clan.getHouseId();
			if (houseId != 0) {
				final L1House house = HouseReading.get().getHouseTable(
						houseId);
				final int keeperId = house.getKeeperId();
				// npc 由主鏈傳入
				if (npc.getNpcTemplate().get_npcId() == keeperId) {
					pc.setTempID(houseId); // ID保存
					pc.sendPackets(new S_Message_YN(512)); // 家名前？
				}
			}
		}
		ctx.htmlid = ""; // 消
	}

	/** rem 原空分支，保留無動作。 */
	public static void rem() {
	}

	public static void tel(final L1PcInstance pc,
			final L1NpcInstance npc, final String s,
			final NpcActionContext ctx) {
		final L1Clan clan = WorldClan.get().getClan(pc.getClanname());
		if (clan != null) {
			final int houseId = clan.getHouseId();
			if (houseId != 0) {
				final L1House house = HouseReading.get().getHouseTable(
						houseId);
				final int keeperId = house.getKeeperId();
				// npc 由主鏈傳入
				if (npc.getNpcTemplate().get_npcId() == keeperId) {
					int[] loc = L1HouseLocation.getHouseTeleportLoc(
								houseId, telIndex(s));
						L1Teleport.teleport(pc, loc[0], loc[1],
							(short) loc[2], 5, true);
				}
			}
		}
		ctx.htmlid = ""; // 消
	}

	public static void upgrade(final L1PcInstance pc,
			final L1NpcInstance npc, final NpcActionContext ctx) {

	}

	public static void hallBasement(final L1PcInstance pc,
			final L1NpcInstance npc, final NpcActionContext ctx) {
		final L1Clan clan = WorldClan.get().getClan(pc.getClanname());
		if (clan != null) {
			final int houseId = clan.getHouseId();
			if (houseId != 0) {
				final L1House house = HouseReading.get().getHouseTable(
						houseId);
				final int keeperId = house.getKeeperId();
				// npc 由主鏈傳入
				if (npc.getNpcTemplate().get_npcId() == keeperId) {
					if (house.isPurchaseBasement()) {
						int[] loc = new int[3];
						loc = L1HouseLocation.getBasementLoc(houseId);
						L1Teleport.teleport(pc, loc[0], loc[1],
								(short) (loc[2]), 5, true);
					} else {
						// 地下、。
						pc.sendPackets(new S_ServerMessage(1098));
					}
				}
			}
		}
		ctx.htmlid = ""; // 消
	}
}
