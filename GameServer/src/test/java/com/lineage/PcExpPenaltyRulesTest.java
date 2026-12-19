package com.lineage;

import com.lineage.server.model.PcExpPenaltyRules;

/** PcExpPenaltyRules 經驗懲罰/恢復比率邊界測試（無 DB/server，CI 直接執行）。 */
public class PcExpPenaltyRulesTest {

	private static int failures = 0;
	private static final long NEED = 1000000L;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " exp=" + actual);
		}
	}

	public static void main(final String[] args) {
		// 死亡懲罰：1-10 無、11-44 10%、45-49 遞減、50+ 5%
		check("deathLv1", PcExpPenaltyRules.deathPenaltyExp(1, NEED), 0);
		check("deathLv10", PcExpPenaltyRules.deathPenaltyExp(10, NEED), 0);
		check("deathLv11", PcExpPenaltyRules.deathPenaltyExp(11, NEED), 100000);
		check("deathLv44", PcExpPenaltyRules.deathPenaltyExp(44, NEED), 100000);
		check("deathLv45", PcExpPenaltyRules.deathPenaltyExp(45, NEED), 90000);
		check("deathLv46", PcExpPenaltyRules.deathPenaltyExp(46, NEED), 80000);
		check("deathLv47", PcExpPenaltyRules.deathPenaltyExp(47, NEED), 70000);
		check("deathLv48", PcExpPenaltyRules.deathPenaltyExp(48, NEED), 60000);
		check("deathLv49", PcExpPenaltyRules.deathPenaltyExp(49, NEED), 50000);
		check("deathLv50", PcExpPenaltyRules.deathPenaltyExp(50, NEED), 50000);
		check("deathLv80", PcExpPenaltyRules.deathPenaltyExp(80, NEED), 50000);

		// 經驗恢復：1-44 5%（低等級也有，與懲罰表不同）、45-49 遞減、50+ 2.5%
		check("resLv1", PcExpPenaltyRules.resExpAmount(1, NEED), 50000);
		check("resLv10", PcExpPenaltyRules.resExpAmount(10, NEED), 50000);
		check("resLv44", PcExpPenaltyRules.resExpAmount(44, NEED), 50000);
		check("resLv45", PcExpPenaltyRules.resExpAmount(45, NEED), 45000);
		check("resLv46", PcExpPenaltyRules.resExpAmount(46, NEED), 40000);
		check("resLv47", PcExpPenaltyRules.resExpAmount(47, NEED), 35000);
		check("resLv48", PcExpPenaltyRules.resExpAmount(48, NEED), 30000);
		check("resLv49", PcExpPenaltyRules.resExpAmount(49, NEED), 25000);
		check("resLv50", PcExpPenaltyRules.resExpAmount(50, NEED), 25000);

		// 截斷行為：needExp 非整除時 (long) 截斷，不四捨五入
		check("deathTruncate", PcExpPenaltyRules.deathPenaltyExp(45, 999), 89);
		check("resTruncate", PcExpPenaltyRules.resExpAmount(49, 999), 24);
		check("needZero", PcExpPenaltyRules.deathPenaltyExp(45, 0), 0);

		if (failures > 0) {
			System.out.println("PcExpPenaltyRulesTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcExpPenaltyRulesTest PASS");
	}
}
