package com.lineage;

import java.util.Calendar;
import java.util.GregorianCalendar;

import com.lineage.server.clientpackets.NpcActionWarTime;
import com.lineage.server.model.L1CastleLocation;

/** NpcActionWarTimeTest 攻城時間格式化邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcActionWarTimeTest {

	private static int failures = 0;

	private static void check(final String name, final String actual,
			final String expected) {
		if (!expected.equals(actual)) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected
					+ " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	private static void checkLen(final String name, final String[] actual,
			final int expected) {
		check(name, String.valueOf(actual.length), String.valueOf(expected));
	}

	public static void main(final String[] args) {
		final Calendar cal = new GregorianCalendar(2026, Calendar.JANUARY,
				5, 9, 7, 0);
		final String[] ot = NpcActionWarTime.formatWarTimeStrings(
				L1CastleLocation.OT_CASTLE_ID, cal);
		checkLen("otLen", ot, 5);
		check("otYear", ot[0], "2026");
		check("otMonthPlusOne", ot[1], "1");
		check("otDay", ot[2], "5");
		check("otHour", ot[3], "9");
		check("otMinute", ot[4], "7");

		final Calendar dec = new GregorianCalendar(2027, Calendar.DECEMBER,
				31, 23, 59, 0);
		final String[] other = NpcActionWarTime.formatWarTimeStrings(1, dec);
		checkLen("otherLen", other, 6);
		check("otherHeadEmpty", other[0], "");
		check("otherYear", other[1], "2027");
		check("otherMonth12", other[2], "12");
		check("otherDay", other[3], "31");
		check("otherHour", other[4], "23");
		check("otherMinute", other[5], "59");

		if (failures > 0) {
			System.out.println("NpcActionWarTimeTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionWarTimeTest PASS");
	}
}
