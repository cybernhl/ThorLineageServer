package com.lineage;

import com.lineage.server.model.PcGuardianState;

/** PcGuardianState 正義/邪惡守護旗標邊界測試（無 DB/server，CI 直接執行）。 */
public class PcGuardianStateTest {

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
		final PcGuardianState s = new PcGuardianState();

		check("initIndex", s.guardianIndex(), -1);
		check("initClear", s.clearFirstActive(), -1);
		check("initJl1", s.isJl1(), false);
		check("initEl3", s.isEl3(), false);

		s.setJl1(true);
		check("jl1Index", s.guardianIndex(), 0);
		s.setJl1(false);
		s.setJl2(true);
		check("jl2Index", s.guardianIndex(), 1);
		s.setJl2(false);
		s.setJl3(true);
		check("jl3Index", s.guardianIndex(), 2);
		s.setJl3(false);
		s.setEl1(true);
		check("el1Index", s.guardianIndex(), 3);
		s.setEl1(false);
		s.setEl2(true);
		check("el2Index", s.guardianIndex(), 4);
		s.setEl2(false);
		s.setEl3(true);
		check("el3Index", s.guardianIndex(), 5);

		// 優先序：多旗標同時 true，jl 先於 el、低階先於高階
		s.setJl3(true);
		s.setJl1(true);
		check("priorityJl1", s.guardianIndex(), 0);
		// clearFirstActive 一次只清一個（else-if 鏈既有行為）
		check("clearJl1", s.clearFirstActive(), 0);
		check("jl1Cleared", s.isJl1(), false);
		check("jl3Still", s.isJl3(), true);
		check("el3Still", s.isEl3(), true);
		check("nextIndexJl3", s.guardianIndex(), 2);
		check("clearJl3", s.clearFirstActive(), 2);
		check("clearEl3", s.clearFirstActive(), 5);
		check("clearNone", s.clearFirstActive(), -1);
		check("finalIndex", s.guardianIndex(), -1);

		if (failures > 0) {
			System.out.println("PcGuardianStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcGuardianStateTest PASS");
	}
}
