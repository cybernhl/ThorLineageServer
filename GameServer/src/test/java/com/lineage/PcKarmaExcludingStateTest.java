package com.lineage;

import com.lineage.server.model.PcKarmaExcludingState;

/** PcKarmaExcludingStateTest 業力/拒絕清單邊界測試（無 DB/server，CI 直接執行）。 */
public class PcKarmaExcludingStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	private static void checkBool(final String name, final boolean actual, final boolean expected) {
		check(name, actual ? 1 : 0, expected ? 1 : 0);
	}

	public static void main(final String[] args) {
		final PcKarmaExcludingState s = new PcKarmaExcludingState();

		check("initKarma", s.getKarma(), 0);
		check("initKarmaLevel", s.getKarmaLevel(), 0);
		check("initKarmaPercent", s.getKarmaPercent(), 0);
		checkBool("excludingListNonNull", s.getExcludingList() != null, true);
		checkBool("excludingListIdentity", s.getExcludingList() == s.getExcludingList(), true);

		s.setKarma(10000);
		check("karmaSet", s.getKarma(), 10000);
		check("karmaLevelAt10000", s.getKarmaLevel(), 1);
		s.addKarma(10000);
		check("karmaAdd", s.getKarma(), 20000);
		check("karmaLevelAt20000", s.getKarmaLevel(), 2);
		s.setKarma(99999999);
		check("karmaClampHigh", s.getKarma(), 15500000);
		s.setKarma(-99999999);
		check("karmaClampLow", s.getKarma(), -15500000);
		check("karmaLevelNegative", s.getKarmaLevel(), -8);

		final PcKarmaExcludingState other = new PcKarmaExcludingState();
		check("instanceKarmaIndependent", other.getKarma(), 0);
		checkBool("instanceExcludingIndependent", other.getExcludingList() != s.getExcludingList(), true);


		if (failures > 0) {
			System.out.println("PcKarmaExcludingStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcKarmaExcludingStateTest PASS");
	}
}
