package com.lineage.server.clientpackets;

import com.lineage.echo.ClientExecutor;
import com.lineage.server.model.L1PolyMorph;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.item.L1ItemId;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * 變身主題 handler（實體拆解第一百二十九輪自
 * C_NPCAction 抽出，npcId 主題組第四組）：變身專門家
 * 與占星術師 keplisha 兩入口共用同一流程——金幣
 * 100 足夠才扣款並變身 1800 秒，不足送訊息 337。
 * 主鏈分派位置與 htmlid="" 收尾不變，只換呼叫目標；
 * 參數表抽純函式 morphParams 供特徵測試鎖定
 * （MORPH_BY_NPC=4／MORPH_BY_KEPLISHA=8）。checkItem
 * 先於 consumeItem 的順序逐字保留。Smoke 不覆蓋
 * NPC 對話。
 */
public final class NpcActionPolyHandler {

	private NpcActionPolyHandler() {
	}

	/** 變身參數：{金幣費用, 持續秒數, morphType}。 */
	public static int[] morphParams(final boolean keplisha) {
		return new int[] { 100, 1800,
				keplisha ? L1PolyMorph.MORPH_BY_KEPLISHA
						: L1PolyMorph.MORPH_BY_NPC };
	}

	public static void poly(final ClientExecutor clientthread,
			final int polyId) {
		doPoly(clientthread, polyId, false);
	}

	public static void polyByKeplisha(final ClientExecutor clientthread,
			final int polyId) {
		doPoly(clientthread, polyId, true);
	}

	private static void doPoly(final ClientExecutor clientthread,
			final int polyId, final boolean keplisha) {
		final L1PcInstance pc = clientthread.getActiveChar();
		final int[] params = morphParams(keplisha);

		if (pc.getInventory().checkItem(L1ItemId.ADENA, params[0])) {
			pc.getInventory().consumeItem(L1ItemId.ADENA, params[0]);

			L1PolyMorph.doPoly(pc, polyId, params[1], params[2]);
		} else {
			pc.sendPackets(new S_ServerMessage(337, "$4"));
		}
	}
}
