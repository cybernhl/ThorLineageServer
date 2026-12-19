package com.lineage;

import com.lineage.server.model.PcCheckGameState;

/** PcCheckGameState 外掛檢測/BOSS 查詢邊界測試（無 DB/server，CI 直接執行）。 */
public class PcCheckGameStateTest {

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
		final PcCheckGameState s = new PcCheckGameState();

		check("initChackGame", s.getChack_game(), 0);
		check("initCheckPluginTick", s.getCheckPluginTick(), 0);
		check("initBossSeachPage", s.getBossSeachPage(), 0);

		s.setChack_game(3);
		check("chackGameSet", s.getChack_game(), 3);
		s.setChack_game(-1);
		check("chackGameNegativeNoClamp", s.getChack_game(), -1);

		final long before = System.currentTimeMillis();
		s.setCheckPluginTick();
		final long tick = s.getCheckPluginTick();
		final long after = System.currentTimeMillis();
		checkBool("tickSetToNowLower", tick >= before, true);
		checkBool("tickSetToNowUpper", tick <= after, true);

		s.setBossSeachPage(2);
		check("bossSeachPageSet", s.getBossSeachPage(), 2);
		s.setBossSeachPage(-1);
		check("bossSeachPageNegativeNoClamp", s.getBossSeachPage(), -1);

		check("chackIndependent", s.getChack_game(), -1);
		final PcCheckGameState other = new PcCheckGameState();
		check("instanceIndependent", other.getCheckPluginTick(), 0);


		if (failures > 0) {
			System.out.println("PcCheckGameStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcCheckGameStateTest PASS");
	}
}
