package com.lineage;

import com.lineage.server.model.ItemAttachState;

/** ItemAttachStateTest item attach/gem/ability邊界測試（無 DB/server，CI 直接執行）。 */
public class ItemAttachStateTest {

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
		final ItemAttachState s = new ItemAttachState();

		check("initAttachIndex", s.getAttachIndex(), 0);
		check("initSpecialStat", s.getSpecialStat(), 0);
		check("initGemHole", s.getGemHole(), 0);
		check("initGemHoleIndex", s.getGemHoleIndex(), 0);
		check("initCanAbilityType", s.getCanAbilityType(), 0);
		check("initAbilityPos1", s.getAbilityPos1ID(), 0);
		check("initAbilityPos2", s.getAbilityPos2ID(), 0);
		check("initAbilityPos3", s.getAbilityPos3ID(), 0);
		s.setAttachIndex(12);
		check("attachIndex12", s.getAttachIndex(), 12);
		s.setAttachIndex(-1);
		check("attachIndexNegative", s.getAttachIndex(), -1);
		s.setSpecialStat(3);
		check("specialStat3", s.getSpecialStat(), 3);
		s.setGemHole(4);
		check("gemHole4", s.getGemHole(), 4);
		s.setGemHoleIndex(99);
		check("gemHoleIndexNoClamp", s.getGemHoleIndex(), 99);
		s.setCanAbilityType(2);
		check("canAbilityType2", s.getCanAbilityType(), 2);
		s.setAbilityPos1(101);
		s.setAbilityPos2(102);
		s.setAbilityPos3(103);
		check("abilityPos1", s.getAbilityPos1ID(), 101);
		check("abilityPos2", s.getAbilityPos2ID(), 102);
		check("abilityPos3", s.getAbilityPos3ID(), 103);

		final ItemAttachState other = new ItemAttachState();
		check("independenceAttach", other.getAttachIndex(), 0);
		check("independenceAbility", other.getAbilityPos1ID(), 0);


		if (failures > 0) {
			System.out.println("ItemAttachStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ItemAttachStateTest PASS");
	}
}
