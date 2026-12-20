package com.lineage;

import com.lineage.server.clientpackets.NpcActionKarmaDoorTax;

/**
 * NpcActionKarmaDoorTaxTest 業管理者次元扉物價稅率參數邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionKarmaDoorTaxTest {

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
		check("npc80074", NpcActionKarmaDoorTax.isKarmaDoorNpc(80074) ? 1 : 0, 1);
		check("npc80057", NpcActionKarmaDoorTax.isKarmaDoorNpc(80057) ? 1 : 0, 1);
		check("npc80059", NpcActionKarmaDoorTax.isKarmaDoorNpc(80059) ? 1 : 0, 1);
		check("npc80062", NpcActionKarmaDoorTax.isKarmaDoorNpc(80062) ? 1 : 0, 1);
		check("npc80063No", NpcActionKarmaDoorTax.isKarmaDoorNpc(80063) ? 1 : 0, 0);
		check("taxPandora", NpcActionKarmaDoorTax.isTaxAction("pandora6") ? 1 : 0, 1);
		check("taxCold", NpcActionKarmaDoorTax.isTaxAction("COLD6") ? 1 : 0, 1);
		check("taxBalsim", NpcActionKarmaDoorTax.isTaxAction("balsim3") ? 1 : 0, 1);
		check("taxMellin", NpcActionKarmaDoorTax.isTaxAction("mellin3") ? 1 : 0, 1);
		check("taxGlen", NpcActionKarmaDoorTax.isTaxAction("glen3") ? 1 : 0, 1);
		check("taxUnknown", NpcActionKarmaDoorTax.isTaxAction("set") ? 1 : 0, 0);
		check("soulBelow", NpcActionKarmaDoorTax.canSoulCrystal(9999999) ? 1 : 0, 0);
		check("soulAt", NpcActionKarmaDoorTax.canSoulCrystal(10000000) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionKarmaDoorTaxTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionKarmaDoorTaxTest PASS");
	}
}
