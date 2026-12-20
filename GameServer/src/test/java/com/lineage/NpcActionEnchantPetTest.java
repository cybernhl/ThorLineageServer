package com.lineage;

import com.lineage.server.clientpackets.NpcActionEnchantPet;
import com.lineage.server.model.skill.L1SkillId;

/**
 * NpcActionEnchantPetTest 強化技能對照邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionEnchantPetTest {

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
		check("encw", NpcActionEnchantPet.enchantSkillId("encw"), L1SkillId.ENCHANT_WEAPON);
		check("encwCase", NpcActionEnchantPet.enchantSkillId("ENCW"), L1SkillId.ENCHANT_WEAPON);
		check("enca", NpcActionEnchantPet.enchantSkillId("enca"), L1SkillId.BLESSED_ARMOR);
		check("encaCase", NpcActionEnchantPet.enchantSkillId("EnCa"), L1SkillId.BLESSED_ARMOR);
		check("encwValue12", NpcActionEnchantPet.enchantSkillId("encw"), 12);
		check("encaValue21", NpcActionEnchantPet.enchantSkillId("enca"), 21);
		check("unknown", NpcActionEnchantPet.enchantSkillId("enc"), 0);
		check("empty", NpcActionEnchantPet.enchantSkillId(""), 0);
		check("depositNotEnchant", NpcActionEnchantPet.enchantSkillId("depositnpc"), 0);
		boolean npe = false;
		try {
			NpcActionEnchantPet.enchantSkillId(null);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("nullNpe", npe ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionEnchantPetTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionEnchantPetTest PASS");
	}
}
