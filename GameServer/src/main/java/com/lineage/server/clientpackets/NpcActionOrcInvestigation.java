package com.lineage.server.clientpackets;

import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * 調查團 npcId 群 handler（實體拆解第一百五十七輪自
 * C_NPCAction 主鏈抽出）：71038–71044 七個 NPC 逐字
 * 搬移——A 領證書（storeItem＋訊息 143）、Z 取消調查
 * （consumeItem 成功才換 html）、71039 只有
 * teleportURL。參數表抽純函式 itemIdFor/htmlFor，
 * 未知 npcId/選項回 0/null 且無動作。主鏈七分支合一
 * 分派、位置與順序不變。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionOrcInvestigation {

	private NpcActionOrcInvestigation() {
	}

	/** 是否屬本群 npcId（71038–71044）。 */
	public static boolean isInvestigationNpc(final int npcId) {
		return (npcId >= 71038) && (npcId <= 71044);
	}

	/** A 領取物品 id；71039/未知回 0。 */
	public static int itemIdFor(final int npcId) {
		switch (npcId) {
		case 71038:
			return 41060;
		case 71040:
			return 41065;
		case 71041:
			return 41064;
		case 71042:
			return 41062;
		case 71043:
			return 41063;
		case 71044:
			return 41061;
		default:
			return 0;
		}
	}

	/** 選項對應 htmlid；無對應回 null（htmlid 不動）。 */
	public static String htmlFor(final int npcId, final String s) {
		if (s.equalsIgnoreCase("A")) {
			switch (npcId) {
			case 71038:
				return "orcfnoname9";
			case 71040:
				return "orcfnoa4";
			case 71041:
				return "orcfhuwoomo4";
			case 71042:
				return "orcfbakumo4";
			case 71043:
				return "orcfbuka4";
			case 71044:
				return "orcfkame4";
			default:
				return null;
			}
		} else if (s.equalsIgnoreCase("Z")) {
			switch (npcId) {
			case 71038:
				return "orcfnoname11";
			case 71040:
				return "orcfnoa7";
			case 71041:
				return "orcfhuwoomo6";
			case 71042:
				return "orcfbakumo6";
			case 71043:
				return "orcfbuka6";
			case 71044:
				return "orcfkame6";
			default:
				return null;
			}
		} else if (s.equalsIgnoreCase("teleportURL")) {
			if (npcId == 71039) {
				return "orcfbuwoo2";
			}
			return null;
		}
		return null;
	}

	public static void handle(final L1PcInstance pc,
			final L1NpcInstance npc, final String s,
			final NpcActionContext ctx) {
		final int npcId = npc.getNpcTemplate().get_npcId();
		if (s.equalsIgnoreCase("A") && (itemIdFor(npcId) != 0)) {
			final L1ItemInstance item = pc.getInventory().storeItem(
					itemIdFor(npcId), 1);
			final String npcName = npc.getNpcTemplate().get_name();
			final String itemName = item.getItem().getNameId();
			pc.sendPackets(new S_ServerMessage(143, npcName, itemName));
			ctx.htmlid = htmlFor(npcId, s);
		} else if (s.equalsIgnoreCase("Z") && (itemIdFor(npcId) != 0)) {
			if (pc.getInventory().consumeItem(itemIdFor(npcId), 1)) {
				ctx.htmlid = htmlFor(npcId, s);
			}
		} else if (s.equalsIgnoreCase("teleportURL")
				&& (npcId == 71039)) {
			ctx.htmlid = htmlFor(npcId, s);
		}
	}
}
