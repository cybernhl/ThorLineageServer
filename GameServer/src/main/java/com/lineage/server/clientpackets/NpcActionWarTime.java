package com.lineage.server.clientpackets;

import java.util.Calendar;

import com.lineage.server.model.L1CastleLocation;

/**
 * NPC 對話攻城時間字串格式化（實體拆解第一百零三輪自
 * C_NPCAction 抽出，純 helper 先行第二輪）。城堡查找
 * （CastleReading 全域）與 null 回傳留呼叫端；此處只做
 * 逐字格式化：OT 城 5 欄、其他城首欄空字串共 6 欄，
 * 月份 +1。makeUbInfoStrings 碰 UBTable 全域，不抽。
 */
public final class NpcActionWarTime {

	private NpcActionWarTime() {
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
