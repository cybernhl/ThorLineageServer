package com.lineage;

import com.lineage.server.model.PcOtherState;

/** PcOtherState 其他經驗/名稱邊界測試（無 DB/server，CI 直接執行）。 */
public class PcOtherStateTest {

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
		final PcOtherState s = new PcOtherState();

		check("initOtherExpByItem", s.getOtherExpByItem(), 0);
		checkStr("initOtherNameNull", s.getOtherName(), null);

		s.setOtherExpByItem(30);
		check("otherExpSet", s.getOtherExpByItem(), 30);
		s.setOtherExpByItem(999);
		check("otherExpOver100NoClamp", s.getOtherExpByItem(), 999);
		s.setOtherExpByItem(-10);
		check("otherExpNegativeNoClamp", s.getOtherExpByItem(), -10);

		s.setOtherName("abc");
		checkStr("otherNameSet", s.getOtherName(), "abc");
		s.setOtherName("");
		checkStr("otherNameEmpty", s.getOtherName(), "");
		s.setOtherName(null);
		checkStr("otherNameBackToNull", s.getOtherName(), null);

		check("expIndependent", s.getOtherExpByItem(), -10);
		final PcOtherState other = new PcOtherState();
		check("instanceIndependent", other.getOtherExpByItem(), 0);


		if (failures > 0) {
			System.out.println("PcOtherStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcOtherStateTest PASS");
	}
}
