package com.lineage;

import com.lineage.server.clientpackets.NpcActionCancelQuestStart;

/**
 * NpcActionCancelQuestStartTest 取消師任務起點參數邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionCancelQuestStartTest {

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
		check("npc71002", NpcActionCancelQuestStart.isCancelQuestNpc(71002) ? 1 : 0, 1);
		check("npc71025", NpcActionCancelQuestStart.isCancelQuestNpc(71025) ? 1 : 0, 1);
		check("npc71055", NpcActionCancelQuestStart.isCancelQuestNpc(71055) ? 1 : 0, 1);
		check("npc71063No", NpcActionCancelQuestStart.isCancelQuestNpc(71063) ? 1 : 0, 0);
		check("cancelLv13", NpcActionCancelQuestStart.canCancel(13) ? 1 : 0, 1);
		check("cancelLv14", NpcActionCancelQuestStart.canCancel(14) ? 1 : 0, 0);
		check("cancelLv1", NpcActionCancelQuestStart.canCancel(1) ? 1 : 0, 1);
		check("give71025", NpcActionCancelQuestStart.giveItemId(71025), 41225);
		check("give71055", NpcActionCancelQuestStart.giveItemId(71055), 40701);
		check("give71002", NpcActionCancelQuestStart.giveItemId(71002), -1);
		check("giveUnknown", NpcActionCancelQuestStart.giveItemId(80079), -1);
		if (failures > 0) {
			System.out.println("NpcActionCancelQuestStartTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionCancelQuestStartTest PASS");
	}
}
