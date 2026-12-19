package com.lineage;

import com.lineage.server.world.WorldFlagState;

/** WorldFlagStateTest 世界旗標邊界測試（無 DB/server，CI 直接執行）。 */
public class WorldFlagStateTest {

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
		final WorldFlagState s = new WorldFlagState();

		check("initWeather4", s.getWeather(), 4);
		checkBool("initChatEnabled", s.isWorldChatElabled(), true);
		checkBool("initContribution", s.isProcessingContributionTotal(), false);

		s.setWeather(0);
		check("weather0", s.getWeather(), 0);
		s.setWeather(-1);
		check("weatherNegNoClamp", s.getWeather(), -1);
		s.set_worldChatElabled(false);
		checkBool("chatDisabled", s.isWorldChatElabled(), false);
		s.setProcessingContributionTotal(true);
		checkBool("contributionTrue", s.isProcessingContributionTotal(), true);

		final WorldFlagState other = new WorldFlagState();
		check("independenceWeather", other.getWeather(), 4);

		if (failures > 0) {
			System.out.println("WorldFlagStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("WorldFlagStateTest PASS");
	}
}
