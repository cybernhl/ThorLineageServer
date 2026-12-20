package com.lineage.server.clientpackets;

import com.lineage.config.ConfigRate;
import com.lineage.server.model.L1Teleport;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * karma 會面 npcId 群 handler（實體拆解第一百五十九輪自
 * C_NPCAction 主鏈抽出）：71078/71080 teleportURL、
 * 80048 關窗、80049 背叛（karma<=-10000000 才 setKarma
 * 1000000、訊息 1078）、80050 血晶欠片獻祭（a/b/c
 * 1/10/100 個、karma -100/-1000/-10000*RATE_KARMA、
 * 訊息 1079）與 d 傳送逐字搬移。參數表抽純函式
 * teleportHtml/crystalParams。主鏈五分支合一分派、
 * 位置與順序不變。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionKarmaMeet {

	private NpcActionKarmaMeet() {
	}

	/** 是否屬本群 npcId。 */
	public static boolean isMeetNpc(final int npcId) {
		return (npcId == 71078) || (npcId == 71080) || (npcId == 80048)
				|| (npcId == 80049) || (npcId == 80050);
	}

	/** teleportURL 對應 htmlid；非本群回 null。 */
	public static String teleportHtml(final int npcId) {
		if (npcId == 71078) {
			return "usender2";
		} else if (npcId == 71080) {
			return "amisoo2";
		}
		return null;
	}

	/** 背叛門檻：karma <= -10000000（含等號）。 */
	public static boolean canBetray(final int karma) {
		return karma <= -10000000;
	}

	/** 獻祭選項 {個數, karma 單位, html 編號}；未知全 0。 */
	public static int[] crystalParams(final String s) {
		if (s.equalsIgnoreCase("a")) {
			return new int[] { 1, -100, 107 };
		} else if (s.equalsIgnoreCase("b")) {
			return new int[] { 10, -1000, 108 };
		} else if (s.equalsIgnoreCase("c")) {
			return new int[] { 100, -10000, 109 };
		}
		return new int[] { 0, 0, 0 };
	}

	public static void handle(final L1PcInstance pc,
			final L1NpcInstance npc, final String s,
			final NpcActionContext ctx) {
		final int npcId = npc.getNpcTemplate().get_npcId();
		if ((npcId == 71078) || (npcId == 71080)) {
			if (s.equalsIgnoreCase("teleportURL")) {
				ctx.htmlid = teleportHtml(npcId);
			}
		} else if (npcId == 80048) {
			if (s.equalsIgnoreCase("2")) {
				ctx.htmlid = ""; // ウィンドウを消す
			}
		} else if (npcId == 80049) {
			if (s.equalsIgnoreCase("1")) {
				if (canBetray(pc.getKarma())) {
					pc.setKarma(1000000);
					pc.sendPackets(new S_ServerMessage(1078));
					ctx.htmlid = "betray13";
				}
			}
		} else if (npcId == 80050) {
			if (s.equalsIgnoreCase("1")) {
				ctx.htmlid = "meet105";
			} else if (s.equalsIgnoreCase("2")) {
				if (pc.getInventory().checkItem(40718)) {
					ctx.htmlid = "meet106";
				} else {
					ctx.htmlid = "meet110";
				}
			} else if (crystalParams(s)[0] != 0) {
				final int[] params = crystalParams(s);
				if (pc.getInventory().consumeItem(40718, params[0])) {
					pc.addKarma((int) (params[1]
							* ConfigRate.RATE_KARMA));
					pc.sendPackets(new S_ServerMessage(1079));
					ctx.htmlid = "meet" + params[2];
				} else {
					ctx.htmlid = "meet104";
				}
			} else if (s.equalsIgnoreCase("d")) {
				if (pc.getInventory().checkItem(40615)
						|| pc.getInventory().checkItem(40616)) {
					ctx.htmlid = "";
				} else {
					L1Teleport.teleport(pc, 32683, 32895, (short) 608, 5,
							true);
				}
			}
		}
	}
}
