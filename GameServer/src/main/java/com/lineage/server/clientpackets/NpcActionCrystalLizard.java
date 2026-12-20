package com.lineage.server.clientpackets;

import com.lineage.server.model.L1Object;
import com.lineage.server.model.L1PcQuest;
import com.lineage.server.model.L1Teleport;
import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * 水晶試練/蜥蜴長老 handler（實體拆解第一百七十輪自
 * C_NPCAction 主鏈抽出）：71090 試練水晶 a 給武器
 * 246–249 與 40660x5、b/c 裝備檢查 jcrystal5、消費與
 * 傳送 483（c 內 checkItem 結果未用、findItemId 可能
 * null 怪癖保留）、71091 a 消費 40654 結束傳送、
 * 71074 蜥蜴長老 A/B/C（C 空 if 怪癖保留）逐字搬移。
 * 判定抽純函式 isCrystalLizardNpc/isCrystalWeapon/
 * crystalGiveItem/crystalGiveAmount/lizardHtml。主鏈
 * 三分支合一分派、位置與順序不變。Smoke 不覆蓋
 * NPC 對話。
 */
public final class NpcActionCrystalLizard {

	private NpcActionCrystalLizard() {
	}

	/** 是否屬本群 npcId。 */
	public static boolean isCrystalLizardNpc(final int npcId) {
		return (npcId == 71090) || (npcId == 71091) || (npcId == 71074);
	}

	/** 試練武器 itemId 246–249。 */
	public static boolean isCrystalWeapon(final int itemId) {
		return (itemId >= 246) && (itemId <= 249);
	}

	/** 71090 a 給予物品表 index 0–4，其他 -1。 */
	public static int crystalGiveItem(final int index) {
		final int[] items = { 246, 247, 248, 249, 40660 };
		if ((index < 0) || (index >= items.length)) {
			return -1;
		}
		return items[index];
	}

	/** 71090 a 給予數量表 index 0–4，其他 -1。 */
	public static int crystalGiveAmount(final int index) {
		final int[] amounts = { 1, 1, 1, 1, 5 };
		if ((index < 0) || (index >= amounts.length)) {
			return -1;
		}
		return amounts[index];
	}

	/** 蜥蜴長老 html：A→lelder5、B→lelder10、C→lelder13、其他 null。 */
	public static String lizardHtml(final String s) {
		if (s.equalsIgnoreCase("A")) {
			return "lelder5";
		} else if (s.equalsIgnoreCase("B")) {
			return "lelder10";
		} else if (s.equalsIgnoreCase("C")) {
			return "lelder13";
		}
		return null;
	}

	public static void handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx) {
		// 試練2(海賊島)
		if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71090) {
			// 、武器
			if (s.equalsIgnoreCase("a")) {
				ctx.htmlid = "";
				final int[] item_ids = { crystalGiveItem(0), crystalGiveItem(1),
						crystalGiveItem(2), crystalGiveItem(3),
						crystalGiveItem(4) };
				final int[] item_amounts = { crystalGiveAmount(0),
						crystalGiveAmount(1), crystalGiveAmount(2),
						crystalGiveAmount(3), crystalGiveAmount(4) };
				for (int i = 0; i < item_ids.length; i++) {
					final L1ItemInstance item = pc.getInventory()
							.storeItem(item_ids[i], item_amounts[i]);
					pc.sendPackets(new S_ServerMessage(143,
							((L1NpcInstance) obj).getNpcTemplate()
									.get_name(), item.getItem().getNameId()));
					pc.getQuest().set_step(L1PcQuest.QUEST_CRYSTAL, 1);
				}
			} else if (s.equalsIgnoreCase("b")) {
				if (pc.getInventory().checkEquipped(246)
						|| pc.getInventory().checkEquipped(247)
						|| pc.getInventory().checkEquipped(248)
						|| pc.getInventory().checkEquipped(249)) {
					ctx.htmlid = "jcrystal5";
				} else if (pc.getInventory().checkItem(40660)) {
					ctx.htmlid = "jcrystal4";
				} else {
					pc.getInventory().consumeItem(246, 1);
					pc.getInventory().consumeItem(247, 1);
					pc.getInventory().consumeItem(248, 1);
					pc.getInventory().consumeItem(249, 1);
					pc.getInventory().consumeItem(40620, 1);
					pc.getQuest().set_step(L1PcQuest.QUEST_CRYSTAL, 2);
					L1Teleport.teleport(pc, 32801, 32895, (short) 483, 4,
							true);
				}
			} else if (s.equalsIgnoreCase("c")) {
				if (pc.getInventory().checkEquipped(246)
						|| pc.getInventory().checkEquipped(247)
						|| pc.getInventory().checkEquipped(248)
						|| pc.getInventory().checkEquipped(249)) {
					ctx.htmlid = "jcrystal5";
				} else {
					pc.getInventory().checkItem(40660);
					final L1ItemInstance l1iteminstance = pc.getInventory()
							.findItemId(40660);
					final long sc = l1iteminstance.getCount();
					if (sc > 0) {
						pc.getInventory().consumeItem(40660, sc);
					} else {
					}
					pc.getInventory().consumeItem(246, 1);
					pc.getInventory().consumeItem(247, 1);
					pc.getInventory().consumeItem(248, 1);
					pc.getInventory().consumeItem(249, 1);
					pc.getInventory().consumeItem(40620, 1);
					pc.getQuest().set_step(L1PcQuest.QUEST_CRYSTAL, 0);
					L1Teleport.teleport(pc, 32736, 32800, (short) 483, 4,
							true);
				}
			}
		}
		// 試練2(海賊島)
		else if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71091) {
			// ！！
			if (s.equalsIgnoreCase("a")) {
				ctx.htmlid = "";
				pc.getInventory().consumeItem(40654, 1);
				pc.getQuest().set_step(L1PcQuest.QUEST_CRYSTAL,
						L1PcQuest.QUEST_END);
				L1Teleport.teleport(pc, 32744, 32927, (short) 483, 4, true);
			}
		}
		// 長老(海賊島)
		else if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71074) {
			// 戰士今？
			if (s.equalsIgnoreCase("A")) {
				ctx.htmlid = "lelder5";
				pc.getQuest().set_step(L1PcQuest.QUEST_LIZARD, 1);
				// 寶取戾
			} else if (s.equalsIgnoreCase("B")) {
				ctx.htmlid = "lelder10";
				pc.getInventory().consumeItem(40633, 1);
				pc.getQuest().set_step(L1PcQuest.QUEST_LIZARD, 3);
			} else if (s.equalsIgnoreCase("C")) {
				ctx.htmlid = "lelder13";
				if (pc.getQuest().get_step(L1PcQuest.QUEST_LIZARD) == L1PcQuest.QUEST_END) {
				}
				ctx.materials = new int[] { 40634 };
				ctx.counts = new int[] { 1 };
				ctx.createitem = new int[] { 20167 }; // 
				ctx.createcount = new int[] { 1 };
				pc.getQuest().set_step(L1PcQuest.QUEST_LIZARD,
						L1PcQuest.QUEST_END);
			}
		}
	}
}
