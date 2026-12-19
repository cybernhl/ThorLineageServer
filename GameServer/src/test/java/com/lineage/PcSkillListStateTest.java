package com.lineage;

import com.lineage.server.model.PcSkillListState;

/** PcSkillListStateTest 可用技能編號列表邊界測試（無 DB/server，CI 直接執行）。 */
public class PcSkillListStateTest {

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
		final PcSkillListState s = new PcSkillListState();

		check("initSize", s.size(), 0);
		checkBool("initNotMastery", s.isSkillMastery(1), false);

		s.setSkillMastery(1);
		checkBool("masterySet", s.isSkillMastery(1), true);
		check("sizeAfterAdd", s.size(), 1);
		s.setSkillMastery(1);
		check("duplicateNotAdded", s.size(), 1);
		s.setSkillMastery(2);
		check("sizeAfterSecond", s.size(), 2);
		check("getIndex0", s.get(0), 1);
		check("getIndex1", s.get(1), 2);

		s.removeSkillMastery(99);
		check("removeMissingNoop", s.size(), 2);
		s.removeSkillMastery(1);
		checkBool("masteryRemoved", s.isSkillMastery(1), false);
		check("sizeAfterRemove", s.size(), 1);

		checkBool("removeSkillIdHit", s.removeSkillId(new Integer(2)), true);
		checkBool("removeSkillIdMiss", s.removeSkillId(new Integer(2)), false);
		check("sizeAfterRemoveSkillId", s.size(), 0);

		s.setSkillMastery(3);
		s.clearSkillMastery();
		check("sizeAfterClear", s.size(), 0);
		checkBool("clearMasteryGone", s.isSkillMastery(3), false);

		s.getSkillList().add(new Integer(7));
		checkBool("listBodyExposed", s.isSkillMastery(7), true);

		final PcSkillListState other = new PcSkillListState();
		check("instanceIndependent", other.size(), 0);


		if (failures > 0) {
			System.out.println("PcSkillListStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcSkillListStateTest PASS");
	}
}
