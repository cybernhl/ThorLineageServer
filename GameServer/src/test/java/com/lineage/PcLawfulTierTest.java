package com.lineage;

import com.lineage.server.model.PcLawfulTier;

/** PcLawfulTier 區間邊界測試（無 DB/server，CI 直接執行）。 */
public class PcLawfulTierTest {

	private static int failures = 0;

	private static void check(final int lawful, final int expected) {
		final int actual = PcLawfulTier.tier(lawful);
		if (expected != actual) {
			failures++;
			System.out.println("FAIL lawful=" + lawful + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok lawful=" + lawful + " tier=" + actual);
		}
	}

	public static void main(final String[] args) {
		check(9999, PcLawfulTier.NONE);
		check(10000, PcLawfulTier.JUSTICE_L1);
		check(19999, PcLawfulTier.JUSTICE_L1);
		check(20000, PcLawfulTier.JUSTICE_L2);
		check(29999, PcLawfulTier.JUSTICE_L2);
		check(30000, PcLawfulTier.JUSTICE_L3);
		check(39999, PcLawfulTier.JUSTICE_L3);
		check(40000, PcLawfulTier.NONE);
		check(0, PcLawfulTier.NONE);
		check(-9999, PcLawfulTier.NONE);
		check(-10000, PcLawfulTier.EVIL_L1);
		check(-19999, PcLawfulTier.EVIL_L1);
		check(-20000, PcLawfulTier.EVIL_L2);
		check(-29999, PcLawfulTier.EVIL_L2);
		check(-30000, PcLawfulTier.EVIL_L3);
		check(-39999, PcLawfulTier.EVIL_L3);
		check(-40000, PcLawfulTier.NONE);
		check(32767, PcLawfulTier.JUSTICE_L3);
		check(-32768, PcLawfulTier.EVIL_L3);

		if (failures > 0) {
			System.out.println("PcLawfulTierTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcLawfulTierTest PASS");
	}
}
