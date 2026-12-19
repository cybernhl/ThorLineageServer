package com.lineage;

import com.lineage.server.model.PcTempCharGfxState;

/** PcTempCharGfxState 死亡時外型邊界測試（無 DB/server，CI 直接執行）。 */
public class PcTempCharGfxStateTest {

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
		final PcTempCharGfxState s = new PcTempCharGfxState();

		check("initTempCharGfxAtDead", s.getTempCharGfxAtDead(), 0);

		s.setTempCharGfxAtDead(1234);
		check("gfxSet", s.getTempCharGfxAtDead(), 1234);
		s.setTempCharGfxAtDead(0);
		check("gfxBackToZero", s.getTempCharGfxAtDead(), 0);
		s.setTempCharGfxAtDead(-1);
		check("gfxNegativeNoClamp", s.getTempCharGfxAtDead(), -1);

		final PcTempCharGfxState other = new PcTempCharGfxState();
		check("instanceIndependent", other.getTempCharGfxAtDead(), 0);


		if (failures > 0) {
			System.out.println("PcTempCharGfxStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcTempCharGfxStateTest PASS");
	}
}
