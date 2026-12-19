package com.lineage;

import com.lineage.server.model.PcOleLocState;

/** PcOleLocState 移動前座標暫存邊界測試（無 DB/server，CI 直接執行）。 */
public class PcOleLocStateTest {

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
		final PcOleLocState s = new PcOleLocState();

		check("initOleLocX", s.getOleLocX(), 0);
		check("initOleLocY", s.getOleLocY(), 0);

		s.setOleLocX(32768);
		check("oleLocXSet", s.getOleLocX(), 32768);
		s.setOleLocY(32769);
		check("oleLocYSet", s.getOleLocY(), 32769);
		s.setOleLocX(-1);
		check("oleLocXNegativeNoClamp", s.getOleLocX(), -1);
		s.setOleLocY(0);
		check("oleLocYBackToZero", s.getOleLocY(), 0);

		check("xIndependentOfY", s.getOleLocX(), -1);
		final PcOleLocState other = new PcOleLocState();
		check("instanceIndependent", other.getOleLocX(), 0);

		if (failures > 0) {
			System.out.println("PcOleLocStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcOleLocStateTest PASS");
	}
}
