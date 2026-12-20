package com.lineage;

import com.lineage.server.model.skill.SkillUseSkillRefState;
import com.lineage.server.templates.L1Skills;

/** SkillUseSkillRefStateTest 技能模板參照邊界測試（無 DB/server，CI 直接執行）。 */
public class SkillUseSkillRefStateTest {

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
		final SkillUseSkillRefState s = new SkillUseSkillRefState();
		check("initSkillNull", s.getSkill() == null ? 1 : 0, 1);
		check("initSkillId0", s.getSkillId(), 0);

		final L1Skills skill = new L1Skills();
		skill.setSkillId(42);
		s.setSkill(skill);
		check("skillIdentity", s.getSkill() == skill ? 1 : 0, 1);
		check("skillIdNotSynced", s.getSkillId(), 0);
		s.setSkillId(42);
		check("skillIdSet", s.getSkillId(), 42);
		s.setSkillId(-1);
		check("skillIdNegativeRaw", s.getSkillId(), -1);
		s.setSkill(null);
		check("skillClearNull", s.getSkill() == null ? 1 : 0, 1);
		check("skillIdIndependent", s.getSkillId(), -1);

		final SkillUseSkillRefState other = new SkillUseSkillRefState();
		check("instanceSkillIndependent", other.getSkill() == null ? 1 : 0,
				1);
		check("instanceIdIndependent", other.getSkillId(), 0);

		if (failures > 0) {
			System.out
					.println("SkillUseSkillRefStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("SkillUseSkillRefStateTest PASS");
	}
}
