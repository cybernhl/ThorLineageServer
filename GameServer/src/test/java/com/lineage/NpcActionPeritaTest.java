package com.lineage;

import com.lineage.server.clientpackets.NpcActionPerita;

/**
 * NpcActionPeritaTest Perita 參數邊界測試（無 DB/server，CI 直接執行）。
 */
public class NpcActionPeritaTest {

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
		check("npc71128", NpcActionPerita.isPeritaNpc(71128) ? 1 : 0, 1);
		check("npc71129No", NpcActionPerita.isPeritaNpc(71129) ? 1 : 0, 0);
		check("recYes", NpcActionPerita.recommendHtml(true).equals("perita2") ? 1 : 0, 1);
		check("recNo", NpcActionPerita.recommendHtml(false).equals("perita3") ? 1 : 0, 1);
		check("ear21015", NpcActionPerita.earringCreateItem(21015), 41179);
		check("ear21016", NpcActionPerita.earringCreateItem(21016), 41182);
		check("ear21009", NpcActionPerita.earringCreateItem(21009), 41180);
		check("ear21012", NpcActionPerita.earringCreateItem(21012), 41183);
		check("ear21008", NpcActionPerita.earringCreateItem(21008), 41181);
		check("ear21010", NpcActionPerita.earringCreateItem(21010), 41184);
		check("earOther", NpcActionPerita.earringCreateItem(21014), -1);
		if (failures > 0) {
			System.out.println("NpcActionPeritaTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionPeritaTest PASS");
	}
}
