package com.lineage;

import com.lineage.server.model.PcRocksPrisonState;

/** PcRocksPrisonState 限制時間地圖計時邊界測試（無 DB/server，CI 直接執行）。 */
public class PcRocksPrisonStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	private static void check(final String name, final boolean actual, final boolean expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcRocksPrisonState s = new PcRocksPrisonState();

		check("initActive", s.isRocksPrisonActive(), false);
		check("initTime", s.getRocksPrisonTime(), 0);
		check("initTime2", s.getRocksPrisonTime2(), 0);
		check("initTime3", s.getRocksPrisonTime3(), 0);

		s.setRocksPrisonActive(true);
		s.setRocksPrisonTime(3600);
		s.setRocksPrisonTime2(7200);
		s.setRocksPrisonTime3(10800);
		check("active", s.isRocksPrisonActive(), true);
		check("time", s.getRocksPrisonTime(), 3600);
		check("time2", s.getRocksPrisonTime2(), 7200);
		check("time3", s.getRocksPrisonTime3(), 10800);

		// 原值存取無夾取、三計時獨立
		s.setRocksPrisonTime(-1);
		check("negativeRaw", s.getRocksPrisonTime(), -1);
		check("independent2", s.getRocksPrisonTime2(), 7200);
		s.setRocksPrisonTime2(0);
		check("reset2", s.getRocksPrisonTime2(), 0);
		check("independent3", s.getRocksPrisonTime3(), 10800);
		s.setRocksPrisonActive(false);
		check("inactive", s.isRocksPrisonActive(), false);

		if (failures > 0) {
			System.out.println("PcRocksPrisonStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcRocksPrisonStateTest PASS");
	}
}
