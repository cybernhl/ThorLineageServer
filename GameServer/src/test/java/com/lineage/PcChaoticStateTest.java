package com.lineage;

import com.lineage.server.model.PcChaoticState;

/** PcChaoticState 混亂旗標邊界測試（無 DB/server，CI 直接執行）。 */
public class PcChaoticStateTest {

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
		final PcChaoticState s = new PcChaoticState();

		check("initChaotic", s.isCHAOTIC(), false);
		s.setCHAOTIC(true);
		check("chaoticSetTrue", s.isCHAOTIC(), true);
		s.setCHAOTIC(true);
		check("chaoticSetTrueAgain", s.isCHAOTIC(), true);
		s.setCHAOTIC(false);
		check("chaoticSetFalse", s.isCHAOTIC(), false);

		final PcChaoticState other = new PcChaoticState();
		other.setCHAOTIC(true);
		check("instanceIndependent", s.isCHAOTIC(), false);
		check("instanceIndependentOther", other.isCHAOTIC(), true);

		if (failures > 0) {
			System.out.println("PcChaoticStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcChaoticStateTest PASS");
	}
}
