package com.lineage.server.clientpackets;

import com.lineage.server.model.L1Teleport;
import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * 次元之門（npcId 80059-80062）對話 handler（實體拆解
 * 第一百一十四輪自 C_NPCAction 抽出，npcId 主題組
 * 第一組）。主鏈 else-if 位置與優先序不變，只換呼叫
 * 目標；四門參數表（通行證/印章/座標/地圖）抽為純
 * 函式 doorParams 供特徵測試鎖定，未知 npcId 全 0
 * 原樣保留（主鏈只以四門 id 進入）。action a-f 行為
 * 逐字搬移；Smoke 不覆蓋 NPC 對話，等價靠參數表
 * 邊界測試＋逐字搬移。
 */
public final class NpcActionDimensionDoor {

	private NpcActionDimensionDoor() {
	}

	/** 四門參數：{protectionId, sealId, locX, locY, mapId}；未知 id 全 0。 */
	public static int[] doorParams(final int npcId) {
		if (npcId == 80059) { // 次元之門(土)
			return new int[] { 40909, 40913, 32773, 32835, 607 };
		} else if (npcId == 80060) { // 次元之門(風)
			return new int[] { 40912, 40916, 32757, 32842, 606 };
		} else if (npcId == 80061) { // 次元之門(水)
			return new int[] { 40910, 40914, 32830, 32822, 604 };
		} else if (npcId == 80062) { // 次元之門(火)
			return new int[] { 40911, 40915, 32835, 32822, 605 };
		}
		return new int[] { 0, 0, 0, 0, 0 };
	}

	public static String talk(final L1PcInstance pc,
			final L1NpcInstance npc, final String s) {
		String htmlid = "";
		final int[] params = doorParams(npc.getNpcTemplate().get_npcId());
		final int protectionId = params[0];
		final int sealId = params[1];
		final int locX = params[2];
		final int locY = params[3];
		final short mapId = (short) params[4];

		// 「中入」「元素支配者近」「通行證使」「通過」
		if (s.equalsIgnoreCase("a")) {
			L1Teleport.teleport(pc, locX, locY, mapId, 5, true);
			htmlid = "";
		}
		// 「繪突出部分取除」
		else if (s.equalsIgnoreCase("b")) {
			final L1ItemInstance item = pc.getInventory().storeItem(
					protectionId, 1);
			if (item != null) {
				pc.sendPackets(new S_ServerMessage(143, npc.getNpcTemplate()
						.get_name(), item.getLogName())); // \f1%0%1。
			}
			htmlid = "";
		}
		// 「通行證捨、地」
		else if (s.equalsIgnoreCase("c")) {
			htmlid = "wpass07";
		}
		// 「續」
		else if (s.equalsIgnoreCase("d")) {
			if (pc.getInventory().checkItem(sealId)) { // 地印章
				final L1ItemInstance item = pc.getInventory()
						.findItemId(sealId);
				pc.getInventory().consumeItem(sealId, item.getCount());
			}
		}
		// 「」「慌拾」
		else if (s.equalsIgnoreCase("e")) {
			htmlid = "";
		}
		// 「消」
		else if (s.equalsIgnoreCase("f")) {
			if (pc.getInventory().checkItem(protectionId)) { // 地通行證
				pc.getInventory().consumeItem(protectionId, 1);
			}
			if (pc.getInventory().checkItem(sealId)) { // 地印章
				final L1ItemInstance item = pc.getInventory()
						.findItemId(sealId);
				pc.getInventory().consumeItem(sealId, item.getCount());
			}
			htmlid = "";
		}
		return htmlid;
	}
}
