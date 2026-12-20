package com.lineage;

import com.lineage.server.model.skill.SkillUseDamageState;

/** SkillUseDamageStateTest 技能傷害值邊界測試（無 DB/server，CI 直接執行）。 */
public class SkillUseDamageStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual,
			final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected
					+ " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final SkillUseDamageState s = new SkillUseDamageState();
		check("init0", s.getDmg(), 0);
		s.setDmg(50);
		check("set50", s.getDmg(), 50);
		s.doubleDmg();
		check("double100", s.getDmg(), 100);
		s.halveDmg();
		check("halve50", s.getDmg(), 50);
		s.setDmg(7);
		s.halveDmg();
		check("halveOdd3", s.getDmg(), 3);
		s.setDmg(-7);
		s.halveDmg();
		check("halveNegativeShift", s.getDmg(), -4);
		s.negateDmg();
		check("negate4", s.getDmg(), 4);
		s.negateDmg();
		check("negateBack", s.getDmg(), -4);
		s.setDmg(0);
		s.doubleDmg();
		check("doubleZero", s.getDmg(), 0);
		final SkillUseDamageState other = new SkillUseDamageState();
		check("independence", other.getDmg(), 0);
		if (failures > 0) {
			System.out.println("SkillUseDamageStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("SkillUseDamageStateTest PASS");
	}
}
