package com.lineage.server.clientpackets;

import java.util.Calendar;

import com.lineage.server.datatables.lock.CastleReading;
import com.lineage.server.model.L1CastleLocation;
import com.lineage.server.templates.L1Castle;

/**
 * NPC 對話攻城時間字串格式化（實體拆解第一百零三輪自
 * C_NPCAction 抽出，純 helper 先行第二輪；第一百四十一
 * 輪城堡查找與 null 回傳一併移入 makeWarTimeStrings）。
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
}
