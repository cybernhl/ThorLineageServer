package com.lineage;

import com.lineage.server.model.PcFightClanState;

/** PcFightClanState 決鬥/呼喚盟友邊界測試（無 DB/server，CI 直接執行）。 */
public class PcFightClanStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcFightClanState s = new PcFightClanState();

		check("initFightId", s.getFightId(), 0);
		check("initCallClanId", s.getCallClanId(), 0);
		check("initCallClanHeading", s.getCallClanHeading(), 0);

		s.setFightId(100001);
		check("fightIdSet", s.getFightId(), 100001);
		s.setFightId(0);
		check("fightIdClear", s.getFightId(), 0);
		s.setFightId(-1);
		check("fightIdNegativeNoClamp", s.getFightId(), -1);

		s.setCallClanId(200002);
		check("callClanIdSet", s.getCallClanId(), 200002);
		s.setCallClanHeading(7);
		check("callClanHeadingSet", s.getCallClanHeading(), 7);
		s.setCallClanHeading(99);
		check("callClanHeadingNoRangeCheck", s.getCallClanHeading(), 99);
		s.setCallClanHeading(-3);
		check("callClanHeadingNegativeNoClamp", s.getCallClanHeading(), -3);

		check("fightIndependent", s.getFightId(), -1);
		final PcFightClanState other = new PcFightClanState();
		check("instanceIndependent", other.getCallClanId(), 0);

		if (failures > 0) {
			System.out.println("PcFightClanStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcFightClanStateTest PASS");
	}
}
