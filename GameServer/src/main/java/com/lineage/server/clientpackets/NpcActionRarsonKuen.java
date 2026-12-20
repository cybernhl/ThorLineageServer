package com.lineage.server.clientpackets;

import com.lineage.server.model.L1Object;
import com.lineage.server.model.L1PcQuest;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * 治安團長 Rarson 與 Kuen handler（實體拆解第一百
 * 八十一輪自 C_NPCAction 主鏈抽出，主鏈 npcId 長尾
 * 收尾）：80099 A/D 40308x300 換 41315 並依
 * QUEST_GENERALHAMELOFRESENTMENT step 分流、B
 * step1+41325 換 40308x2000+41317、C step4+41326
 * 換 40308x30000；80101 letter step2 41317 換
 * 41318、holy mithril dust step3 消費 41315/41318/
 * 40494x30 給 41316（失敗 html 皆空字串怪癖
 * 保留）。逐字搬移，判定抽純函式 isRarsonKuenNpc/
 * rarsonFee/mithrilDustCount。主鏈單分支原位置
 * 分派、順序不變。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionRarsonKuen {

	private NpcActionRarsonKuen() {
	}

	/** 是否 Rarson/Kuen npcId。 */
	public static boolean isRarsonKuenNpc(final int npcId) {
		return (npcId == 80099) || (npcId == 80101);
	}

	/** Rarson A/D 所需 40308 數量。 */
	public static int rarsonFee() {
		return 300;
	}

	/** Kuen holy mithril dust 所需 40494 數量。 */
	public static int mithrilDustCount() {
		return 30;
	}

	public static void handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx) {
		// 治安團長
		if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 80099) {
			if (s.equalsIgnoreCase("A")) {
				if (pc.getInventory().checkItem(40308, rarsonFee())) {
					pc.getInventory().consumeItem(40308, rarsonFee());
					pc.getInventory().storeItem(41315, 1);
					pc.getQuest().set_step(
							L1PcQuest.QUEST_GENERALHAMELOFRESENTMENT, 1);
					ctx.htmlid = "rarson16";
				} else if (!pc.getInventory().checkItem(40308, rarsonFee())) {
					ctx.htmlid = "rarson7";
				}
			} else if (s.equalsIgnoreCase("B")) {
				if ((pc.getQuest().get_step(
						L1PcQuest.QUEST_GENERALHAMELOFRESENTMENT) == 1)
						&& (pc.getInventory().checkItem(41325, 1))) {
					pc.getInventory().consumeItem(41325, 1);
					pc.getInventory().storeItem(40308, 2000);
					pc.getInventory().storeItem(41317, 1);
					pc.getQuest().set_step(
							L1PcQuest.QUEST_GENERALHAMELOFRESENTMENT, 2);
					ctx.htmlid = "rarson9";
				} else {
					ctx.htmlid = "rarson10";
				}
			} else if (s.equalsIgnoreCase("C")) {
				if ((pc.getQuest().get_step(
						L1PcQuest.QUEST_GENERALHAMELOFRESENTMENT) == 4)
						&& (pc.getInventory().checkItem(41326, 1))) {
					pc.getInventory().storeItem(40308, 30000);
					pc.getInventory().consumeItem(41326, 1);
					ctx.htmlid = "rarson12";
					pc.getQuest().set_step(
							L1PcQuest.QUEST_GENERALHAMELOFRESENTMENT, 5);
				} else {
					ctx.htmlid = "rarson17";
				}
			} else if (s.equalsIgnoreCase("D")) {
				if ((pc.getQuest().get_step(
						L1PcQuest.QUEST_GENERALHAMELOFRESENTMENT) <= 1)
						|| (pc.getQuest().get_step(
								L1PcQuest.QUEST_GENERALHAMELOFRESENTMENT) == 5)) {
					if (pc.getInventory().checkItem(40308, rarsonFee())) {
						pc.getInventory().consumeItem(40308, rarsonFee());
						pc.getInventory().storeItem(41315, 1);
						pc.getQuest()
								.set_step(
										L1PcQuest.QUEST_GENERALHAMELOFRESENTMENT,
										1);
						ctx.htmlid = "rarson16";
					} else if (!pc.getInventory().checkItem(40308, rarsonFee())) {
						ctx.htmlid = "rarson7";
					}
				} else if ((pc.getQuest().get_step(
						L1PcQuest.QUEST_GENERALHAMELOFRESENTMENT) >= 2)
						&& (pc.getQuest().get_step(
								L1PcQuest.QUEST_GENERALHAMELOFRESENTMENT) <= 4)) {
					if (pc.getInventory().checkItem(40308, rarsonFee())) {
						pc.getInventory().consumeItem(40308, rarsonFee());
						pc.getInventory().storeItem(41315, 1);
						ctx.htmlid = "rarson16";
					} else if (!pc.getInventory().checkItem(40308, rarsonFee())) {
						ctx.htmlid = "rarson7";
					}
				}
			}
		}
		// 
		else if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 80101) {
			if (s.equalsIgnoreCase("request letter of kuen")) {
				if ((pc.getQuest().get_step(
						L1PcQuest.QUEST_GENERALHAMELOFRESENTMENT) == 2)
						&& (pc.getInventory().checkItem(41317, 1))) {
					pc.getInventory().consumeItem(41317, 1);
					pc.getInventory().storeItem(41318, 1);
					pc.getQuest().set_step(
							L1PcQuest.QUEST_GENERALHAMELOFRESENTMENT, 3);
					ctx.htmlid = "";
				} else {
					ctx.htmlid = "";
				}
			} else if (s.equalsIgnoreCase("request holy mithril dust")) {
				if ((pc.getQuest().get_step(
						L1PcQuest.QUEST_GENERALHAMELOFRESENTMENT) == 3)
						&& (pc.getInventory().checkItem(41315, 1))
						&& pc.getInventory().checkItem(40494, mithrilDustCount())
						&& pc.getInventory().checkItem(41318, 1)) {
					pc.getInventory().consumeItem(41315, 1);
					pc.getInventory().consumeItem(41318, 1);
					pc.getInventory().consumeItem(40494, mithrilDustCount());
					pc.getInventory().storeItem(41316, 1);
					pc.getQuest().set_step(
							L1PcQuest.QUEST_GENERALHAMELOFRESENTMENT, 4);
					ctx.htmlid = "";
				} else {
					ctx.htmlid = "";
				}
			}
		}
	}
}
