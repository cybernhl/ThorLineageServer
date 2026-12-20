package com.lineage;

import com.lineage.server.clientpackets.NpcActionDesireAgent;

/**
 * NpcActionDesireAgentTest 慾望諜報員參數邊界測試（無 DB/server，CI 直接執行）。
 */
public class NpcActionDesireAgentTest {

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
		check("npc80067", NpcActionDesireAgent.isDesireAgentNpc(80067) ? 1 : 0, 1);
		check("npc81202No", NpcActionDesireAgent.isDesireAgentNpc(81202) ? 1 : 0, 0);
		check("poly", NpcActionDesireAgent.desirePolyId(), 6034);
		check("karmaBase", NpcActionDesireAgent.desireKarmaBase(), 1600);
		check("powder0", NpcActionDesireAgent.powderItem(0), 41132);
		check("powder2", NpcActionDesireAgent.powderItem(2), 41134);
		check("powder3", NpcActionDesireAgent.powderItem(3), -1);
		check("powderNeg", NpcActionDesireAgent.powderItem(-1), -1);
		if (failures > 0) {
			System.out.println("NpcActionDesireAgentTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionDesireAgentTest PASS");
	}
}
