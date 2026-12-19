package com.lineage;

import com.lineage.server.model.skill.SkillUseTypeState;

/** SkillUseTypeStateTest 技能施放類型邊界測試（無 DB/server，CI 直接執行）。 */
public class SkillUseTypeStateTest {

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
		final SkillUseTypeState s = new SkillUseTypeState();

		check("initType", s.getType(), 0);
		checkBool("initIsPK", s.isPK(), false);
		check("initItemObjId", s.getItemObjId(), 0);
		check("initCalcType", s.getCalcType(), 0);
		s.setType(1);
		check("typeLogin1", s.getType(), 1);
		s.setType(99);
		check("typeNoClamp", s.getType(), 99);
		s.setPK(true);
		checkBool("pkTrue", s.isPK(), true);
		s.setItemObjId(777);
		check("itemObjId777", s.getItemObjId(), 777);
		s.setItemObjId(-1);
		check("itemObjIdNegativeKept", s.getItemObjId(), -1);
		s.setCalcType(4);
		check("calcType4", s.getCalcType(), 4);
		s.setCalcType(0);
		check("calcTypeReset0", s.getCalcType(), 0);

		final SkillUseTypeState other = new SkillUseTypeState();
		check("independenceType", other.getType(), 0);
		checkBool("independencePK", other.isPK(), false);

		if (failures > 0) {
			System.out.println("SkillUseTypeStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("SkillUseTypeStateTest PASS");
	}
}
