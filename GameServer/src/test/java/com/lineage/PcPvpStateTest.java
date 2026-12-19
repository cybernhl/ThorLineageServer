package com.lineage;

import com.lineage.server.model.PcPvpState;

/** PcPvpState PVP 旗標邊界測試（無 DB/server，CI 直接執行）。 */
public class PcPvpStateTest {

	private static int failures = 0;

	private static void check(final String name, final boolean actual, final boolean expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcPvpState s = new PcPvpState();

		check("initPvp", s.isPVP(), false);
		s.setPVP(true);
		check("pvpSetTrue", s.isPVP(), true);
		s.setPVP(true);
		check("pvpSetTrueAgain", s.isPVP(), true);
		s.setPVP(false);
		check("pvpSetFalse", s.isPVP(), false);

		final PcPvpState other = new PcPvpState();
		other.setPVP(true);
		check("instanceIndependent", s.isPVP(), false);
		check("instanceIndependentOther", other.isPVP(), true);

		if (failures > 0) {
			System.out.println("PcPvpStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcPvpStateTest PASS");
	}
}
