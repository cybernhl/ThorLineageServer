package com.lineage.server.clientpackets;

import com.lineage.server.datatables.lock.TownReading;
import com.lineage.server.model.L1Object;
import com.lineage.server.model.L1TownLocation;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.item.L1ItemId;
import com.lineage.server.serverpackets.S_ServerMessage;
import com.lineage.server.templates.L1Town;

/**
 * 村莊管理人 set/clear/ask handler（實體拆解第一百
 * 六十五輪自 C_NPCAction 主鏈抽出）：set 住民登錄
 * （town 1–10、homeTown -1 訊息 759、他村訊息 758、
 * level<10 訊息 757、費用 level^2*10 金幣、貢獻歸零
 * save）、clear 取消登錄（town>0、他村訊息 756、
 * homeTown 設 -1）、ask 村長（owner/noowner）逐字
 * 搬移，obj 非 NPC 時不動作怪癖保留。判定抽純函式
 * isTownAction/isValidTownId/registerCost。主鏈三分支
 * 合一分派、位置與順序不變。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionTownMaster {

	private NpcActionTownMaster() {
	}

	/** 是否村莊管理人 action。 */
	public static boolean isTownAction(final String s) {
		return s.equalsIgnoreCase("set") || s.equalsIgnoreCase("clear")
				|| s.equalsIgnoreCase("ask");
	}

	/** set/ask 有效 town 範圍 1–10。 */
	public static boolean isValidTownId(final int townId) {
		return (townId >= 1) && (townId <= 10);
	}

	/** 住民登錄費用 level^2*10。 */
	public static int registerCost(final int level) {
		return level * level * 10;
	}

	/** 住民登錄等級門檻 10。 */
	public static boolean canRegisterLevel(final int level) {
		return level >= 10;
	}

	public static void handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx) throws Exception {
		if (s.equalsIgnoreCase("set")) {
			if (obj instanceof L1NpcInstance) {
				final int npcid = ((L1NpcInstance) obj).getNpcTemplate()
						.get_npcId();
				final int town_id = L1TownLocation.getTownIdByNpcid(npcid);
				if (isValidTownId(town_id)) {
					if (pc.getHomeTownId() == -1) {
						pc.sendPackets(new S_ServerMessage(759));
						ctx.htmlid = "";
					} else if (pc.getHomeTownId() > 0) {
						if (pc.getHomeTownId() != town_id) {
							final L1Town town = TownReading.get()
									.getTownTable(pc.getHomeTownId());
							if (town != null) {
								pc.sendPackets(new S_ServerMessage(758,
										town.get_name()));
							}
							ctx.htmlid = "";
						} else {
							ctx.htmlid = "";
						}
					} else if (pc.getHomeTownId() == 0) {
						if (!canRegisterLevel(pc.getLevel())) {
							pc.sendPackets(new S_ServerMessage(757));
							ctx.htmlid = "";
						} else {
							final int cost = registerCost(pc.getLevel());
							if (pc.getInventory().consumeItem(L1ItemId.ADENA,
									cost)) {
								pc.setHomeTownId(town_id);
								pc.setContribution(0);
								pc.save();
							} else {
								pc.sendPackets(new S_ServerMessage(337, "$4"));
							}
							ctx.htmlid = "";
						}
					}
				}
			}
		} else if (s.equalsIgnoreCase("clear")) {
			if (obj instanceof L1NpcInstance) {
				final int npcid = ((L1NpcInstance) obj).getNpcTemplate()
						.get_npcId();
				final int town_id = L1TownLocation.getTownIdByNpcid(npcid);
				if (town_id > 0) {
					if (pc.getHomeTownId() > 0) {
						if (pc.getHomeTownId() == town_id) {
							pc.setHomeTownId(-1);
							pc.setContribution(0);
							pc.save();
						} else {
							pc.sendPackets(new S_ServerMessage(756));
						}
					}
					ctx.htmlid = "";
				}
			}
		} else if (s.equalsIgnoreCase("ask")) {
			if (obj instanceof L1NpcInstance) {
				final int npcid = ((L1NpcInstance) obj).getNpcTemplate()
						.get_npcId();
				final int town_id = L1TownLocation.getTownIdByNpcid(npcid);
				if (isValidTownId(town_id)) {
					final L1Town town = TownReading.get()
							.getTownTable(town_id);
					final String leader = town.get_leader_name();
					if ((leader != null) && (leader.length() != 0)) {
						ctx.htmlid = "owner";
						ctx.htmldata = new String[] { leader };
					} else {
						ctx.htmlid = "noowner";
					}
				}
			}
		}
	}
}
