package com.lineage;

import com.lineage.server.model.PcComponentRefState;

/** PcComponentRefStateTest 元件參照邊界測試（無 DB/server，CI 直接執行）。 */
public class PcComponentRefStateTest {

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
		final PcComponentRefState s = new PcComponentRefState();

		checkBool("initQuestNull", s.getQuest() == null, true);
		checkBool("initActionNull", s.getAction() == null, true);
		checkBool("initActionPetNull", s.getActionPet() == null, true);
		checkBool("initActionSummonNull", s.getActionSummon() == null, true);
		checkBool("initEquipSlotNull", s.getEquipSlot() == null, true);

		final com.lineage.server.model.L1PcQuest quest = new com.lineage.server.model.L1PcQuest(null);
		s.setQuest(quest);
		checkBool("questIdentity", s.getQuest() == quest, true);
		final com.lineage.server.model.L1ActionPc action = new com.lineage.server.model.L1ActionPc(null);
		s.setAction(action);
		checkBool("actionIdentity", s.getAction() == action, true);
		final com.lineage.server.model.L1ActionPet actionPet = new com.lineage.server.model.L1ActionPet(null);
		s.setActionPet(actionPet);
		checkBool("actionPetIdentity", s.getActionPet() == actionPet, true);
		final com.lineage.server.model.L1ActionSummon actionSummon = new com.lineage.server.model.L1ActionSummon(null);
		s.setActionSummon(actionSummon);
		checkBool("actionSummonIdentity", s.getActionSummon() == actionSummon, true);
		final com.lineage.server.model.L1EquipmentSlot equipSlot = new com.lineage.server.model.L1EquipmentSlot(null);
		s.setEquipSlot(equipSlot);
		checkBool("equipSlotIdentity", s.getEquipSlot() == equipSlot, true);

		s.setQuest(null);
		checkBool("questClearNull", s.getQuest() == null, true);
		checkBool("actionIndependent", s.getAction() == action, true);

		final PcComponentRefState other = new PcComponentRefState();
		checkBool("instanceIndependent", other.getAction() == null, true);


		if (failures > 0) {
			System.out.println("PcComponentRefStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcComponentRefStateTest PASS");
	}
}
