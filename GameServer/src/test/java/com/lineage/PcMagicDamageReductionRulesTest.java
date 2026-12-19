package com.lineage;

import com.lineage.server.model.PcMagicDamageReductionRules;

/** PcMagicDamageReductionRules 連續魔法減傷表邊界測試（無 DB/server，CI 直接執行）。 */
public class PcMagicDamageReductionRulesTest {

	private static int failures = 0;

	private static void check(final String name, final double actual, final double expected) {
		if (Math.abs(actual - expected) > 0.000001) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		// load() 前表為空：任何 interval 傷害原樣（既有行為）
		check("beforeLoad2000", PcMagicDamageReductionRules.reduce(100.0, 2000), 100.0);
		check("beforeLoad1", PcMagicDamageReductionRules.reduce(100.0, 1), 100.0);

		PcMagicDamageReductionRules.load();

		// 表值：2000..1901 -> 96.67%，每跨 100ms 門檻少 3.33%
		check("interval2000", PcMagicDamageReductionRules.reduce(100.0, 2000), 96.67);
		check("interval1999", PcMagicDamageReductionRules.reduce(100.0, 1999), 96.67);
		check("interval1901", PcMagicDamageReductionRules.reduce(100.0, 1901), 96.67);
		check("interval1900", PcMagicDamageReductionRules.reduce(100.0, 1900), 93.34);
		check("interval1000", PcMagicDamageReductionRules.reduce(100.0, 1000), 63.37);
		check("interval101", PcMagicDamageReductionRules.reduce(100.0, 101), 36.73);
		check("interval100", PcMagicDamageReductionRules.reduce(100.0, 100), 33.40);
		check("interval99", PcMagicDamageReductionRules.reduce(100.0, 99), 33.40);
		check("interval1", PcMagicDamageReductionRules.reduce(100.0, 1), 33.40);

		// 查無值原樣：0、負值、>2000
		check("interval0", PcMagicDamageReductionRules.reduce(100.0, 0), 100.0);
		check("intervalNegative", PcMagicDamageReductionRules.reduce(100.0, -500), 100.0);
		check("interval2001", PcMagicDamageReductionRules.reduce(100.0, 2001), 100.0);
		check("intervalHuge", PcMagicDamageReductionRules.reduce(100.0, 999999999L), 100.0);

		// 負傷害（回復）原樣，不套表也不夾 0
		check("negativeDamage", PcMagicDamageReductionRules.reduce(-50.0, 100), -50.0);
		check("zeroDamage", PcMagicDamageReductionRules.reduce(0.0, 100), 0.0);
		check("scaledDamage", PcMagicDamageReductionRules.reduce(200.0, 100), 66.80);

		if (failures > 0) {
			System.out.println("PcMagicDamageReductionRulesTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcMagicDamageReductionRulesTest PASS");
	}
}
