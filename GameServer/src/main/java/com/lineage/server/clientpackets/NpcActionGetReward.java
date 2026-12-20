package com.lineage.server.clientpackets;

import com.lineage.server.model.L1PcQuest;
import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * get 領取 handler（實體拆解第一百五十四輪自 C_NPCAction
 * 主鏈抽出）：庫伯/油布斗篷（npcId 600007/70796 送
 * 810005、訊息 143、QUEST_OILSKINMANT 結束、關窗）與
 * 城鎮管理人報酬空分支（10 個 npcId、homeTownId 兩分支
 * 皆空）逐字搬移；其他 npcId 無動作、htmlid 不動。
 * npcId 分流抽純函式 getRoute。主鏈分派順序不變。
 * Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionGetReward {

	private NpcActionGetReward() {
	}

	/** 1=油布斗篷、2=城鎮管理人空分支、0=無動作。 */
	public static int getRoute(final int npcId) {
		if ((npcId == 600007) || (npcId == 70796)) {
			return 1;
		} else if ((npcId == 70528) || (npcId == 70546)
				|| (npcId == 70567) || (npcId == 70594)
				|| (npcId == 70654) || (npcId == 70748)
				|| (npcId == 70774) || (npcId == 70799)
				|| (npcId == 70815) || (npcId == 70860)) {
			return 2;
		}
		return 0;
	}

	public static void get(final L1PcInstance pc, final L1NpcInstance npc,
			final NpcActionContext ctx) {
		final int npcId = npc.getNpcTemplate().get_npcId();
		if (getRoute(npcId) == 1) {
			final L1ItemInstance item = pc.getInventory().storeItem(
					810005, 1); // 油布斗篷
			final String npcName = npc.getNpcTemplate().get_name();
			final String itemName = item.getItem().getNameId();
			pc.sendPackets(new S_ServerMessage(143, npcName, itemName));
			pc.getQuest().set_end(L1PcQuest.QUEST_OILSKINMANT);
			ctx.htmlid = ""; // ウィンドウを消す
		} else if (getRoute(npcId) == 2) {
			if (pc.getHomeTownId() > 0) {

			} else {

			}
		}
	}
}
