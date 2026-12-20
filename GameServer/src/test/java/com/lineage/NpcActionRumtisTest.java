package com.lineage;

import com.lineage.server.clientpackets.NpcActionRumtis;

/**
 * NpcActionRumtisTest Rumtis 參數邊界測試（無 DB/server，CI 直接執行）。
 */
public class NpcActionRumtisTest {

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
		check("npc71129", NpcActionRumtis.isRumtisNpc(71129) ? 1 : 0, 1);
		check("npc71128No", NpcActionRumtis.isRumtisNpc(71128) ? 1 : 0, 0);
		check("recYes", NpcActionRumtis.recommendHtml(true).equals("rumtis3") ? 1 : 0, 1);
		check("recNo", NpcActionRumtis.recommendHtml(false).equals("rumtis4") ? 1 : 0, 1);
		check("actA", NpcActionRumtis.actionHtml("A").equals("rumtis6") ? 1 : 0, 1);
		check("actT", NpcActionRumtis.actionHtml("T").equals("rumtis9") ? 1 : 0, 1);
		check("actw", NpcActionRumtis.actionHtml("w").equals("rumtis14") ? 1 : 0, 1);
		check("actX", NpcActionRumtis.actionHtml("X").equals("rumtis13") ? 1 : 0, 1);
		check("actZNull", NpcActionRumtis.actionHtml("Z") == null ? 1 : 0, 1);
		check("actLowerANull", NpcActionRumtis.actionHtml("a") == null ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionRumtisTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionRumtisTest PASS");
	}
}
