package com.lineage.server.clientpackets;

import com.lineage.config.ConfigRate;
import com.lineage.server.model.L1Teleport;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * 巴洛古會面 npcId 群 handler（實體拆解第一百六十一輪自
 * C_NPCAction 主鏈抽出）：80055 雅希護身符、80056 血晶
 * （karma<=-10000000 才換、恆關窗）、80063 次元之扉
 * （40921 才傳送 603、否則 gpass02）、80064 靈魂水晶
 * 獻祭（a/b/c 1/10/100 個、karma +100/+1000/+10000*
 * RATE_KARMA、訊息 1078）與 d 通行證檢查傳送 602
 * 逐字搬移。參數表抽純函式 crystalParams/passItems。
 * 主鏈四分支合一分派、位置與順序不變。
 * Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionBarlogMeet {

	private NpcActionBarlogMeet() {
	}

	/** 是否屬本群 npcId。 */
	public static boolean isBarlogNpc(final int npcId) {
		return (npcId == 80055) || (npcId == 80056) || (npcId == 80063)
				|| (npcId == 80064);
	}

	/** 獻祭選項 {個數, karma 單位, html 編號}；未知全 0。 */
	public static int[] crystalParams(final String s) {
		if (s.equalsIgnoreCase("a")) {
			return new int[] { 1, 100, 7 };
		} else if (s.equalsIgnoreCase("b")) {
			return new int[] { 10, 1000, 8 };
		} else if (s.equalsIgnoreCase("c")) {
			return new int[] { 100, 10000, 9 };
		}
		return new int[] { 0, 0, 0 };
	}

	/** d 選項通行證/印章/支配者檢查清單（40909–40921）。 */
	public static int[] passItems() {
		return new int[] { 40909, 40910, 40911, 40912, 40913, 40914,
				40915, 40916, 40917, 40918, 40919, 40920, 40921 };
	}

	public static void handle(final L1PcInstance pc,
			final L1NpcInstance npc, final String s,
			final NpcActionContext ctx) {
		final int npcId = npc.getNpcTemplate().get_npcId();
		if (npcId == 80055) {
			ctx.htmlid = NpcActionKarmaAccessory.getYaheeAmulet(pc, npc,
					s);
		} else if (npcId == 80056) {
			if (pc.getKarma() <= -10000000) {
				NpcActionKarmaCrystal.getBloodCrystalByKarma(pc, npc, s);
			}
			ctx.htmlid = "";
		} else if (npcId == 80063) {
			if (s.equalsIgnoreCase("a")) {
				if (pc.getInventory().checkItem(40921)) {
					L1Teleport.teleport(pc, 32674, 32832, (short) 603, 2,
							true);
				} else {
					ctx.htmlid = "gpass02";
				}
			}
		} else if (npcId == 80064) {
			if (s.equalsIgnoreCase("1")) {
				ctx.htmlid = "meet005";
			} else if (s.equalsIgnoreCase("2")) {
				if (pc.getInventory().checkItem(40678)) {
					ctx.htmlid = "meet006";
				} else {
					ctx.htmlid = "meet010";
				}
			} else if (crystalParams(s)[0] != 0) {
				final int[] params = crystalParams(s);
				if (pc.getInventory().consumeItem(40678, params[0])) {
					pc.addKarma((int) (params[1]
							* ConfigRate.RATE_KARMA));
					pc.sendPackets(new S_ServerMessage(1078));
					ctx.htmlid = "meet00" + params[2];
				} else {
					ctx.htmlid = "meet004";
				}
			} else if (s.equalsIgnoreCase("d")) {
				boolean hasPass = false;
				for (final int itemId : passItems()) {
					if (pc.getInventory().checkItem(itemId)) {
						hasPass = true;
						break;
					}
				}
				if (hasPass) {
					ctx.htmlid = "";
				} else {
					L1Teleport.teleport(pc, 32674, 32832, (short) 602, 2,
							true);
				}
			}
		}
	}
}
