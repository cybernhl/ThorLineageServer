package com.lineage;

import com.lineage.server.model.NpcAiState;

/** NpcAiStateTest NPC AI 旗標邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcAiStateTest {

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
		final NpcAiState s = new NpcAiState();

		checkBool("initAiRunning", s.isAiRunning(), false);
		checkBool("initActived", s.isActived(), false);
		checkBool("initFirstAttack", s.isFirstAttack(), false);
		check("initSleepTime", s.getSleepTime(), 0);
		checkBool("initDeathProcessing", s.isDeathProcessing(), false);

		s.setAiRunning(true);
		checkBool("aiRunningTrue", s.isAiRunning(), true);
		s.setActived(true);
		checkBool("activedTrue", s.isActived(), true);
		s.setFirstAttack(true);
		checkBool("firstAttackTrue", s.isFirstAttack(), true);
		s.setSleepTime(500);
		check("sleep500", s.getSleepTime(), 500);
		s.setSleepTime(-1);
		check("sleepNegNoClamp", s.getSleepTime(), -1);
		s.setDeathProcessing(true);
		checkBool("deathProcessingTrue", s.isDeathProcessing(), true);
		s.setAiRunning(false);
		checkBool("aiRunningBackFalse", s.isAiRunning(), false);

		final NpcAiState other = new NpcAiState();
		checkBool("independence", other.isActived(), false);

		if (failures > 0) {
			System.out.println("NpcAiStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcAiStateTest PASS");
	}
}
