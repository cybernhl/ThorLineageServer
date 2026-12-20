package com.lineage.server.clientpackets;

import com.lineage.server.model.L1Object;
import com.lineage.server.model.L1Teleport;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * Tebe 沙漠石像鬼與 Osiris 祭壇守門 handler（實體
 * 拆解第一百八十輪自 C_NPCAction 主鏈抽出）：71253
 * A 49101x100 換歪曲核心 49092 joegolem18/19、
 * B 消費 49101x1 傳送 33966,33253,4 joegolem20；
 * 71255 e 持祭壇鍵 49242 消費傳送 32735,32831,782
 * 無鍵 tebegate3。逐字搬移，判定抽純函式
 * isTebeGateNpc/coreMaterialCount/distortedCoreItem/
 * altarKeyItem。主鏈單分支原位置分派、順序不變。
 * Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionTebeGate {

	private NpcActionTebeGate() {
	}

	/** 是否 Tebe 石像鬼/祭壇守門 npcId。 */
	public static boolean isTebeGateNpc(final int npcId) {
		return (npcId == 71253) || (npcId == 71255);
	}

	/** A 製作歪曲核心所需 49101 數量。 */
	public static int coreMaterialCount() {
		return 100;
	}

	/** 歪曲核心 itemId。 */
	public static int distortedCoreItem() {
		return 49092;
	}

	/** Osiris 祭壇鍵 itemId。 */
	public static int altarKeyItem() {
		return 49242;
	}

	public static void handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx) {
		//  砂漠
		if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71253) {
			// 「歪作」
			if (s.equalsIgnoreCase("A")) {
				if (pc.getInventory().checkItem(49101, coreMaterialCount())) {
					ctx.materials = new int[] { 49101 };
					ctx.counts = new int[] { coreMaterialCount() };
					ctx.createitem = new int[] { distortedCoreItem() };
					ctx.createcount = new int[] { 1 };
					ctx.htmlid = "joegolem18";
				} else {
					ctx.htmlid = "joegolem19";
				}
			} else if (s.equalsIgnoreCase("B")) {
				if (pc.getInventory().checkItem(49101, 1)) {
					pc.getInventory().consumeItem(49101, 1);
					L1Teleport.teleport(pc, 33966, 33253, (short) 4, 5,
							true);
					ctx.htmlid = "";
				} else {
					ctx.htmlid = "joegolem20";
				}
			}
		}
		//  祭壇
		else if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71255) {
			// 「祭壇鍵持、祭壇送。」
			if (s.equalsIgnoreCase("e")) {
				if (pc.getInventory().checkItem(altarKeyItem(), 1)) { // 鍵(20人限定/時歪現2h30未實裝)
					pc.getInventory().consumeItem(altarKeyItem(), 1);
					L1Teleport.teleport(pc, 32735, 32831, (short) 782, 2,
							true);
					ctx.htmlid = "";
				} else {
					ctx.htmlid = "tebegate3";
					// 「上限人數達場合」
					// ctx.htmlid = "tebegate4";
				}
			}
		}
	}
}
