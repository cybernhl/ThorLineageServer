package com.lineage.server.clientpackets;

import com.lineage.server.datatables.lock.CastleReading;
import com.lineage.server.model.L1Clan;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_Deposit;
import com.lineage.server.serverpackets.S_Drawal;
import com.lineage.server.serverpackets.S_ServerMessage;
import com.lineage.server.templates.L1Castle;
import com.lineage.server.world.WorldClan;

/**
 * 城堡財務 handler（實體拆解第一百四十七輪自
 * C_NPCAction 主鏈抽出）：inex 公金報告、withdrawal
 * 引出、cdeposit 入金、castlegate 修理城門逐字搬移；
 * tax/employ/arrange 原為空分支（tax 封包註解死碼）
 * 保留空方法不擅自啟用。城主判定抽純函式
 * isCastleOwner（castleId != 0）。主鏈分派順序不變。
 * Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionCastleFinance {

	private NpcActionCastleFinance() {
	}

	/** 血盟是否為城主盟（castleId 非 0）。 */
	public static boolean isCastleOwner(final int castleId) {
		return castleId != 0;
	}

	/** tax/employ/arrange 是否為原空分支動作。 */
	public static boolean isNoOpFinanceAction(final String s) {
		return s.equalsIgnoreCase("tax")
				|| s.equalsIgnoreCase("employ")
				|| s.equalsIgnoreCase("arrange");
	}

	public static void inex(final L1PcInstance pc,
			final NpcActionContext ctx) {
		final L1Clan clan = WorldClan.get().getClan(pc.getClanname());
		if (clan != null) {
			final int castleId = clan.getCastleId();
			if (isCastleOwner(castleId)) {
				final L1Castle l1castle = CastleReading.get()
						.getCastleTable(castleId);
				pc.sendPackets(new S_ServerMessage(309,
						l1castle.getName(),
						String.valueOf(l1castle.getPublicMoney())));
				ctx.htmlid = "";
			}
		}
	}

	public static void withdrawal(final L1PcInstance pc) {
		final L1Clan clan = WorldClan.get().getClan(pc.getClanname());
		if (clan != null) {
			final int castleId = clan.getCastleId();
			if (isCastleOwner(castleId)) {
				final L1Castle l1castle = CastleReading.get()
						.getCastleTable(castleId);
				pc.sendPackets(new S_Drawal(pc.getId(),
						l1castle.getPublicMoney()));
			}
		}
	}

	public static void cdeposit(final L1PcInstance pc) {
		pc.sendPackets(new S_Deposit(pc.getId()));
	}

	/** tax/employ/arrange 原空分支，保留無動作。 */
	public static void noOp(final String s) {
		if (!isNoOpFinanceAction(s)) {
			throw new IllegalArgumentException(s);
		}
	}

	public static void castlegate(final L1PcInstance pc,
			final NpcActionContext ctx) {
		NpcActionClanGate.repairGate(pc);
		ctx.htmlid = "";
	}
}
