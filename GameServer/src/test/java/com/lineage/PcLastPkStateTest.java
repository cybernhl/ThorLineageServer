package com.lineage;

import java.sql.Timestamp;

import com.lineage.server.model.PcLastPkState;

/** PcLastPkState 最終 PK 時間邊界測試（無 DB/server，CI 直接執行）。 */
public class PcLastPkStateTest {

	private static int failures = 0;

	private static void check(final String name, final boolean actual, final boolean expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcLastPkState s = new PcLastPkState();
		final long hour = 3600L * 1000L;

		check("initLastPkNull", s.getLastPk() == null, true);
		check("initLastPkForElfNull", s.getLastPkForElf() == null, true);
		check("wantedNullFalse", s.isWanted(1000000L), false);
		check("wantedForElfNullFalse", s.isWantedForElf(1000000L), false);

		// 一般：門檻 1 小時，嚴格大於才到期
		s.setLastPk(new Timestamp(0L));
		check("lastPkSameTime", s.getLastPk().getTime(), 0);
		check("wantedWithinHour", s.isWanted(hour - 1), true);
		check("wantedExactlyHourStillWanted", s.isWanted(hour), true);
		check("wantedOverHourExpired", s.isWanted(hour + 1), false);
		check("lastPkClearedOnExpire", s.getLastPk() == null, true);
		check("wantedAfterClearFalse", s.isWanted(hour + 2), false);

		// 精靈：門檻 24 小時
		s.setLastPkForElf(new Timestamp(0L));
		check("elfWantedWithinDay", s.isWantedForElf(24 * hour - 1), true);
		check("elfWantedExactlyDayStillWanted", s.isWantedForElf(24 * hour), true);
		check("elfWantedOverDayExpired", s.isWantedForElf(24 * hour + 1), false);
		check("elfLastPkClearedOnExpire", s.getLastPkForElf() == null, true);

		// 兩欄獨立：一般到期不影響精靈
		s.setLastPk(new Timestamp(0L));
		s.setLastPkForElf(new Timestamp(0L));
		check("independentExpire", s.isWanted(hour + 1), false);
		check("independentElfStillWanted", s.isWantedForElf(hour + 1), true);

		// 無參數 setter 設為現在時刻（非 null 且接近現在）
		s.setLastPk();
		check("setLastPkNowNotNull", s.getLastPk() != null, true);
		check("setLastPkNowWanted", s.isWanted(System.currentTimeMillis()), true);
		s.setLastPkForElf();
		check("setLastPkForElfNowNotNull", s.getLastPkForElf() != null, true);

		final PcLastPkState other = new PcLastPkState();
		check("instanceIndependent", other.getLastPk() == null, true);

		if (failures > 0) {
			System.out.println("PcLastPkStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcLastPkStateTest PASS");
	}
}
