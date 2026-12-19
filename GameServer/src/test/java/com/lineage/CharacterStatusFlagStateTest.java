package com.lineage;

import com.lineage.server.model.CharacterStatusFlagState;

/** CharacterStatusFlagStateTest 角色狀態旗標邊界測試（無 DB/server，CI 直接執行）。 */
public class CharacterStatusFlagStateTest {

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

	public static void main(final String[] args) {
		final CharacterStatusFlagState s = new CharacterStatusFlagState();

		checkBool("initPoisonNull", s.getPoison() == null, true);
		checkBool("initSleeped", s.isSleeped(), false);
		checkBool("initParalyzed", s.isParalyzed(), false);
		checkBool("initSkillDelay", s.isSkillDelay(), false);
		check("initGongji", s.getGongji(), 0);
		s.setPoison(null);
		checkBool("poisonNullKept", s.getPoison() == null, true);
		s.setSleeped(true);
		checkBool("sleepedTrue", s.isSleeped(), true);
		s.setSleeped(false);
		checkBool("sleepedFalse", s.isSleeped(), false);
		s.setParalyzed(true);
		checkBool("paralyzedTrue", s.isParalyzed(), true);
		s.setSkillDelay(true);
		checkBool("skillDelayTrue", s.isSkillDelay(), true);
		s.setGongji(1);
		check("gongji1", s.getGongji(), 1);
		s.setGongji(-7);
		check("gongjiNegativeKept", s.getGongji(), -7);

		final CharacterStatusFlagState other = new CharacterStatusFlagState();
		checkBool("independenceSleeped", other.isSleeped(), false);
		check("independenceGongji", other.getGongji(), 0);

		if (failures > 0) {
			System.out.println("CharacterStatusFlagStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CharacterStatusFlagStateTest PASS");
	}
}
