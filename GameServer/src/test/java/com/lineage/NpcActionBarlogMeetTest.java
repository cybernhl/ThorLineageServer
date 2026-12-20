package com.lineage;

import com.lineage.server.clientpackets.NpcActionBarlogMeet;

/**
 * NpcActionBarlogMeetTest 巴洛古會面參數邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionBarlogMeetTest {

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
		check("barlog80055", NpcActionBarlogMeet.isBarlogNpc(80055) ? 1 : 0, 1);
		check("barlog80064", NpcActionBarlogMeet.isBarlogNpc(80064) ? 1 : 0, 1);
		check("barlog80066No", NpcActionBarlogMeet.isBarlogNpc(80066) ? 1 : 0, 0);
		check("crystalACount", NpcActionBarlogMeet.crystalParams("a")[0], 1);
		check("crystalBKarma", NpcActionBarlogMeet.crystalParams("b")[1], 1000);
		check("crystalCHtml", NpcActionBarlogMeet.crystalParams("c")[2], 9);
		check("crystalUnknown", NpcActionBarlogMeet.crystalParams("d")[0], 0);
		check("passFirst", NpcActionBarlogMeet.passItems()[0], 40909);
		check("passLast", NpcActionBarlogMeet.passItems()[12], 40921);
		check("passLength", NpcActionBarlogMeet.passItems().length, 13);
		if (failures > 0) {
			System.out.println("NpcActionBarlogMeetTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionBarlogMeetTest PASS");
	}
}
