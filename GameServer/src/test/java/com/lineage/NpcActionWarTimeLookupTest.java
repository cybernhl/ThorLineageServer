package com.lineage;

import java.util.Calendar;

import com.lineage.server.clientpackets.NpcActionWarTime;
import com.lineage.server.model.L1CastleLocation;

/**
 * NpcActionWarTimeLookupTest 攻城時間查找邊界測試
 * （無 DB/server，CI 直接執行）：未載入城堡表時
 * makeWarTimeStrings 查無回 null，格式化行為不變。
 */
public class NpcActionWarTimeLookupTest {

	private static int failures = 0;

	private static void check(final String name, final long actual,
			final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected
					+ " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		check("unknownCastleNull",
				NpcActionWarTime.makeWarTimeStrings(99999) == null ? 1 : 0, 1);
		check("zeroCastleNull",
				NpcActionWarTime.makeWarTimeStrings(0) == null ? 1 : 0, 1);
		check("kentUnloadedNull", NpcActionWarTime
				.makeWarTimeStrings(L1CastleLocation.KENT_CASTLE_ID) == null ? 1 : 0, 1);

		final Calendar cal = Calendar.getInstance();
		cal.set(2026, Calendar.DECEMBER, 20, 20, 30, 0);
		final String[] ot = NpcActionWarTime.formatWarTimeStrings(
				L1CastleLocation.OT_CASTLE_ID, cal);
		check("otLength", ot.length, 5);
		check("otYear", Long.parseLong(ot[0]), 2026);
		check("otMonthPlusOne", Long.parseLong(ot[1]), 12);
		final String[] kent = NpcActionWarTime.formatWarTimeStrings(
				L1CastleLocation.KENT_CASTLE_ID, cal);
		check("kentLength", kent.length, 6);
		check("kentFirstEmpty", kent[0].isEmpty() ? 1 : 0, 1);
		check("kentHour", Long.parseLong(kent[4]), 20);

		if (failures > 0) {
			System.out.println("NpcActionWarTimeLookupTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionWarTimeLookupTest PASS");
	}
}
