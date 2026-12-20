package com.lineage;

import com.lineage.server.clientpackets.NpcActionErisVoyager;

/**
 * NpcActionErisVoyagerTest Eris/航海士參數邊界測試（無 DB/server，CI 直接執行）。
 */
public class NpcActionErisVoyagerTest {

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
		check("npc71126", NpcActionErisVoyager.isErisVoyagerNpc(71126) ? 1 : 0, 1);
		check("npc80076", NpcActionErisVoyager.isErisVoyagerNpc(80076) ? 1 : 0, 1);
		check("npc71128No", NpcActionErisVoyager.isErisVoyagerNpc(71128) ? 1 : 0, 0);
		check("diary0", NpcActionErisVoyager.diaryItemId(0), 49082);
		check("diary1", NpcActionErisVoyager.diaryItemId(1), 49083);
		check("diary2", NpcActionErisVoyager.diaryItemId(2), -1);
		check("diaryHtmlA", NpcActionErisVoyager.diaryHtml(49082).equals("voyager6a") ? 1 : 0, 1);
		check("diaryHtmlB", NpcActionErisVoyager.diaryHtml(49083).equals("voyager6b") ? 1 : 0, 1);
		check("diaryHtmlNull", NpcActionErisVoyager.diaryHtml(49084) == null ? 1 : 0, 1);
		check("crystalCount", NpcActionErisVoyager.erisCrystalCount(), 20);
		check("badgeCount", NpcActionErisVoyager.erisBadgeCount(), 10);
		if (failures > 0) {
			System.out.println("NpcActionErisVoyagerTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionErisVoyagerTest PASS");
	}
}
