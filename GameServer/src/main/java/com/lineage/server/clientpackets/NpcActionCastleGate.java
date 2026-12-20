package com.lineage.server.clientpackets;

import java.util.Collection;
import java.util.Iterator;

import com.lineage.server.datatables.DoorSpawnTable;
import com.lineage.server.model.L1CastleLocation;
import com.lineage.server.model.L1Clan;
import com.lineage.server.model.Instance.L1DoorInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.timecontroller.server.ServerWarExecutor;
import com.lineage.server.world.WorldClan;

/**
 * 城門柵欄 handler（實體拆解第一百三十三輪自
 * C_NPCAction 抽出，城堡門/柵欄主題組第二組）：
 * keeper 對應城堡有守城血盟時非該盟成員不得開關
 * 城門，戰爭中 maxHp>1 的門不可開閉。keeper→城堡
 * 對照表抽純函式 keeperCastleId 供特徵測試鎖定
 * （七城 keeper 集合逐字、未知 keeper 回 0 且不查
 * 守城/戰爭狀態、DIAD 城無 keeper 對應怪癖保留）。
 * 主鏈分派位置不變，只換呼叫目標。Smoke 不覆蓋
 * NPC 對話。
 */
public final class NpcActionCastleGate {

	private NpcActionCastleGate() {
	}

	/** keeper npcId 對應城堡 id，未知回 0。 */
	public static int keeperCastleId(final int keeperId) {
		if ((keeperId == 70656) || (keeperId == 70549)
				|| (keeperId == 70985)) {
			return L1CastleLocation.KENT_CASTLE_ID;
		} else if (keeperId == 70600) {
			return L1CastleLocation.OT_CASTLE_ID;
		} else if ((keeperId == 70778) || (keeperId == 70987)
				|| (keeperId == 70687)) {
			return L1CastleLocation.WW_CASTLE_ID;
		} else if ((keeperId == 70817) || (keeperId == 70800)
				|| (keeperId == 70988) || (keeperId == 70990)
				|| (keeperId == 70989) || (keeperId == 70991)) {
			return L1CastleLocation.GIRAN_CASTLE_ID;
		} else if ((keeperId == 70863) || (keeperId == 70992)
				|| (keeperId == 70862)) {
			return L1CastleLocation.HEINE_CASTLE_ID;
		} else if ((keeperId == 70995) || (keeperId == 70994)
				|| (keeperId == 70993)) {
			return L1CastleLocation.DOWA_CASTLE_ID;
		} else if (keeperId == 70996) {
			return L1CastleLocation.ADEN_CASTLE_ID;
		}
		return 0;
	}

	public static void openCloseGate(final L1PcInstance pc, final int keeperId,
			final boolean isOpen) {
		boolean isNowWar = false;
		int pcCastleId = 0;
		if (pc.getClanid() != 0) {
			final L1Clan clan = WorldClan.get().getClan(pc.getClanname());
			if (clan != null) {
				pcCastleId = clan.getCastleId();
			}
		}
		final int castleId = keeperCastleId(keeperId);
		if (castleId != 0) {
			if (isExistDefenseClan(castleId)) {
				if (pcCastleId != castleId) {
					return;
				}
			}
			isNowWar = ServerWarExecutor.get().isNowWar(castleId);
		}
		for (final L1DoorInstance door : DoorSpawnTable.get().getDoorList()) {
			if (door.getKeeperId() == keeperId) {
				if (isNowWar && (door.getMaxHp() > 1)) { // 戰爭中城門開閉不可
				} else {
					if (isOpen) { // 開
						door.open();
					} else { // 閉
						door.close();
					}
				}
			}
		}
	}


	private static boolean isExistDefenseClan(final int castleId) {
		boolean isExistDefenseClan = false;
		final Collection<L1Clan> allClans = WorldClan.get().getAllClans();
		for (final Iterator<L1Clan> iter = allClans.iterator(); iter.hasNext();) {
			final L1Clan clan = iter.next();
			if (castleId == clan.getCastleId()) {
				isExistDefenseClan = true;
				break;
			}
		}
		return isExistDefenseClan;
	}
}
