package com.lineage.server.clientpackets;

import com.lineage.server.model.L1Object;
import com.lineage.server.model.L1PcQuest;
import com.lineage.server.model.L1Teleport;
import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * 海賊島任務 handler（實體拆解第一百六十九輪自
 * C_NPCAction 主鏈抽出）：71059 Rudian A/B、71060 Resta
 * A/B、71061 Cadmus A（40647x3）、71036 Kamyla
 * a/c/e/i/b/d/f（含 step 門檻傳送 482/483/484）、
 * 71089 Francu a 給 40644 逐字搬移。判定抽純函式
 * isPirateQuestNpc/cadmusMapCount/kamylaRequiredStep/
 * kamylaRoute。主鏈五分支合一分派、位置與順序不變。
 * Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionPirateQuest {

	private NpcActionPirateQuest() {
	}

	/** 是否屬本群 npcId。 */
	public static boolean isPirateQuestNpc(final int npcId) {
		return (npcId == 71059) || (npcId == 71060) || (npcId == 71061)
				|| (npcId == 71036) || (npcId == 71089);
	}

	/** Cadmus 地圖碎片需求數量。 */
	public static int cadmusMapCount() {
		return 3;
	}

	/** Kamyla 傳送 action 需求 QUEST_KAMYLA step：b=1、d=3、f=4、其他 -1。 */
	public static int kamylaRequiredStep(final String s) {
		if (s.equalsIgnoreCase("b")) {
			return 1;
		} else if (s.equalsIgnoreCase("d")) {
			return 3;
		} else if (s.equalsIgnoreCase("f")) {
			return 4;
		}
		return -1;
	}

	/** Kamyla action 分流：a=1、c=2、e=3、i=4、b=5、d=6、f=7、未知 0。 */
	public static int kamylaRoute(final String s) {
		if (s.equalsIgnoreCase("a")) {
			return 1;
		} else if (s.equalsIgnoreCase("c")) {
			return 2;
		} else if (s.equalsIgnoreCase("e")) {
			return 3;
		} else if (s.equalsIgnoreCase("i")) {
			return 4;
		} else if (s.equalsIgnoreCase("b")) {
			return 5;
		} else if (s.equalsIgnoreCase("d")) {
			return 6;
		} else if (s.equalsIgnoreCase("f")) {
			return 7;
		}
		return 0;
	}

	public static void handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx) {
		// (海賊島)
		if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71059) {
			// 賴受入
			if (s.equalsIgnoreCase("A")) {
				ctx.htmlid = "rudian6";
				final int[] item_ids = { 40700 };
				final int[] item_amounts = { 1 };
				for (int i = 0; i < item_ids.length; i++) {
					final L1ItemInstance item = pc.getInventory()
							.storeItem(item_ids[i], item_amounts[i]);
					pc.sendPackets(new S_ServerMessage(143,
							((L1NpcInstance) obj).getNpcTemplate()
									.get_name(), item.getItem().getNameId()));
				}
				pc.getQuest().set_step(L1PcQuest.QUEST_RUDIAN, 1);
			} else if (s.equalsIgnoreCase("B")) {
				if (pc.getInventory().checkItem(40710)) {
					ctx.htmlid = "rudian8";
					ctx.materials = new int[] { 40700, 40710 };
					ctx.counts = new int[] { 1, 1 };
					ctx.createitem = new int[] { 40647 };
					ctx.createcount = new int[] { 1 };
					pc.getQuest().set_step(L1PcQuest.QUEST_RUDIAN,
							L1PcQuest.QUEST_END);
				} else {
					ctx.htmlid = "rudian9";
				}
			}
		}
		// (海賊島)
		else if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71060) {
			// 仲間
			if (s.equalsIgnoreCase("A")) {
				if (pc.getQuest().get_step(L1PcQuest.QUEST_RUDIAN) == L1PcQuest.QUEST_END) {
					ctx.htmlid = "resta6";
				} else {
					ctx.htmlid = "resta4";
				}
			} else if (s.equalsIgnoreCase("B")) {
				ctx.htmlid = "resta10";
				pc.getQuest().set_step(L1PcQuest.QUEST_RESTA, 2);
			}
		}
		// (海賊島)
		else if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71061) {
			// 地圖組合
			if (s.equalsIgnoreCase("A")) {
				if (pc.getInventory().checkItem(40647, cadmusMapCount())) {
					ctx.htmlid = "cadmus6";
					pc.getInventory().consumeItem(40647, cadmusMapCount());
					pc.getQuest().set_step(L1PcQuest.QUEST_CADMUS, 2);
				} else {
					ctx.htmlid = "cadmus5";
					pc.getQuest().set_step(L1PcQuest.QUEST_CADMUS, 1);
				}
			}
		}
		// (海賊島)
		else if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71036) {
			if (s.equalsIgnoreCase("a")) {
				ctx.htmlid = "kamyla7";
				pc.getQuest().set_step(L1PcQuest.QUEST_KAMYLA, 1);
			} else if (s.equalsIgnoreCase("c")) {
				ctx.htmlid = "kamyla10";
				pc.getInventory().consumeItem(40644, 1);
				pc.getQuest().set_step(L1PcQuest.QUEST_KAMYLA, 3);
			} else if (s.equalsIgnoreCase("e")) {
				ctx.htmlid = "kamyla13";
				pc.getInventory().consumeItem(40630, 1);
				pc.getQuest().set_step(L1PcQuest.QUEST_KAMYLA, 4);
			} else if (s.equalsIgnoreCase("i")) {
				ctx.htmlid = "kamyla25";
			} else if (s.equalsIgnoreCase("b")) { // （迷宮）
				if (pc.getQuest().get_step(L1PcQuest.QUEST_KAMYLA) == kamylaRequiredStep(s)) {
					L1Teleport.teleport(pc, 32679, 32742, (short) 482, 5,
							true);
				}
			} else if (s.equalsIgnoreCase("d")) { // （閉牢）
				if (pc.getQuest().get_step(L1PcQuest.QUEST_KAMYLA) == kamylaRequiredStep(s)) {
					L1Teleport.teleport(pc, 32736, 32800, (short) 483, 5,
							true);
				}
			} else if (s.equalsIgnoreCase("f")) { // （地下牢）
				if (pc.getQuest().get_step(L1PcQuest.QUEST_KAMYLA) == kamylaRequiredStep(s)) {
					L1Teleport.teleport(pc, 32746, 32807, (short) 484, 5,
							true);
				}
			}
		}
		// (海賊島)
		else if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71089) {
			// 潔白證明
			if (s.equalsIgnoreCase("a")) {
				ctx.htmlid = "francu10";
				final int[] item_ids = { 40644 };
				final int[] item_amounts = { 1 };
				for (int i = 0; i < item_ids.length; i++) {
					final L1ItemInstance item = pc.getInventory()
							.storeItem(item_ids[i], item_amounts[i]);
					pc.sendPackets(new S_ServerMessage(143,
							((L1NpcInstance) obj).getNpcTemplate()
									.get_name(), item.getItem().getNameId()));
					pc.getQuest().set_step(L1PcQuest.QUEST_KAMYLA, 2);
				}
			}
		}
	}
}
