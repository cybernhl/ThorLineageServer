package com.lineage;

import java.util.Calendar;
import java.util.TimeZone;

import com.lineage.server.clientpackets.NpcActionHouseTax;

/** NpcActionHouseTaxTest 稅期計算邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcActionHouseTaxTest {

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

	private static Calendar base() {
		final Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Taipei"));
		cal.set(2026, Calendar.DECEMBER, 20, 13, 45, 30);
		cal.set(Calendar.MILLISECOND, 123);
		return cal;
	}

	public static void main(final String[] args) {
		Calendar cal = NpcActionHouseTax.taxDeadline(base(), 10);
		check("plus10Day", cal.get(Calendar.DAY_OF_MONTH), 30);
		check("plus10Month", cal.get(Calendar.MONTH), Calendar.DECEMBER);
		check("hourKept", cal.get(Calendar.HOUR_OF_DAY), 13);
		check("minuteZero", cal.get(Calendar.MINUTE), 0);
		check("secondZero", cal.get(Calendar.SECOND), 0);
		check("millisKept", cal.get(Calendar.MILLISECOND), 123);

		cal = NpcActionHouseTax.taxDeadline(base(), 0);
		check("plus0Day", cal.get(Calendar.DAY_OF_MONTH), 20);
		check("plus0MinuteZero", cal.get(Calendar.MINUTE), 0);

		cal = NpcActionHouseTax.taxDeadline(base(), 15);
		check("crossMonth", cal.get(Calendar.MONTH), Calendar.JANUARY);
		check("crossMonthDay", cal.get(Calendar.DAY_OF_MONTH), 4);
		check("crossYear", cal.get(Calendar.YEAR), 2027);

		final Calendar same = base();
		check("returnsSameInstance",
				NpcActionHouseTax.taxDeadline(same, 1) == same ? 1 : 0, 1);

		if (failures > 0) {
			System.out.println("NpcActionHouseTaxTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionHouseTaxTest PASS");
	}
}
