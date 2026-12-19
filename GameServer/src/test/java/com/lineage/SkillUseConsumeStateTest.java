package com.lineage;

import com.lineage.server.model.skill.SkillUseConsumeState;

/** SkillUseConsumeStateTest 技能消耗邊界測試（無 DB/server，CI 直接執行）。 */
public class SkillUseConsumeStateTest {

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
		final SkillUseConsumeState s = new SkillUseConsumeState();

		check("initMpConsume", s.getMpConsume(), 0);
		check("initHpConsume", s.getHpConsume(), 0);
		s.setMpConsume(50);
		check("mpConsume50", s.getMpConsume(), 50);
		s.addMpConsume(-1);
		check("mpConsumeDecrement", s.getMpConsume(), 49);
		s.addMpConsume(-(20 - 12));
		check("mpConsumeIntReduction", s.getMpConsume(), 41);
		s.setMpConsume(s.getMpConsume() >> 1);
		check("mpConsumeHalved", s.getMpConsume(), 20);
		s.setMpConsume(Math.max(s.getMpConsume(), 1));
		check("mpConsumeFloorKeeps", s.getMpConsume(), 20);
		s.setMpConsume(0);
		s.setMpConsume(Math.max(s.getMpConsume(), 1));
		check("mpConsumeFloorOne", s.getMpConsume(), 1);
		s.addMpConsume(-5);
		check("mpConsumeNegativeNoClamp", s.getMpConsume(), -4);
		s.setHpConsume(30);
		check("hpConsume30", s.getHpConsume(), 30);
		s.setHpConsume(-1);
		check("hpConsumeNegative", s.getHpConsume(), -1);

		final SkillUseConsumeState other = new SkillUseConsumeState();
		check("independenceMp", other.getMpConsume(), 0);
		check("independenceHp", other.getHpConsume(), 0);


		if (failures > 0) {
			System.out.println("SkillUseConsumeStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("SkillUseConsumeStateTest PASS");
	}
}
