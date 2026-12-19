package com.lineage;

import com.lineage.server.model.PcChangeTrackState;

/** PcChangeTrackState Lawful/EXP 變更追蹤邊界測試（無 DB/server，CI 直接執行）。 */
public class PcChangeTrackStateTest {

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
		final PcChangeTrackState s = new PcChangeTrackState();

		check("initLawfulo", s.getLawfulo(), 0);
		check("initExpo", s.getExpo(), 0);

		// 初始 0 與傳入 0 相同：不算變更
		check("lawfulZeroUnchanged", s.markLawfulChanged(0), false);
		check("expZeroUnchanged", s.markExpChanged(0L), false);

		check("lawfulChanged", s.markLawfulChanged(1000), true);
		check("lawfuloUpdated", s.getLawfulo(), 1000);
		check("lawfulSameUnchanged", s.markLawfulChanged(1000), false);
		check("lawfulNegativeChanged", s.markLawfulChanged(-30000), true);
		check("lawfuloNegative", s.getLawfulo(), -30000);

		check("expChanged", s.markExpChanged(1234567890123L), true);
		check("expoUpdated", s.getExpo(), 1234567890123L);
		check("expSameUnchanged", s.markExpChanged(1234567890123L), false);
		check("expBackToZeroChanged", s.markExpChanged(0L), true);
		check("expoZero", s.getExpo(), 0);

		// 兩欄獨立
		check("lawfulIndependent", s.getLawfulo(), -30000);
		final PcChangeTrackState other = new PcChangeTrackState();
		check("instanceIndependent", other.getLawfulo(), 0);
		check("instanceIndependentExp", other.getExpo(), 0);

		if (failures > 0) {
			System.out.println("PcChangeTrackStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcChangeTrackStateTest PASS");
	}
}
