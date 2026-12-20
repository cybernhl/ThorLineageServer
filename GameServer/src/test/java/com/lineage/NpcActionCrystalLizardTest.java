package com.lineage;

import com.lineage.server.clientpackets.NpcActionCrystalLizard;

/**
 * NpcActionCrystalLizardTest 水晶試練蜥蜴長老參數邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionCrystalLizardTest {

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
		check("npc71090", NpcActionCrystalLizard.isCrystalLizardNpc(71090) ? 1 : 0, 1);
		check("npc71091", NpcActionCrystalLizard.isCrystalLizardNpc(71091) ? 1 : 0, 1);
		check("npc71074", NpcActionCrystalLizard.isCrystalLizardNpc(71074) ? 1 : 0, 1);
		check("npc80079No", NpcActionCrystalLizard.isCrystalLizardNpc(80079) ? 1 : 0, 0);
		check("weapon246", NpcActionCrystalLizard.isCrystalWeapon(246) ? 1 : 0, 1);
		check("weapon249", NpcActionCrystalLizard.isCrystalWeapon(249) ? 1 : 0, 1);
		check("weapon245No", NpcActionCrystalLizard.isCrystalWeapon(245) ? 1 : 0, 0);
		check("weapon40660No", NpcActionCrystalLizard.isCrystalWeapon(40660) ? 1 : 0, 0);
		check("giveItem0", NpcActionCrystalLizard.crystalGiveItem(0), 246);
		check("giveItem4", NpcActionCrystalLizard.crystalGiveItem(4), 40660);
		check("giveItem5", NpcActionCrystalLizard.crystalGiveItem(5), -1);
		check("giveAmt4", NpcActionCrystalLizard.crystalGiveAmount(4), 5);
		check("giveAmtNeg", NpcActionCrystalLizard.crystalGiveAmount(-1), -1);
		check("lizardA", NpcActionCrystalLizard.lizardHtml("A").equals("lelder5") ? 1 : 0, 1);
		check("lizardC", NpcActionCrystalLizard.lizardHtml("c").equals("lelder13") ? 1 : 0, 1);
		check("lizardNull", NpcActionCrystalLizard.lizardHtml("D") == null ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionCrystalLizardTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionCrystalLizardTest PASS");
	}
}
