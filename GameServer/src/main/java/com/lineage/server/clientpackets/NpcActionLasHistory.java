package com.lineage.server.clientpackets;

import com.lineage.server.model.L1Object;
import com.lineage.server.model.L1Teleport;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * 拉斯塔巴德歷史書與真冥王 handler（實體拆解
 * 第一百七十六輪自 C_NPCAction 主鏈抽出）：71119
 * 歷史書 1-8 章 41019-41026 換全集 41027、71170
 * 全集換武器手冊 40965、71168 持 41028 傳送至
 * 32648,32921,535 並消費。逐字搬移，判定抽純函式
 * isLasHistoryNpc/historyChapterItem/completeBookItem/
 * weaponManualItem/dantesKeyItem。主鏈單分支原
 * 位置分派、順序不變。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionLasHistory {

	private NpcActionLasHistory() {
	}

	/** 是否歷史書/真冥王 npcId。 */
	public static boolean isLasHistoryNpc(final int npcId) {
		return (npcId == 71119) || (npcId == 71170)
				|| (npcId == 71168);
	}

	/** 歷史書第 chapter 章 itemId：1-8→41019-41026，其他 -1。 */
	public static int historyChapterItem(final int chapter) {
		if ((chapter < 1) || (chapter > 8)) {
			return -1;
		}
		return 41018 + chapter;
	}

	/** 歷史書全集 itemId。 */
	public static int completeBookItem() {
		return 41027;
	}

	/** 拉斯塔巴德武器手冊 itemId。 */
	public static int weaponManualItem() {
		return 40965;
	}

	/** 真冥王傳送所需 itemId。 */
	public static int dantesKeyItem() {
		return 41028;
	}

	public static void handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx) {
		// 
		if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71119) {
			// 「歷史書1章8章全部渡」
			if (s.equalsIgnoreCase("request las history book")) {
				ctx.materials = new int[] { historyChapterItem(1), historyChapterItem(2),
						historyChapterItem(3), historyChapterItem(4), historyChapterItem(5),
						historyChapterItem(6), historyChapterItem(7),
						historyChapterItem(8) };
				ctx.counts = new int[] { 1, 1, 1, 1, 1, 1, 1, 1 };
				ctx.createitem = new int[] { completeBookItem() };
				ctx.createcount = new int[] { 1 };
				ctx.htmlid = "";
			}
		}
		// 長老隨行員
		else if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71170) {
			// 「歷史書渡」
			if (s.equalsIgnoreCase("request las weapon manual")) {
				ctx.materials = new int[] { completeBookItem() };
				ctx.counts = new int[] { 1 };
				ctx.createitem = new int[] { weaponManualItem() };
				ctx.createcount = new int[] { 1 };
				ctx.htmlid = "";
			}
		}
		// 真冥王 
		else if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71168) {
			// 「異界魔物場所送」
			if (s.equalsIgnoreCase("a")) {
				if (pc.getInventory().checkItem(dantesKeyItem(), 1)) {
					L1Teleport.teleport(pc, 32648, 32921, (short) 535, 6,
							true);
					pc.getInventory().consumeItem(dantesKeyItem(), 1);
				}
			}
		}
	}
}
