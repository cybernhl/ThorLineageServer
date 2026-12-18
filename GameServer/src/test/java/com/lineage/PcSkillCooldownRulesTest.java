package com.lineage;

import com.lineage.server.model.PcSkillCooldownRules;

/** PcSkillCooldownRules 冷卻判定邊界測試（無 DB/server，CI 直接執行）。 */
public class PcSkillCooldownRulesTest {

	private static int failures = 0;

	private static void check(final String name, final boolean actual, final boolean expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + "=" + actual);
		}
	}

	public static void main(final String[] args) {
		check("blocksWhenDelay", PcSkillCooldownRules.blocksSkillUse(true), true);
		check("allowsWhenNoDelay", PcSkillCooldownRules.blocksSkillUse(false), false);
		check("reuseDelayZero", PcSkillCooldownRules.shouldStartReuseDelay(0), false);
		check("reuseDelayOne", PcSkillCooldownRules.shouldStartReuseDelay(1), true);
		check("reuseDelayNegative", PcSkillCooldownRules.shouldStartReuseDelay(-1000), false);
		check("reuseDelayLarge", PcSkillCooldownRules.shouldStartReuseDelay(60000), true);
		check("invisCounterZero", PcSkillCooldownRules.invisDelayActive(0), false);
		check("invisCounterOne", PcSkillCooldownRules.invisDelayActive(1), true);
		check("invisCounterNegative", PcSkillCooldownRules.invisDelayActive(-1), false);
		check("hardDelayMillis", PcSkillCooldownRules.HARD_DELAY_MILLIS == 400, true);
		check("invisDelayMillis", PcSkillCooldownRules.INVIS_DELAY_MILLIS == 3000L, true);

		if (failures > 0) {
			System.out.println("PcSkillCooldownRulesTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcSkillCooldownRulesTest PASS");
	}
}
