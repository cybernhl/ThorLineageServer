package com.lineage;

import com.lineage.server.model.PcRegenRules;

/** PcRegenRules 邊界值測試（無 DB/server，CI 直接執行）。 */
public class PcRegenRulesTest {

	private static int failures = 0;

	private static void check(final String name, final Object expected, final Object actual) {
		if (!expected.equals(actual)) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " = " + actual);
		}
	}

	public static void main(final String[] args) {
		// hpRegenMax: lvlTable[level capped 10]-1 <<2; knight>=30 -> index10
		check("maxLv1", 120, PcRegenRules.hpRegenMax(1, false));
		check("maxLv10", 12, PcRegenRules.hpRegenMax(10, false));
		check("maxLv50NonKnight", 12, PcRegenRules.hpRegenMax(50, false));
		check("maxLv30Knight", 8, PcRegenRules.hpRegenMax(30, true));
		check("maxLv29Knight", 12, PcRegenRules.hpRegenMax(29, true));
		// isRegenHp
		check("hpInactive", false, PcRegenRules.isRegenHp(false, true, false, 999, 50, true, 0, 10));
		check("hpBuffBypassesWeightFood", true, PcRegenRules.isRegenHp(true, true, false, 8, 30, true, 999, 0));
		check("hpOverweight", false, PcRegenRules.isRegenHp(true, false, false, 999, 50, false, 120, 10));
		check("hpHungry", false, PcRegenRules.isRegenHp(true, false, false, 999, 50, false, 0, 2));
		check("hpAtThreshold", true, PcRegenRules.isRegenHp(true, false, false, 12, 50, false, 119, 3));
		check("hpBelowThreshold", false, PcRegenRules.isRegenHp(true, false, false, 11, 50, false, 0, 10));
		// isRegenMp threshold 64
		check("mpInactive", false, PcRegenRules.isRegenMp(false, false, false, 999, 0, 10));
		check("mpBuffBypasses", true, PcRegenRules.isRegenMp(true, false, true, 64, 999, 0));
		check("mpOverweight", false, PcRegenRules.isRegenMp(true, false, false, 64, 120, 10));
		check("mpHungry", false, PcRegenRules.isRegenMp(true, false, false, 64, 0, 2));
		check("mpAtThreshold", true, PcRegenRules.isRegenMp(true, false, false, 64, 119, 3));
		check("mpBelow", false, PcRegenRules.isRegenMp(true, false, false, 63, 0, 10));

		if (failures > 0) {
			System.out.println("PcRegenRulesTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcRegenRulesTest PASS");
	}
}
