package com.lineage;

import com.lineage.server.clientpackets.NpcActionPirateQuest;

/**
 * NpcActionPirateQuestTest 海賊島任務參數邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionPirateQuestTest {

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
		check("npc71059", NpcActionPirateQuest.isPirateQuestNpc(71059) ? 1 : 0, 1);
		check("npc71036", NpcActionPirateQuest.isPirateQuestNpc(71036) ? 1 : 0, 1);
		check("npc71089", NpcActionPirateQuest.isPirateQuestNpc(71089) ? 1 : 0, 1);
		check("npc71090No", NpcActionPirateQuest.isPirateQuestNpc(71090) ? 1 : 0, 0);
		check("cadmusCount", NpcActionPirateQuest.cadmusMapCount(), 3);
		check("kamylaStepB", NpcActionPirateQuest.kamylaRequiredStep("b"), 1);
		check("kamylaStepD", NpcActionPirateQuest.kamylaRequiredStep("D"), 3);
		check("kamylaStepF", NpcActionPirateQuest.kamylaRequiredStep("f"), 4);
		check("kamylaStepA", NpcActionPirateQuest.kamylaRequiredStep("a"), -1);
		check("kamylaRouteA", NpcActionPirateQuest.kamylaRoute("a"), 1);
		check("kamylaRouteI", NpcActionPirateQuest.kamylaRoute("i"), 4);
		check("kamylaRouteF", NpcActionPirateQuest.kamylaRoute("F"), 7);
		check("kamylaRouteUnknown", NpcActionPirateQuest.kamylaRoute("z"), 0);
		if (failures > 0) {
			System.out.println("NpcActionPirateQuestTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionPirateQuestTest PASS");
	}
}
