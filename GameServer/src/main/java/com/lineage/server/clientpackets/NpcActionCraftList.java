package com.lineage.server.clientpackets;

import java.util.Map;

import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_NPCTalkReturn;
import com.lineage.server.serverpackets.S_SystemMessage;
import com.william.BlendTable;
import com.william.L1BlendTable;

/**
 * 製作清單 handler（實體拆解第一百三十六輪自
 * C_NPCAction 抽出）：以 npcid+A..Z、a1..a15 共
 * 41 個鍵查 L1BlendTable 製作清單，msg0 非 null
 * 送 smithitem1 對話，否則送「沒有可以製作的道具」。
 * 鍵表與收集抽純函式 craftKeys/collectMsgs 供特徵
 * 測試鎖定（craftlist 為空時 41 欄全空字串、非空
 * 但缺鍵欄位為 null 的不一致怪癖逐字保留）。
 * 主鏈分派位置不變，只換呼叫目標。Smoke 不覆蓋
 * NPC 對話。
 */
public final class NpcActionCraftList {

	private NpcActionCraftList() {
	}

	/** 製作清單 41 個鍵：npcid+A..Z、npcid+a1..a15。 */
	public static String[] craftKeys(final int npcid) {
		final String[] keys = new String[41];
		for (int i = 0; i < 26; i++) {
			keys[i] = npcid + String.valueOf((char) ('A' + i));
		}
		for (int i = 1; i <= 15; i++) {
			keys[25 + i] = npcid + "a" + i;
		}
		return keys;
	}

	/** 收集 41 欄訊息：清單為空全空字串，缺鍵為 null。 */
	public static String[] collectMsgs(
			final Map<String, String> craftlist, final int npcid) {
		final String[] msgs = new String[41];
		if (craftlist.isEmpty()) {
			for (int i = 0; i < msgs.length; i++) {
				msgs[i] = "";
			}
			return msgs;
		}
		final String[] keys = craftKeys(npcid);
		for (int i = 0; i < msgs.length; i++) {
			msgs[i] = craftlist.get(keys[i]);
		}
		return msgs;
	}

	public static void showCraftList(final L1PcInstance pc,
			final L1NpcInstance npc) {
		final int npcid = npc.getNpcId();
		final BlendTable blendTable = L1BlendTable.getInstance();
		final Map<String, String> craftlist = blendTable.get_craftlist();
		final String[] msgs = collectMsgs(craftlist, npcid);
		if (msgs[0] != null) {
			pc.sendPackets(new S_NPCTalkReturn(npc.getId(), "smithitem1",
					msgs));
		} else {
			pc.sendPackets(new S_SystemMessage("沒有可以製作的道具。"));
			return;
		}
	}
}
