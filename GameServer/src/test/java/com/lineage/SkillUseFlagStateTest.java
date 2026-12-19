package com.lineage;

import com.lineage.server.model.skill.SkillUseFlagState;

/** SkillUseFlagStateTest 技能施放旗標邊界測試（無 DB/server，CI 直接執行）。 */
public class SkillUseFlagStateTest {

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
		final SkillUseFlagState s = new SkillUseFlagState();

		check("initBookmark", s.getBookmarkId(), 0);
		checkBool("initChecked", s.isCheckedUseSkill(), false);
		check("initLeverage10", s.getLeverage(), 10);
		checkBool("initFreeze", s.isFreeze(), false);
		checkBool("initCounterMagicTrue", s.isCounterMagic(), true);
		checkBool("initGlanceFail", s.isGlanceCheckFail(), false);

		s.setBookmarkId(42);
		check("bookmark42", s.getBookmarkId(), 42);
		s.setCheckedUseSkill(true);
		checkBool("checkedTrue", s.isCheckedUseSkill(), true);
		s.setLeverage(0);
		check("leverage0NoClamp", s.getLeverage(), 0);
		s.setFreeze(true);
		checkBool("freezeTrue", s.isFreeze(), true);
		s.setCounterMagic(false);
		checkBool("counterMagicFalse", s.isCounterMagic(), false);
		s.setGlanceCheckFail(true);
		checkBool("glanceFailTrue", s.isGlanceCheckFail(), true);

		final SkillUseFlagState other = new SkillUseFlagState();
		check("independenceLeverage", other.getLeverage(), 10);

		if (failures > 0) {
			System.out.println("SkillUseFlagStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("SkillUseFlagStateTest PASS");
	}
}
