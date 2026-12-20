package com.lineage.server.clientpackets;

import com.lineage.server.datatables.ItemTable;
import com.lineage.server.model.L1Object;
import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * Joe 石像鬼武器合成 handler（實體拆解第一百七十九
 * 輪自 C_NPCAction 主鏈抽出）：71252 A-F 兩把 +7
 * 武器加結晶體 41246x1000、勇氣結晶 49143x10 換
 * 新武器 259-264（html joegolem9-14），不足逐項
 * 訊息 joegolem15；未知 action 時 weapon1/2/
 * newWeapon 為 0 仍走檢查怪癖保留。逐字搬移，
 * 判定抽純函式 isJoeGolemNpc/newWeaponId/
 * requiredEnchant/crystalCount/courageCrystalCount。
 * 主鏈單分支原位置分派、順序不變。Smoke 不覆蓋
 * NPC 對話。
 */
public final class NpcActionJoeGolem {

	private NpcActionJoeGolem() {
	}

	/** 是否 Joe 石像鬼 npcId。 */
	public static boolean isJoeGolemNpc(final int npcId) {
		return npcId == 71252;
	}

	/** 合成新武器 itemId：A→259、B→260、C→262、D→261、E→263、F→264，其他 0。 */
	public static int newWeaponId(final String action) {
		switch (action) {
		case "A":
			return 259;
		case "B":
			return 260;
		case "C":
			return 262;
		case "D":
			return 261;
		case "E":
			return 263;
		case "F":
			return 264;
		default:
			return 0;
		}
	}

	/** 材料武器所需強化值。 */
	public static int requiredEnchant() {
		return 7;
	}

	/** 結晶體 41246 所需數量。 */
	public static int crystalCount() {
		return 1000;
	}

	/** 勇氣結晶 49143 所需數量。 */
	public static int courageCrystalCount() {
		return 10;
	}

	public static void handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx) {
		// 
		if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71252) {
			int weapon1 = 0;
			int weapon2 = 0;
			int newWeapon = 0;
			if (s.equalsIgnoreCase("A")) {
				weapon1 = 5; // +7
				weapon2 = 10; // +7
				newWeapon = newWeaponId("A"); // 
				ctx.htmlid = "joegolem9";
			} else if (s.equalsIgnoreCase("B")) {
				weapon1 = 145; // +7
				weapon2 = 148; // +7
				newWeapon = newWeaponId("B"); // 
				ctx.htmlid = "joegolem10";
			} else if (s.equalsIgnoreCase("C")) {
				weapon1 = 52; // +7
				weapon2 = 64; // +7
				newWeapon = newWeaponId("C"); // 
				ctx.htmlid = "joegolem11";
			} else if (s.equalsIgnoreCase("D")) {
				weapon1 = 125; // +7
				weapon2 = 129; // +7
				newWeapon = newWeaponId("D"); // 
				ctx.htmlid = "joegolem12";
			} else if (s.equalsIgnoreCase("E")) {
				weapon1 = 99; // +7
				weapon2 = 104; // +7
				newWeapon = newWeaponId("E"); // 
				ctx.htmlid = "joegolem13";
			} else if (s.equalsIgnoreCase("F")) {
				weapon1 = 32; // +7
				weapon2 = 42; // +7
				newWeapon = newWeaponId("F"); // 
				ctx.htmlid = "joegolem14";
			}
			if (pc.getInventory().checkEnchantItem(weapon1, requiredEnchant(), 1)
					&& pc.getInventory().checkEnchantItem(weapon2, requiredEnchant(), 1)
					&& pc.getInventory().checkItem(41246, crystalCount()) // 結晶體
					&& pc.getInventory().checkItem(49143, courageCrystalCount())) { // 勇氣結晶
				pc.getInventory().consumeEnchantItem(weapon1, requiredEnchant(), 1);
				pc.getInventory().consumeEnchantItem(weapon2, requiredEnchant(), 1);
				pc.getInventory().consumeItem(41246, crystalCount());
				pc.getInventory().consumeItem(49143, courageCrystalCount());
				final L1ItemInstance item = pc.getInventory().storeItem(
						newWeapon, 1);
				pc.sendPackets(new S_ServerMessage(143,
						((L1NpcInstance) obj).getNpcTemplate().get_name(),
						item.getItem().getNameId()));
			} else {
				ctx.htmlid = "joegolem15";
				if (!pc.getInventory().checkEnchantItem(weapon1, requiredEnchant(), 1)) {
					pc.sendPackets(new S_ServerMessage(337, "+7 "
							+ ItemTable.get().getTemplate(weapon1)
									.getNameId())); // \f1%0不足。
				}
				if (!pc.getInventory().checkEnchantItem(weapon2, requiredEnchant(), 1)) {
					pc.sendPackets(new S_ServerMessage(337, "+7 "
							+ ItemTable.get().getTemplate(weapon2)
									.getNameId())); // \f1%0不足。
				}
				if (!pc.getInventory().checkItem(41246, crystalCount())) {
					long itemCount = 0;
					itemCount = crystalCount() - pc.getInventory().countItems(41246);
					pc.sendPackets(new S_ServerMessage(337, ItemTable.get()
							.getTemplate(41246).getNameId()
							+ "(" + itemCount + ")")); // \f1%0不足。
				}
				if (!pc.getInventory().checkItem(49143, courageCrystalCount())) {
					long itemCount = 0;
					itemCount = courageCrystalCount() - pc.getInventory().countItems(49143);
					pc.sendPackets(new S_ServerMessage(337, ItemTable.get()
							.getTemplate(49143).getNameId()
							+ "(" + itemCount + ")")); // \f1%0不足。
				}
			}
		}
	}
}
