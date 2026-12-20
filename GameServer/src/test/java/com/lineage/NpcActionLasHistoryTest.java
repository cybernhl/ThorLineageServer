package com.lineage;

import com.lineage.server.clientpackets.NpcActionLasHistory;

/**
 * NpcActionLasHistoryTest 歷史書/真冥王參數邊界測試（無 DB/server，CI 直接執行）。
 */
public class NpcActionLasHistoryTest {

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
		check("npc71119", NpcActionLasHistory.isLasHistoryNpc(71119) ? 1 : 0, 1);
		check("npc71170", NpcActionLasHistory.isLasHistoryNpc(71170) ? 1 : 0, 1);
		check("npc71168", NpcActionLasHistory.isLasHistoryNpc(71168) ? 1 : 0, 1);
		check("npc80067No", NpcActionLasHistory.isLasHistoryNpc(80067) ? 1 : 0, 0);
		check("chapter1", NpcActionLasHistory.historyChapterItem(1), 41019);
		check("chapter8", NpcActionLasHistory.historyChapterItem(8), 41026);
		check("chapter0", NpcActionLasHistory.historyChapterItem(0), -1);
		check("chapter9", NpcActionLasHistory.historyChapterItem(9), -1);
		check("completeBook", NpcActionLasHistory.completeBookItem(), 41027);
		check("weaponManual", NpcActionLasHistory.weaponManualItem(), 40965);
		check("dantesKey", NpcActionLasHistory.dantesKeyItem(), 41028);
		if (failures > 0) {
			System.out.println("NpcActionLasHistoryTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionLasHistoryTest PASS");
	}
}
