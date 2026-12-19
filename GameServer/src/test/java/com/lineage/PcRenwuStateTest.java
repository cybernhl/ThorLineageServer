package com.lineage;

import com.lineage.server.model.PcRenwuState;

/** PcRenwuState 任務計數邊界測試（無 DB/server，CI 直接執行）。 */
public class PcRenwuStateTest {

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
		final PcRenwuState s = new PcRenwuState();

		check("init1", s.getrenwu1(), 0);
		check("init2", s.getrenwu2(), 0);
		check("init3", s.getrenwu3(), 0);
		check("init4", s.getrenwu4(), 0);
		// 無 setrenwu5（既有不對稱鎖定）：恆 0
		check("init5NoSetter", s.getrenwu5(), 0);

		s.setrenwu1(11);
		s.setrenwu2(22);
		s.setrenwu3(33);
		s.setrenwu4(44);
		check("set1", s.getrenwu1(), 11);
		check("set2", s.getrenwu2(), 22);
		check("set3", s.getrenwu3(), 33);
		check("set4", s.getrenwu4(), 44);
		check("still5", s.getrenwu5(), 0);

		// 原值存取無夾取、五欄獨立
		s.setrenwu1(-5);
		check("negativeRaw", s.getrenwu1(), -5);
		check("independent2", s.getrenwu2(), 22);
		s.setrenwu4(0);
		check("reset4", s.getrenwu4(), 0);
		check("independent3", s.getrenwu3(), 33);

		if (failures > 0) {
			System.out.println("PcRenwuStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcRenwuStateTest PASS");
	}
}
