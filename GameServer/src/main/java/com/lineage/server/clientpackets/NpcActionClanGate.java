package com.lineage.server.clientpackets;

import java.util.Collection;

import com.lineage.server.datatables.DoorSpawnTable;
import com.lineage.server.datatables.lock.HouseReading;
import com.lineage.server.model.L1CastleLocation;
import com.lineage.server.model.L1Clan;
import com.lineage.server.model.L1HouseLocation;
import com.lineage.server.model.L1Teleport;
import com.lineage.server.model.Instance.L1DoorInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_ServerMessage;
import com.lineage.server.templates.L1House;
import com.lineage.server.timecontroller.server.ServerWarExecutor;
import com.lineage.server.world.World;
import com.lineage.server.world.WorldClan;

/**
 * 血盟小屋驅逐/城門修理 handler（實體拆解第一百
 * 三十四輪自 C_NPCAction 抽出）：expelOtherClan 把
 * 小屋內非本盟玩家傳送出屋（houseId 查無回 0 直接
 * 返回、同 keeper 多屋取最後一間、pc null 檢查在
 * 傳送前但 getX 已先呼叫等怪癖逐字保留）；
 * repairGate 非戰爭時修理城區內城門並送訊息 990、
 * 戰爭中送 991。判定抽純函式 shouldExpel/
 * repairMessageId 供特徵測試鎖定。主鏈分派位置
 * 不變，只換呼叫目標。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionClanGate {

	private NpcActionClanGate() {
	}

	/** 驅逐判定：在屋內且與操作者不同血盟（含無盟 0）。 */
	public static boolean shouldExpel(final boolean inHouse,
			final int clanPcClanId, final int pcClanId) {
		return inHouse && (clanPcClanId != pcClanId);
	}

	/** 城門修理訊息：戰爭中 991、平時 990。 */
	public static int repairMessageId(final boolean isNowWar) {
		return isNowWar ? 991 : 990;
	}

	public static void expelOtherClan(final L1PcInstance clanPc, final int keeperId) {
		int houseId = 0;
		final Collection<L1House> houseList = HouseReading.get()
				.getHouseTableList().values();
		for (final L1House house : houseList) {
			if (house.getKeeperId() == keeperId) {
				houseId = house.getHouseId();
			}
		}
		if (houseId == 0) {
			return;
		}

		int[] loc = new int[3];
		for (final L1PcInstance pc : World.get().getAllPlayers()) {
			if (shouldExpel(
					L1HouseLocation.isInHouseLoc(houseId, pc.getX(),
							pc.getY(), pc.getMapId()),
					clanPc.getClanid(), pc.getClanid())) {
				loc = L1HouseLocation.getHouseTeleportLoc(houseId, 0);
				if (pc != null) {
					L1Teleport.teleport(pc, loc[0], loc[1], (short) loc[2], 5,
							true);
				}
			}
		}
	}

	public static void repairGate(final L1PcInstance pc) {
		final L1Clan clan = WorldClan.get().getClan(pc.getClanname());
		if (clan != null) {
			final int castleId = clan.getCastleId();
			if (castleId != 0) { // 城主
				if (!ServerWarExecutor.get().isNowWar(castleId)) {
					// 城門元戾
					for (final L1DoorInstance door : DoorSpawnTable.get()
							.getDoorList()) {
						if (L1CastleLocation.checkInWarArea(castleId, door)) {
							door.repairGate();
						}
					}
					pc.sendPackets(new S_ServerMessage(repairMessageId(false))); // 城門自動修理命令。
				} else {
					pc.sendPackets(new S_ServerMessage(repairMessageId(true))); // 城門自動修理命令取消。
				}
			}
		}
	}
}
