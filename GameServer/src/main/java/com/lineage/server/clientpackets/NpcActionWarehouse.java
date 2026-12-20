package com.lineage.server.clientpackets;

import com.lineage.echo.ClientExecutor;
import com.lineage.server.model.L1Clan;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_NPCTalkReturn;
import com.lineage.server.serverpackets.S_RetrieveElfList;
import com.lineage.server.serverpackets.S_RetrieveList;
import com.lineage.server.serverpackets.S_RetrievePledgeList;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * 倉庫 retrieve handler（實體拆解第一百四十三輪自
 * C_NPCAction 主鏈抽出）：個人/精靈/血盟倉庫三段
 * 逐字搬移，等級 5 門檻、空倉 noitemret、倉庫密碼
 * -256 未設定才放行、血盟 rank/稱謂判定不變。
 * 原建構子 early return 改回傳 true 由主鏈 return，
 * 分派順序不變。判定抽純函式供特徵測試鎖定。
 * Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionWarehouse {

	private NpcActionWarehouse() {
	}

	/** 倉庫密碼已設定（!= -256）時擋下送 834。 */
	public static boolean warehousePasswordBlocks(final int srcpwd) {
		return srcpwd != -256;
	}

	/**
	 * 血盟倉庫 rank 判定：一般 rank 需有稱謂，君主 rank
	 * 免稱謂，其餘 rank 拒絕（原 switch 逐字對應）。
	 */
	public static boolean pledgeRankAllowed(final int rank,
			final String title) {
		switch (rank) {
		case L1Clan.CLAN_RANK_PUBLIC:
		case L1Clan.CLAN_RANK_GUARDIAN:
		case L1Clan.ALLIANCE_CLAN_RANK_ATTEND:
		case L1Clan.ALLIANCE_CLAN_RANK_GUARDIAN:
		case L1Clan.NORMAL_CLAN_RANK_GENERAL:
		case L1Clan.NORMAL_CLAN_RANK_ATTEND:
		case L1Clan.NORMAL_CLAN_RANK_GUARDIAN:
			return !title.equalsIgnoreCase("");
		case L1Clan.CLAN_RANK_PRINCE:
		case L1Clan.NORMAL_CLAN_RANK_PRINCE:
			return true;
		default:
			return false;
		}
	}

	/** 個人倉庫；回傳 true 表示主鏈應 early return。 */
	public static boolean retrieve(final L1PcInstance pc,
			final ClientExecutor client, final int objid) {
		if (pc.getLevel() >= 5) {
			final int size = pc.getDwarfInventory().getItems().size();
			if (size > 0) {
				int srcpwd = client.getAccount().get_warehouse();
				if (warehousePasswordBlocks(srcpwd)) {
					pc.sendPackets(new S_ServerMessage(834));
					return true;
				}
				pc.sendPackets(new S_RetrieveList(objid, pc));
			} else {
				pc.sendPackets(new S_NPCTalkReturn(objid, "noitemret"));
			}
		}
		return false;
	}

	/** 精靈倉庫；回傳 true 表示主鏈應 early return。 */
	public static boolean retrieveElven(final L1PcInstance pc,
			final ClientExecutor client, final int objid) {
		if ((pc.getLevel() >= 5) && pc.isElf()) {
			final int size = pc.getDwarfForElfInventory().getSize();
			if (size > 0) {
				int srcpwd = client.getAccount().get_warehouse();
				if (warehousePasswordBlocks(srcpwd)) {
					pc.sendPackets(new S_ServerMessage(834));
					return true;
				}
				pc.sendPackets(new S_RetrieveElfList(objid, pc));
			} else {
				pc.sendPackets(new S_NPCTalkReturn(objid, "noitemret"));
			}
		}
		return false;
	}

	/** 血盟倉庫；回傳 true 表示主鏈應 early return。 */
	public static boolean retrievePledge(final L1PcInstance pc,
			final ClientExecutor client, final int objid) {
		if (pc.getLevel() >= 5) {
			if (pc.getClanid() == 0) {
				pc.sendPackets(new S_ServerMessage(208));
				return true;
			}
			final int size = pc.getClan().getDwarfForClanInventory()
					.getSize();
			if (size > 0) {
				final int rank = pc.getClanRank();
				if (!pledgeRankAllowed(rank, pc.getTitle())) {
					pc.sendPackets(new S_ServerMessage(728));
					return true;
				}
				int srcpwd = client.getAccount().get_warehouse();
				if (warehousePasswordBlocks(srcpwd)) {
					pc.sendPackets(new S_ServerMessage(834));
					return true;
				}
				pc.sendPackets(new S_RetrievePledgeList(objid, pc));
			} else {
				pc.sendPackets(new S_NPCTalkReturn(objid, "noitemret"));
			}
		}
		return false;
	}
}
