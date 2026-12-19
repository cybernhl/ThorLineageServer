package com.lineage;

import com.lineage.server.model.PcInvisDelayState;

/** PcInvisDelayState 隱身延遲計數邊界測試（無 DB/server，CI 直接執行）。 */
public class PcInvisDelayStateTest {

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
		final PcInvisDelayState s = new PcInvisDelayState();

		checkBool("initNotInvisDelay", s.isInvisDelay(), false);

		s.addInvisDelayCounter(1);
		checkBool("afterAddOneActive", s.isInvisDelay(), true);
		s.addInvisDelayCounter(1);
		checkBool("afterAddTwoActive", s.isInvisDelay(), true);
		s.addInvisDelayCounter(-1);
		checkBool("backToOneStillActive", s.isInvisDelay(), true);
		s.addInvisDelayCounter(-1);
		checkBool("backToZeroInactive", s.isInvisDelay(), false);
		s.addInvisDelayCounter(-1);
		checkBool("negativeInactiveNoClamp", s.isInvisDelay(), false);
		s.addInvisDelayCounter(1);
		checkBool("negativePlusOneStillZero", s.isInvisDelay(), false);
		s.addInvisDelayCounter(2);
		checkBool("positiveAgainActive", s.isInvisDelay(), true);

		final PcInvisDelayState other = new PcInvisDelayState();
		checkBool("instanceIndependent", other.isInvisDelay(), false);


		if (failures > 0) {
			System.out.println("PcInvisDelayStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcInvisDelayStateTest PASS");
	}
}
