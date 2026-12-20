package com.lineage;

import com.lineage.server.clientpackets.NpcActionYaheeTail;

/**
 * NpcActionYaheeTailTest 雅希尾群參數邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionYaheeTailTest {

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
		check("yahee80066", NpcActionYaheeTail.isYaheeNpc(80066) ? 1 : 0, 1);
		check("yahee80071", NpcActionYaheeTail.isYaheeNpc(80071) ? 1 : 0, 1);
		check("yahee80073", NpcActionYaheeTail.isYaheeNpc(80073) ? 1 : 0, 1);
		check("yahee80072No", NpcActionYaheeTail.isYaheeNpc(80072) ? 1 : 0, 0);
		check("betrayBelow", NpcActionYaheeTail.canBetray(9999999) ? 1 : 0, 0);
		check("betrayAt", NpcActionYaheeTail.canBetray(10000000) ? 1 : 0, 1);
		check("betrayAbove", NpcActionYaheeTail.canBetray(10000001) ? 1 : 0, 1);
		check("betrayKarma", NpcActionYaheeTail.betrayKarma(), -1000000);
		check("curseMs", NpcActionYaheeTail.curseDurationMs(), 1020000);
		check("betrayNeg", NpcActionYaheeTail.canBetray(-10000000) ? 1 : 0, 0);
		if (failures > 0) {
			System.out.println("NpcActionYaheeTailTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionYaheeTailTest PASS");
	}
}
