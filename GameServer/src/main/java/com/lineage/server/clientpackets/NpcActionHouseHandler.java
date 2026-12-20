package com.lineage.server.clientpackets;

import java.util.Calendar;

import com.lineage.server.datatables.lock.HouseReading;
import com.lineage.server.model.L1Clan;
import com.lineage.server.templates.L1House;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_SellHouse;
import com.lineage.server.serverpackets.S_ServerMessage;
import com.lineage.server.world.WorldClan;

/**
 * 房屋主題 handler（實體拆解第一百三十輪自
 * C_NPCAction 抽出，npcId 主題組第五組）：賣屋
 * sellHouse 與房屋稅字串 makeHouseTaxStrings。
 * 主鏈分派位置不變，只換呼叫目標；賣屋拒絕判定
 * 抽純函式 sellHouseRejection 供特徵測試鎖定
 * （判定順序：無血盟/無屋/非管理人 → ""、非君主
 * 或非盟主 → 訊息 518 後 ""、販售中 → "agonsale"、
 * 可賣 → null 並送 S_SellHouse）。稅額字串格式化
 * 抽純函式 houseTaxStrings（預設 2000/1/1/00、
 * 實際稅額 = 成員數 * 10000）。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionHouseHandler {

	private NpcActionHouseHandler() {
	}

	/**
	 * 賣屋拒絕結果：回傳 htmlid（"" 關窗／"agonsale"）；
	 * 需送訊息 518 時回 "518"；可賣回 null。
	 */
	public static String sellHouseRejection(final boolean hasClan,
			final int houseId, final boolean keeperMatches,
			final boolean crown, final boolean leader,
			final boolean onSale) {
		if (!hasClan) {
			return "";
		}
		if (houseId == 0) {
			return "";
		}
		if (!keeperMatches) {
			return "";
		}
		if (!crown) {
			return "518";
		}
		if (!leader) {
			return "518";
		}
		if (onSale) {
			return "agonsale";
		}
		return null;
	}

	/** 房屋稅 htmldata：{npc 名, 稅額, 月, 日, 時}。 */
	public static String[] houseTaxStrings(final String name,
			final int membersSize, final int month, final int day,
			final int hour) {
		return new String[] { name, String.valueOf(membersSize * 10000),
				String.valueOf(month), String.valueOf(day),
				String.valueOf(hour) };
	}

	/** 無血盟/無屋/非管理人時的預設稅字串。 */
	public static String[] defaultHouseTaxStrings(final String name) {
		return new String[] { name, "2000", "1", "1", "00" };
	}

	public static String sellHouse(final L1PcInstance pc,
			final int objectId, final int npcId) {
		final L1Clan clan = WorldClan.get().getClan(pc.getClanname());
		if (clan == null) {
			return sellHouseRejection(false, 0, false, false, false, false);
		}
		final int houseId = clan.getHouseId();
		if (houseId == 0) {
			return sellHouseRejection(true, 0, false, false, false, false);
		}
		final L1House house = HouseReading.get().getHouseTable(houseId);
		final int keeperId = house.getKeeperId();
		final String rejection = sellHouseRejection(true, houseId,
				npcId == keeperId, pc.isCrown(),
				pc.getId() == clan.getLeaderId(), house.isOnSale());
		if (rejection != null) {
			if ("518".equals(rejection)) {
				pc.sendPackets(new S_ServerMessage(518));
				return "";
			}
			return rejection;
		}
		pc.sendPackets(new S_SellHouse(objectId, String.valueOf(houseId)));
		return null;
	}

	public static String[] makeHouseTaxStrings(final L1PcInstance pc,
			final L1NpcInstance npc) {
		final String name = npc.getNpcTemplate().get_name();
		String[] result = defaultHouseTaxStrings(name);
		final L1Clan clan = WorldClan.get().getClan(pc.getClanname());
		if (clan != null) {
			final int houseId = clan.getHouseId();
			if (houseId != 0) {
				final L1House house = HouseReading.get()
						.getHouseTable(houseId);
				final int keeperId = house.getKeeperId();
				if (npc.getNpcTemplate().get_npcId() == keeperId) {
					final Calendar cal = house.getTaxDeadline();
					final int month = cal.get(Calendar.MONTH) + 1;
					final int day = cal.get(Calendar.DATE);
					final int hour = cal.get(Calendar.HOUR_OF_DAY);
					result = houseTaxStrings(name,
							clan.getAllMembersSize(), month, day, hour);
				}
			}
		}
		return result;
	}
}
