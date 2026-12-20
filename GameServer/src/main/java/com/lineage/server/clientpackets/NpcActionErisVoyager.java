package com.lineage.server.clientpackets;

import java.util.Random;

import com.lineage.server.model.L1Object;
import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * 補佐官 Eris 與倒下航海士 handler（實體拆解
 * 第一百七十三輪自 C_NPCAction 主鏈抽出）：71126
 * B/C 給命令書 41007/41009、A 以 40969x20+41007 換
 * 41008、E/D 推薦書 41010（四軍王印章 eris17/16/
 * 15/14、四軍徽章 x10 eris12/11/13/13 重複 13
 * 怪癖保留）；80076 A 隨機給日記 49082/49083 與
 * voyager6a/6b。逐字搬移，判定抽純函式
 * isErisVoyagerNpc/diaryItemId/diaryHtml/
 * erisCrystalCount/erisBadgeCount。主鏈單分支原
 * 位置分派、順序不變。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionErisVoyager {

	private NpcActionErisVoyager() {
	}

	/** 是否 Eris/航海士 npcId。 */
	public static boolean isErisVoyagerNpc(final int npcId) {
		return (npcId == 71126) || (npcId == 80076);
	}

	/** 航海士日記 itemId：index 0→49082、1→49083，其他 -1。 */
	public static int diaryItemId(final int index) {
		if (index == 0) {
			return 49082;
		} else if (index == 1) {
			return 49083;
		}
		return -1;
	}

	/** 航海士日記 html：49082→voyager6a、49083→voyager6b，其他 null。 */
	public static String diaryHtml(final int itemId) {
		if (itemId == 49082) {
			return "voyager6a";
		} else if (itemId == 49083) {
			return "voyager6b";
		}
		return null;
	}

	/** Eris A 所需暗黑精靈魂結晶體數量。 */
	public static int erisCrystalCount() {
		return 20;
	}

	/** Eris D 各軍徽章所需數量。 */
	public static int erisBadgeCount() {
		return 10;
	}

	public static void handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx,
			final Random random) {
		// 補佐官
		if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71126) {
			// 「。私協力」
			if (s.equalsIgnoreCase("B")) {
				if (pc.getInventory().checkItem(41007, 1)) { // 命令書：靈魂安息
					ctx.htmlid = "eris10";
				} else {
					final L1NpcInstance npc = (L1NpcInstance) obj;
					final L1ItemInstance item = pc.getInventory()
							.storeItem(41007, 1);
					final String npcName = npc.getNpcTemplate().get_name();
					final String itemName = item.getItem().getNameId();
					pc.sendPackets(new S_ServerMessage(143, npcName,
							itemName));
					ctx.htmlid = "eris6";
				}
			} else if (s.equalsIgnoreCase("C")) {
				if (pc.getInventory().checkItem(41009, 1)) { // 命令書：同盟意思
					ctx.htmlid = "eris10";
				} else {
					final L1NpcInstance npc = (L1NpcInstance) obj;
					final L1ItemInstance item = pc.getInventory()
							.storeItem(41009, 1);
					final String npcName = npc.getNpcTemplate().get_name();
					final String itemName = item.getItem().getNameId();
					pc.sendPackets(new S_ServerMessage(143, npcName,
							itemName));
					ctx.htmlid = "eris8";
				}
			} else if (s.equalsIgnoreCase("A")) {
				if (pc.getInventory().checkItem(41007, 1)) { // 命令書：靈魂安息
					if (pc.getInventory().checkItem(40969, erisCrystalCount())) { // 魂結晶體
						ctx.htmlid = "eris18";
						ctx.materials = new int[] { 40969, 41007 };
						ctx.counts = new int[] { erisCrystalCount(), 1 };
						ctx.createitem = new int[] { 41008 }; // 
						ctx.createcount = new int[] { 1 };
					} else {
						ctx.htmlid = "eris5";
					}
				} else {
					ctx.htmlid = "eris2";
				}
			} else if (s.equalsIgnoreCase("E")) {
				if (pc.getInventory().checkItem(41010, 1)) { // 推薦書
					ctx.htmlid = "eris19";
				} else {
					ctx.htmlid = "eris7";
				}
			} else if (s.equalsIgnoreCase("D")) {
				if (pc.getInventory().checkItem(41010, 1)) { // 推薦書
					ctx.htmlid = "eris19";
				} else {
					if (pc.getInventory().checkItem(41009, 1)) { // 命令書：同盟意思
						if (pc.getInventory().checkItem(40959, 1)) { // 冥法軍王印章
							ctx.htmlid = "eris17";
							ctx.materials = new int[] { 40959, 41009 }; // 冥法軍王印章
							ctx.counts = new int[] { 1, 1 };
							ctx.createitem = new int[] { 41010 }; // 推薦書
							ctx.createcount = new int[] { 1 };
						} else if (pc.getInventory().checkItem(40960, 1)) { // 魔靈軍王印章
							ctx.htmlid = "eris16";
							ctx.materials = new int[] { 40960, 41009 }; // 魔靈軍王印章
							ctx.counts = new int[] { 1, 1 };
							ctx.createitem = new int[] { 41010 }; // 推薦書
							ctx.createcount = new int[] { 1 };
						} else if (pc.getInventory().checkItem(40961, 1)) { // 魔獸靈軍王印章
							ctx.htmlid = "eris15";
							ctx.materials = new int[] { 40961, 41009 }; // 魔獸軍王印章
							ctx.counts = new int[] { 1, 1 };
							ctx.createitem = new int[] { 41010 }; // 推薦書
							ctx.createcount = new int[] { 1 };
						} else if (pc.getInventory().checkItem(40962, 1)) { // 暗殺軍王印章
							ctx.htmlid = "eris14";
							ctx.materials = new int[] { 40962, 41009 }; // 暗殺軍王印章
							ctx.counts = new int[] { 1, 1 };
							ctx.createitem = new int[] { 41010 }; // 推薦書
							ctx.createcount = new int[] { 1 };
						} else if (pc.getInventory().checkItem(40635, 10)) { // 魔靈軍
							ctx.htmlid = "eris12";
							ctx.materials = new int[] { 40635, 41009 }; // 魔靈軍
							ctx.counts = new int[] { erisBadgeCount(), 1 };
							ctx.createitem = new int[] { 41010 }; // 推薦書
							ctx.createcount = new int[] { 1 };
						} else if (pc.getInventory().checkItem(40638, 10)) { // 魔獸軍
							ctx.htmlid = "eris11";
							ctx.materials = new int[] { 40638, 41009 }; // 魔靈軍
							ctx.counts = new int[] { erisBadgeCount(), 1 };
							ctx.createitem = new int[] { 41010 }; // 推薦書
							ctx.createcount = new int[] { 1 };
						} else if (pc.getInventory().checkItem(40642, 10)) { // 冥法軍
							ctx.htmlid = "eris13";
							ctx.materials = new int[] { 40642, 41009 }; // 冥法軍
							ctx.counts = new int[] { erisBadgeCount(), 1 };
							ctx.createitem = new int[] { 41010 }; // 推薦書
							ctx.createcount = new int[] { 1 };
						} else if (pc.getInventory().checkItem(40667, 10)) { // 暗殺軍
							ctx.htmlid = "eris13";
							ctx.materials = new int[] { 40667, 41009 }; // 暗殺軍
							ctx.counts = new int[] { erisBadgeCount(), 1 };
							ctx.createitem = new int[] { 41010 }; // 推薦書
							ctx.createcount = new int[] { 1 };
						} else {
							ctx.htmlid = "eris8";
						}
					} else {
						ctx.htmlid = "eris7";
					}
				}
			}
		}
		// 倒航海士
		else if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 80076) {
			if (s.equalsIgnoreCase("A")) {
				final int[] diaryno = { diaryItemId(0), diaryItemId(1) };
				final int pid = random.nextInt(diaryno.length);
				final int di = diaryno[pid];
				if (di == 49082) { // 奇數拔
					ctx.htmlid = diaryHtml(di);
					final L1NpcInstance npc = (L1NpcInstance) obj;
					final L1ItemInstance item = pc.getInventory()
							.storeItem(di, 1);
					final String npcName = npc.getNpcTemplate().get_name();
					final String itemName = item.getItem().getNameId();
					pc.sendPackets(new S_ServerMessage(143, npcName,
							itemName));
				} else if (di == 49083) { // 偶數拔
					ctx.htmlid = diaryHtml(di);
					final L1NpcInstance npc = (L1NpcInstance) obj;
					final L1ItemInstance item = pc.getInventory()
							.storeItem(di, 1);
					final String npcName = npc.getNpcTemplate().get_name();
					final String itemName = item.getItem().getNameId();
					pc.sendPackets(new S_ServerMessage(143, npcName,
							itemName));
				}
			}
		}
	}
}
