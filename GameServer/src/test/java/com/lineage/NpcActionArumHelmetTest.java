package com.lineage;

import com.lineage.server.clientpackets.NpcActionArumHelmet;

/**
 * NpcActionArumHelmetTest Arum/騎馬團頭盔參數邊界測試（無 DB/server，CI 直接執行）。
 */
public class NpcActionArumHelmetTest {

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
		check("npc80084", NpcActionArumHelmet.isArumHelmetNpc(80084) ? 1 : 0, 1);
		check("npc80105", NpcActionArumHelmet.isArumHelmetNpc(80105) ? 1 : 0, 1);
		check("npc80079No", NpcActionArumHelmet.isArumHelmetNpc(80079) ? 1 : 0, 0);
		check("npc71126No", NpcActionArumHelmet.isArumHelmetNpc(71126) ? 1 : 0, 0);
		check("arumItem", NpcActionArumHelmet.arumItemId(), 41356);
		check("helmetItem", NpcActionArumHelmet.helmetItemId(), 20383);
		check("helmetCharge", NpcActionArumHelmet.helmetCharge(), 50);
		check("helmetCost", NpcActionArumHelmet.helmetCost(), 100000);
		if (failures > 0) {
			System.out.println("NpcActionArumHelmetTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionArumHelmetTest PASS");
	}
}
