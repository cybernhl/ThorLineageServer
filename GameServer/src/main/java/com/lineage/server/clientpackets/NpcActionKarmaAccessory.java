package com.lineage.server.clientpackets;

import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * karma 飾品主題 handler（實體拆解第一百三十一輪自
 * C_NPCAction 抽出，npcId 主題組第六組）：雅希護身符
 * （80055，20358-20365）與巴洛古耳環（80071，
 * 21020-21027）。主鏈 else-if 位置不變，只換呼叫
 * 目標；選項→道具 id 表抽純函式供特徵測試鎖定，
 * 未知選項回 0 且 htmlid 維持 null 原樣保留。取得
 * 所選階級後回收清單中排在其前（低階）各 1 個的
 * 怪癖逐字保留。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionKarmaAccessory {

	private static final int[] AMULET_ID_LIST = { 20358, 20359, 20360,
			20361, 20362, 20363, 20364, 20365 };

	private static final int[] EARRING_ID_LIST = { 21020, 21021, 21022,
			21023, 21024, 21025, 21026, 21027 };

	private NpcActionKarmaAccessory() {
	}

	/** 護身符選項 "1"-"8" → 道具 id；未知選項回 0。 */
	public static int amuletIdForChoice(final String s) {
		return idForChoice(AMULET_ID_LIST, s);
	}

	/** 耳環選項 "1"-"8" → 道具 id；未知選項回 0。 */
	public static int earringIdForChoice(final String s) {
		return idForChoice(EARRING_ID_LIST, s);
	}

	private static int idForChoice(final int[] idList, final String s) {
		for (int i = 0; i < idList.length; i++) {
			if (s.equalsIgnoreCase(String.valueOf(i + 1))) {
				return idList[i];
			}
		}
		return 0;
	}

	public static String getYaheeAmulet(final L1PcInstance pc,
			final L1NpcInstance npc, final String s) {
		return getAccessory(pc, npc, AMULET_ID_LIST,
				amuletIdForChoice(s));
	}

	public static String getBarlogEarring(final L1PcInstance pc,
			final L1NpcInstance npc, final String s) {
		return getAccessory(pc, npc, EARRING_ID_LIST,
				earringIdForChoice(s));
	}

	private static String getAccessory(final L1PcInstance pc,
			final L1NpcInstance npc, final int[] idList,
			final int accessoryId) {
		String htmlid = null;
		if (accessoryId != 0) {
			final L1ItemInstance item = pc.getInventory()
					.storeItem(accessoryId, 1);
			if (item != null) {
				pc.sendPackets(new S_ServerMessage(143, npc
						.getNpcTemplate().get_name(), item.getLogName()));
			}
			for (final int id : idList) {
				if (id == accessoryId) {
					break;
				}
				if (pc.getInventory().checkItem(id)) {
					pc.getInventory().consumeItem(id, 1);
				}
			}
			htmlid = "";
		}
		return htmlid;
	}
}
