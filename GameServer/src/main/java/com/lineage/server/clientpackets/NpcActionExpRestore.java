package com.lineage.server.clientpackets;

import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_Message_YN;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * 經驗值恢復 handler（實體拆解第一百五十三輪自 C_NPCAction
 * 主鏈抽出）：exp 選項逐字搬移——expRes==1 時依等級/正義值
 * 算費用送 S_Message_YN(738)（htmlid 不動），否則送
 * S_ServerMessage(739) 並關窗。費用公式抽純函式 cost：
 * level<45 為 level^2*100、>=45 為 level^2*200，
 * lawful>=0 再整數除以 2。主鏈分派順序不變。
 * Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionExpRestore {

	private NpcActionExpRestore() {
	}

	/** 經驗恢復費用（原公式逐字，含負等級/負正義值行為）。 */
	public static int cost(final int level, final int lawful) {
		int cost = 0;
		if (level < 45) {
			cost = level * level * 100;
		} else {
			cost = level * level * 200;
		}
		if (lawful >= 0) {
			cost = (cost / 2);
		}
		return cost;
	}

	public static void exp(final L1PcInstance pc,
			final NpcActionContext ctx) {
		if (pc.getExpRes() == 1) {
			final int level = pc.getLevel();
			final int lawful = pc.getLawful();
			pc.sendPackets(new S_Message_YN(738,
					String.valueOf(cost(level, lawful)))); // 経験値を回復するには%0のアデナが必要です。経験値を回復しますか？
		} else {
			pc.sendPackets(new S_ServerMessage(739)); // 今は経験値を回復することができません。
			ctx.htmlid = ""; // ウィンドウを消す
		}
	}
}
