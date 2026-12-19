package com.lineage;

import com.lineage.server.model.PcCraftState;

/** PcCraftState 合成相關邊界測試（無 DB/server，CI 直接執行）。 */
public class PcCraftStateTest {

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

	private static void checkStr(final String name, final String actual, final String expected) {
		final boolean ok = (expected == null) ? (actual == null) : expected.equals(actual);
		check(name, ok ? 1 : 0, 1);
	}

	public static void main(final String[] args) {
		final PcCraftState s = new PcCraftState();

		check("initFwgj", s.get_fwgj(), 0);
		checkStr("initCraftkeyNull", s.get_craftkey(), null);

		s.set_fwgj(5);
		check("fwgjSet", s.get_fwgj(), 5);
		s.set_fwgj(0);
		check("fwgjBackToZero", s.get_fwgj(), 0);
		s.set_fwgj(-2);
		check("fwgjNegativeNoClamp", s.get_fwgj(), -2);

		s.set_craftkey("key1");
		checkStr("craftkeySet", s.get_craftkey(), "key1");
		s.set_craftkey("");
		checkStr("craftkeyEmpty", s.get_craftkey(), "");
		s.set_craftkey(null);
		checkStr("craftkeyBackToNull", s.get_craftkey(), null);

		check("fwgjIndependent", s.get_fwgj(), -2);
		final PcCraftState other = new PcCraftState();
		checkStr("instanceIndependent", other.get_craftkey(), null);


		if (failures > 0) {
			System.out.println("PcCraftStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcCraftStateTest PASS");
	}
}
