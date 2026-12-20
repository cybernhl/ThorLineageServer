package com.lineage;

import com.lineage.server.clientpackets.NpcActionKarmaMeet;

/**
 * NpcActionKarmaMeetTest karma 會面參數邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionKarmaMeetTest {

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

	private static void checkStr(final String name, final String actual,
			final String expected) {
		if ((actual == null) ? (expected != null)
				: !actual.equals(expected)) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected
					+ " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		check("meet71078", NpcActionKarmaMeet.isMeetNpc(71078) ? 1 : 0, 1);
		check("meet80050", NpcActionKarmaMeet.isMeetNpc(80050) ? 1 : 0, 1);
		check("meet80052No", NpcActionKarmaMeet.isMeetNpc(80052) ? 1 : 0, 0);
		checkStr("teleport71078", NpcActionKarmaMeet.teleportHtml(71078), "usender2");
		checkStr("teleport71080", NpcActionKarmaMeet.teleportHtml(71080), "amisoo2");
		checkStr("teleport80048Null", NpcActionKarmaMeet.teleportHtml(80048), null);
		check("betrayEdge", NpcActionKarmaMeet.canBetray(-10000000) ? 1 : 0, 1);
		check("betrayAbove", NpcActionKarmaMeet.canBetray(-9999999) ? 1 : 0, 0);
		check("crystalACount", NpcActionKarmaMeet.crystalParams("a")[0], 1);
		check("crystalBKarma", NpcActionKarmaMeet.crystalParams("b")[1], -1000);
		check("crystalCHtml", NpcActionKarmaMeet.crystalParams("c")[2], 109);
		check("crystalUnknown", NpcActionKarmaMeet.crystalParams("d")[0], 0);
		check("crystalCase", NpcActionKarmaMeet.crystalParams("B")[0], 10);
		if (failures > 0) {
			System.out.println("NpcActionKarmaMeetTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionKarmaMeetTest PASS");
	}
}
