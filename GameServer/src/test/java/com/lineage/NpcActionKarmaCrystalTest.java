package com.lineage;

import com.lineage.server.clientpackets.NpcActionKarmaCrystal;

/** NpcActionKarmaCrystalTest karma 水晶選項參數邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcActionKarmaCrystalTest {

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

	private static void checkParams(final String name, final String s,
			final int count, final int karmaBase) {
		final int[] p = NpcActionKarmaCrystal.crystalParams(s);
		check(name + "Count", p[0], count);
		check(name + "KarmaBase", p[1], karmaBase);
	}

	public static void main(final String[] args) {
		checkParams("choice1", "1", 1, 500);
		checkParams("choice2", "2", 10, 5000);
		checkParams("choice3", "3", 100, 50000);
		// 未知選項全 0（原行為無事發生）
		checkParams("choice0", "0", 0, 0);
		checkParams("choice4", "4", 0, 0);
		checkParams("choiceEmpty", "", 0, 0);
		checkParams("choiceSpace1", " 1", 0, 0);
		checkParams("choiceWord", "one", 0, 0);
		// 每次回新陣列，改動不影響下次
		final int[] p = NpcActionKarmaCrystal.crystalParams("1");
		p[0] = 999;
		check("paramsFreshArray",
				NpcActionKarmaCrystal.crystalParams("1")[0], 1);
		// null 仍 NPE（原 s.equalsIgnoreCase 行為保留）
		boolean npe = false;
		try {
			NpcActionKarmaCrystal.crystalParams(null);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("nullNpe", npe ? 1 : 0, 1);

		if (failures > 0) {
			System.out.println("NpcActionKarmaCrystalTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionKarmaCrystalTest PASS");
	}
}
