package com.lineage;

import com.lineage.server.clientpackets.NpcActionGetReward;

/**
 * NpcActionGetRewardTest get 分流邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionGetRewardTest {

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
		check("oilskin600007", NpcActionGetReward.getRoute(600007), 1);
		check("oilskin70796", NpcActionGetReward.getRoute(70796), 1);
		check("town70528", NpcActionGetReward.getRoute(70528), 2);
		check("town70546", NpcActionGetReward.getRoute(70546), 2);
		check("town70654", NpcActionGetReward.getRoute(70654), 2);
		check("town70860", NpcActionGetReward.getRoute(70860), 2);
		check("unknown0", NpcActionGetReward.getRoute(0), 0);
		check("unknown70529", NpcActionGetReward.getRoute(70529), 0);
		check("unknownNegative", NpcActionGetReward.getRoute(-1), 0);
		check("unknown71038", NpcActionGetReward.getRoute(71038), 0);
		if (failures > 0) {
			System.out.println("NpcActionGetRewardTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionGetRewardTest PASS");
	}
}
