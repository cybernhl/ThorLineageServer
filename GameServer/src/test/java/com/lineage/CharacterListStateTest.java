package com.lineage;

import com.lineage.server.model.CharacterListState;

/** CharacterListStateTest 角色清單邊界測試（無 DB/server，CI 直接執行）。 */
public class CharacterListStateTest {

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
		final CharacterListState s = new CharacterListState();

		checkBool("petListNonNull", s.getPetList() != null, true);
		check("petListInitEmpty", s.getPetList().size(), 0);
		check("skillEffectsInitEmpty", s.getSkillEffects().size(), 0);
		check("itemDelayInitEmpty", s.getItemDelay().size(), 0);
		check("followerInitEmpty", s.getFollowerList().size(), 0);
		check("dollsInitEmpty", s.getDolls().size(), 0);
		checkBool("petListSameInstance", s.getPetList() == s.getPetList(), true);
		checkBool("skillEffectsSameInstance", s.getSkillEffects() == s.getSkillEffects(), true);
		s.getSkillEffects().put(42, null);
		checkBool("skillEffectNullTimerStored", s.getSkillEffects().containsKey(42), true);
		checkBool("skillEffectNullTimerValue", s.getSkillEffects().get(42) == null, true);
		s.getPetList().put(7, null);
		check("petListPutVisible", s.getPetList().size(), 1);
		s.getPetList().clear();
		check("petListClearVisible", s.getPetList().size(), 0);
		s.getDolls().put(9, null);
		s.getDolls().remove(9);
		check("dollsRemoveAbsentOk", s.getDolls().size(), 0);

		final CharacterListState other = new CharacterListState();
		check("independenceSkillEffects", other.getSkillEffects().size(), 0);
		checkBool("independenceInstance", other.getPetList() != s.getPetList(), true);


		if (failures > 0) {
			System.out.println("CharacterListStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CharacterListStateTest PASS");
	}
}
