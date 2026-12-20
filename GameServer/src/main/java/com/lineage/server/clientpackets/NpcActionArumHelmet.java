package com.lineage.server.clientpackets;

import com.lineage.server.model.L1Object;
import com.lineage.server.model.L1PcInventory;
import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.item.L1ItemId;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * Arum 資源清單與亞丁騎馬團頭盔 handler（實體拆解
 * 第一百七十二輪自 C_NPCAction 主鏈抽出）：80084 q
 * 無 41356 時給清單 rparum3、有則 rparum4；80105 c
 * 君主以 100000 金幣把軍馬頭盔 20383 次數恢復至 50
 * （恰 50 不收費怪癖保留）逐字搬移。判定抽純函式
 * isArumHelmetNpc/arumItemId/helmetItemId/helmetCharge/
 * helmetCost。主鏈單分支原位置分派、順序不變。
 * Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionArumHelmet {

	private NpcActionArumHelmet() {
	}

	/** 是否 Arum/騎馬團 npcId。 */
	public static boolean isArumHelmetNpc(final int npcId) {
		return (npcId == 80084) || (npcId == 80105);
	}

	/** Arum 資源清單 itemId。 */
	public static int arumItemId() {
		return 41356;
	}

	/** 軍馬頭盔 itemId。 */
	public static int helmetItemId() {
		return 20383;
	}

	/** 軍馬頭盔恢復後可用次數。 */
	public static int helmetCharge() {
		return 50;
	}

	/** 恢復頭盔次數金幣費用。 */
	public static int helmetCost() {
		return 100000;
	}

	public static void handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx) {
		// 怪商人 
		if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 80084) {
			// 「資源」
			if (s.equalsIgnoreCase("q")) {
				if (pc.getInventory().checkItem(arumItemId(), 1)) {
					ctx.htmlid = "rparum4";
				} else {
					final L1ItemInstance item = pc.getInventory()
							.storeItem(arumItemId(), 1);
					if (item != null) {
						pc.sendPackets(new S_ServerMessage(143,
								((L1NpcInstance) obj).getNpcTemplate()
										.get_name(), item.getItem()
										.getNameId())); // \f1%0%1。
					}
					ctx.htmlid = "rparum3";
				}
			}
		}
		// 騎馬團員
		else if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 80105) {
			// 恢復軍馬頭盔可用次數
			if (s.equalsIgnoreCase("c")) {
				if (pc.isCrown()) {
					if (pc.getInventory().checkItem(helmetItemId(), 1)) {// 軍馬頭盔
						if (pc.getInventory().checkItem(L1ItemId.ADENA,
								helmetCost())) {
							final L1ItemInstance item = pc.getInventory()
									.findItemId(helmetItemId());
							if ((item != null)
									&& (item.getChargeCount() != helmetCharge())) {
								item.setChargeCount(helmetCharge());
								pc.getInventory().updateItem(item,
										L1PcInventory.COL_CHARGE_COUNT);
								pc.getInventory().consumeItem(
										L1ItemId.ADENA, helmetCost());
								ctx.htmlid = "";
							}
						} else {
							pc.sendPackets(new S_ServerMessage(337, "$4")); // 不足。
						}
					}
				}
			}
		}
	}
}
