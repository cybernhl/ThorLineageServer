package com.lineage;

import com.lineage.server.clientpackets.NpcActionShadowAgent;

/**
 * NpcActionShadowAgentTest 影諜報員參數邊界測試（無 DB/server，CI 直接執行）。
 */
public class NpcActionShadowAgentTest {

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
		check("npc81202", NpcActionShadowAgent.isShadowAgentNpc(81202) ? 1 : 0, 1);
		check("npc80067No", NpcActionShadowAgent.isShadowAgentNpc(80067) ? 1 : 0, 0);
		check("poly", NpcActionShadowAgent.shadowPolyId(), 6035);
		check("karmaBase", NpcActionShadowAgent.shadowKarmaBase(), -1600);
		check("powder0", NpcActionShadowAgent.powderItem(0), 41123);
		check("powder2", NpcActionShadowAgent.powderItem(2), 41125);
		check("powder3", NpcActionShadowAgent.powderItem(3), -1);
		check("powderNeg", NpcActionShadowAgent.powderItem(-1), -1);
		if (failures > 0) {
			System.out.println("NpcActionShadowAgentTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionShadowAgentTest PASS");
	}
}
