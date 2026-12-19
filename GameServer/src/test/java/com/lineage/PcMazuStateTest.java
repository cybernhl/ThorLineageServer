package com.lineage;

import com.lineage.server.model.PcMazuState;

/** PcMazuState 媽祖祝福狀態邊界測試（無 DB/server，CI 直接執行）。 */
public class PcMazuStateTest {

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
		final PcMazuState s = new PcMazuState();

		check("initMazu", s.is_mazu(), false);
		check("initTime", s.get_mazu_time(), 0);

		s.set_mazu(true);
		s.set_mazu_time(1234567L);
		check("mazuOn", s.is_mazu(), true);
		check("time", s.get_mazu_time(), 1234567L);

		// 到期清理路徑（C_Windows）：time=0、flag=false，兩欄獨立
		s.set_mazu_time(0);
		check("timeCleared", s.get_mazu_time(), 0);
		check("flagStillOn", s.is_mazu(), true);
		s.set_mazu(false);
		check("mazuOff", s.is_mazu(), false);

		// 原值存取無夾取
		s.set_mazu_time(-1L);
		check("negativeRaw", s.get_mazu_time(), -1L);
		check("flagIndependent", s.is_mazu(), false);

		if (failures > 0) {
			System.out.println("PcMazuStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcMazuStateTest PASS");
	}
}
