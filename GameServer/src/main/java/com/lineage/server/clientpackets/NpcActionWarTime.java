package com.lineage.server.clientpackets;

import java.util.Calendar;

import com.lineage.server.datatables.lock.CastleReading;
import com.lineage.server.model.L1CastleLocation;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.templates.L1Castle;

/**
 * NPC 對話攻城時間字串格式化（實體拆解第一百零三輪自
 * C_NPCAction 抽出，純 helper 先行第二輪；第一百四十一
 * 輪城堡查找與 null 回傳一併移入 makeWarTimeStrings；
 * 第一百四十六輪近衛兵 askwartime 對照表一併移入）。
 * 格式化逐字：
 * 逐字格式化：OT 城 5 欄、其他城首欄空字串共 6 欄，
 * 月份 +1。makeUbInfoStrings 碰 UBTable 全域，不抽。
 */
public final class NpcActionWarTime {

	private NpcActionWarTime() {
	}

	/** 查城堡並格式化攻城時間，查無城堡回 null。 */
	public static String[] makeWarTimeStrings(final int castleId) {
		final L1Castle castle = CastleReading.get()
				.getCastleTable(castleId);
		if (castle == null) {
			return null;
		}
		return formatWarTimeStrings(castleId, castle.getWarTime());
	}

	public static String[] formatWarTimeStrings(final int castleId,
			final Calendar warTime) {
		final int year = warTime.get(Calendar.YEAR);
		final int month = warTime.get(Calendar.MONTH) + 1;
		final int day = warTime.get(Calendar.DATE);
		final int hour = warTime.get(Calendar.HOUR_OF_DAY);
		final int minute = warTime.get(Calendar.MINUTE);
		String[] result;
		if (castleId == L1CastleLocation.OT_CASTLE_ID) {
			result = new String[] { String.valueOf(year),
					String.valueOf(month), String.valueOf(day),
					String.valueOf(hour), String.valueOf(minute) };
		} else {
			result = new String[] { "", String.valueOf(year),
					String.valueOf(month), String.valueOf(day),
					String.valueOf(hour), String.valueOf(minute) };
		}
		return result;
	}

	/** 近衛兵 npcId 對應城堡 id，未知回 0（原分派順序）。 */
	public static int guardCastleId(final int npcId) {
		if (npcId == 60514) {
			return L1CastleLocation.KENT_CASTLE_ID;
		} else if (npcId == 60560) {
			return L1CastleLocation.OT_CASTLE_ID;
		} else if (npcId == 60552) {
			return L1CastleLocation.WW_CASTLE_ID;
		} else if ((npcId == 60524) || (npcId == 60525)
				|| (npcId == 60529)) {
			return L1CastleLocation.GIRAN_CASTLE_ID;
		} else if (npcId == 70857) {
			return L1CastleLocation.HEINE_CASTLE_ID;
		} else if ((npcId == 60530) || (npcId == 60531)) {
			return L1CastleLocation.DOWA_CASTLE_ID;
		} else if ((npcId == 60533) || (npcId == 60534)) {
			return L1CastleLocation.ADEN_CASTLE_ID;
		} else if (npcId == 81156) {
			return L1CastleLocation.DIAD_CASTLE_ID;
		}
		return 0;
	}

	/** 近衛兵 npcId 對應 htmlid，未知回 null。 */
	public static String guardHtmlId(final int npcId) {
		switch (guardCastleId(npcId)) {
		case L1CastleLocation.KENT_CASTLE_ID:
			return "ktguard7";
		case L1CastleLocation.OT_CASTLE_ID:
			return "orcguard7";
		case L1CastleLocation.WW_CASTLE_ID:
			return "wdguard7";
		case L1CastleLocation.GIRAN_CASTLE_ID:
			return "grguard7";
		case L1CastleLocation.HEINE_CASTLE_ID:
			return "heguard7";
		case L1CastleLocation.DOWA_CASTLE_ID:
			return "dcguard7";
		case L1CastleLocation.ADEN_CASTLE_ID:
			return "adguard7";
		case L1CastleLocation.DIAD_CASTLE_ID:
			return "dfguard3";
		default:
			return null;
		}
	}

	/** askwartime：已知近衛兵才寫 htmldata/htmlid。 */
	public static void askWarTime(final L1NpcInstance npc,
			final NpcActionContext ctx) {
		final int npcId = npc.getNpcTemplate().get_npcId();
		final String htmlId = guardHtmlId(npcId);
		if (htmlId != null) {
			ctx.htmldata = makeWarTimeStrings(guardCastleId(npcId));
			ctx.htmlid = htmlId;
		}
	}
}
