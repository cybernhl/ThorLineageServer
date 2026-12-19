package com.lineage;

import com.lineage.server.model.skill.SkillUseTargetCoordState;

/** SkillUseTargetCoordStateTest 技能目標座標邊界測試（無 DB/server，CI 直接執行）。 */
public class SkillUseTargetCoordStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final SkillUseTargetCoordState s = new SkillUseTargetCoordState();

		check("initTargetID", s.getTargetID(), 0);
		check("initTargetX", s.getTargetX(), 0);
		check("initTargetY", s.getTargetY(), 0);
		s.setTargetID(12345);
		check("targetID12345", s.getTargetID(), 12345);
		s.setTargetX(33000);
		check("targetX33000", s.getTargetX(), 33000);
		s.setTargetY(33500);
		check("targetY33500", s.getTargetY(), 33500);
		s.setTargetID(-1);
		check("targetIDNegativeKept", s.getTargetID(), -1);
		s.setTargetX(-10);
		check("targetXNegativeKept", s.getTargetX(), -10);
		s.setTargetY(0);
		check("targetYZero", s.getTargetY(), 0);

		final SkillUseTargetCoordState other = new SkillUseTargetCoordState();
		check("independenceTargetID", other.getTargetID(), 0);
		check("independenceTargetX", other.getTargetX(), 0);

		if (failures > 0) {
			System.out.println("SkillUseTargetCoordStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("SkillUseTargetCoordStateTest PASS");
	}
}
