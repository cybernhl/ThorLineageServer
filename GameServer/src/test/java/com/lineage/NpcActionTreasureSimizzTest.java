package com.lineage;

import com.lineage.server.clientpackets.NpcActionTreasureSimizz;

/**
 * NpcActionTreasureSimizzTest 寶箱 Simizz Doil 參數邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionTreasureSimizzTest {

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
		check("npc71063", NpcActionTreasureSimizz.isTreasureSimizzNpc(71063) ? 1 : 0, 1);
		check("npc71066", NpcActionTreasureSimizz.isTreasureSimizzNpc(71066) ? 1 : 0, 1);
		check("npc71056", NpcActionTreasureSimizz.isTreasureSimizzNpc(71056) ? 1 : 0, 1);
		check("npc71057", NpcActionTreasureSimizz.isTreasureSimizzNpc(71057) ? 1 : 0, 1);
		check("npc71059No", NpcActionTreasureSimizz.isTreasureSimizzNpc(71059) ? 1 : 0, 0);
		check("box1Min", NpcActionTreasureSimizz.box1NextStep(1), 2);
		check("box1Max", NpcActionTreasureSimizz.box1NextStep(3), 4);
		check("box2Min", NpcActionTreasureSimizz.box2NextStep(1), 5);
		check("box2Max", NpcActionTreasureSimizz.box2NextStep(6), 10);
		check("simizzA", NpcActionTreasureSimizz.simizzRoute("a"), 1);
		check("simizzB", NpcActionTreasureSimizz.simizzRoute("B"), 2);
		check("simizzD", NpcActionTreasureSimizz.simizzRoute("d"), 3);
		check("simizzUnknown", NpcActionTreasureSimizz.simizzRoute("c"), 0);
		check("doil3", NpcActionTreasureSimizz.doilHtml("3").equals("doil4") ? 1 : 0, 1);
		check("doil6", NpcActionTreasureSimizz.doilHtml("6").equals("doil6") ? 1 : 0, 1);
		check("doil1Null", NpcActionTreasureSimizz.doilHtml("1") == null ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionTreasureSimizzTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionTreasureSimizzTest PASS");
	}
}
