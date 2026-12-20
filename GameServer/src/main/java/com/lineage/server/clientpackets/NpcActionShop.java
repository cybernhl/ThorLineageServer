package com.lineage.server.clientpackets;

import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_ShopBuyList;
import com.lineage.server.serverpackets.S_ShopSellList;

/**
 * 商店 buy/sell handler（實體拆解第一百四十二輪自
 * C_NPCAction 主鏈抽出）：buy 送出售清單（例外吞掉
 * 怪癖保留）；sell 依 npcid 分流 ladar2/farlin2/
 * lien2/房屋 NPC（62 個 id 逐字）/一般商人買取清單。
 * 分流抽純函式 sellRoute 供特徵測試鎖定，順序與
 * 原 else-if 鏈一致。主鏈分派位置不變。
 * Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionShop {

	private static final int[] HOUSE_NPC_IDS = {
			50527, 50505, 50519, 50545, 50531, 50529,
			50516, 50538, 50518, 50509, 50536, 50520,
			50543, 50526, 50512, 50510, 50504, 50525,
			50534, 50540, 50515, 50513, 50528, 50533,
			50542, 50511, 50501, 50503, 50508, 50514,
			50532, 50544, 50524, 50535, 50521, 50517,
			50537, 50539, 50507, 50530, 50502, 50506,
			50522, 50541, 50523, 50620, 50623, 50619,
			50621, 50622, 50624, 50617, 50614, 50618,
			50616, 50615, 50626, 50627, 50628, 50629,
			50630, 50631 };

	private NpcActionShop() {
	}

	/** sell 分流：特殊 htmlid、"house" 或 null（一般商人）。 */
	public static String sellRoute(final int npcid) {
		if ((npcid == 70523) || (npcid == 70805)) {
			return "ladar2";
		} else if ((npcid == 70537) || (npcid == 70807)) {
			return "farlin2";
		} else if ((npcid == 600006) || (npcid == 70804)) {
			return "lien2";
		}
		for (final int houseNpcId : HOUSE_NPC_IDS) {
			if (npcid == houseNpcId) {
				return "house";
			}
		}
		return null;
	}

	public static void buy(final L1PcInstance pc, final int objid) {
		try {
			// 出售物品列表
			pc.sendPackets(new S_ShopSellList(objid));
		} catch (final Exception e) {
		}
	}

	public static void sell(final L1PcInstance pc,
			final L1NpcInstance npc, final int objid,
			final NpcActionContext ctx) {
		final int npcid = npc.getNpcTemplate().get_npcId();
		final String route = sellRoute(npcid);
		if ("house".equals(route)) {
			final String sellHouseMessage = NpcActionHouseHandler
					.sellHouse(pc, objid, npcid);
			if (sellHouseMessage != null) {
				ctx.htmlid = sellHouseMessage;
			}
		} else if (route != null) {
			ctx.htmlid = route;
		} else { // 一般商人
			pc.sendPackets(new S_ShopBuyList(objid, pc));
		}
	}
}
