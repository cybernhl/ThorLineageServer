package com.lineage;

import com.lineage.server.model.skill.SkillUseDurationState;

/** SkillUseDurationStateTest 技能時間邊界測試（無 DB/server，CI 直接執行）。 */
public class SkillUseDurationStateTest {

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
		final SkillUseDurationState s = new SkillUseDurationState();

		check("initBuffDuration", s.getBuffDuration(), 0);
		check("initShockStunZeroQuirk", s.getShockStunDuration(), 0);
		check("initBuffIconDuration", s.getBuffIconDuration(), 0);
		check("initSkillTime", s.getSkillTime(), 0);
		s.setSkillTime(30);
		check("skillTime30", s.getSkillTime(), 30);
		s.setBuffDuration(s.getSkillTime() * 1000);
		check("buffDurationMillis", s.getBuffDuration(), 30000);
		s.setBuffDuration(s.getShockStunDuration());
		check("shockStunOverwritesToZero", s.getBuffDuration(), 0);
		s.setBuffIconDuration(30);
		check("buffIcon30", s.getBuffIconDuration(), 30);
		s.setBuffIconDuration(-1);
		check("buffIconNegativeNoClamp", s.getBuffIconDuration(), -1);
		s.setSkillTime(-5);
		check("skillTimeNegative", s.getSkillTime(), -5);

		final SkillUseDurationState other = new SkillUseDurationState();
		check("independenceSkillTime", other.getSkillTime(), 0);
		check("independenceBuffIcon", other.getBuffIconDuration(), 0);


		if (failures > 0) {
			System.out.println("SkillUseDurationStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("SkillUseDurationStateTest PASS");
	}
}
