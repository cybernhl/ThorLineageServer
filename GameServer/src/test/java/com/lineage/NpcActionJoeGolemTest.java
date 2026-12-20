package com.lineage;

import com.lineage.server.clientpackets.NpcActionJoeGolem;

/**
 * NpcActionJoeGolemTest Joe 石像鬼參數邊界測試（無 DB/server，CI 直接執行）。
 */
public class NpcActionJoeGolemTest {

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
		check("npc71252", NpcActionJoeGolem.isJoeGolemNpc(71252) ? 1 : 0, 1);
		check("npc71253No", NpcActionJoeGolem.isJoeGolemNpc(71253) ? 1 : 0, 0);
		check("weaponA", NpcActionJoeGolem.newWeaponId("A"), 259);
		check("weaponB", NpcActionJoeGolem.newWeaponId("B"), 260);
		check("weaponC", NpcActionJoeGolem.newWeaponId("C"), 262);
		check("weaponD", NpcActionJoeGolem.newWeaponId("D"), 261);
		check("weaponE", NpcActionJoeGolem.newWeaponId("E"), 263);
		check("weaponF", NpcActionJoeGolem.newWeaponId("F"), 264);
		check("weaponOther", NpcActionJoeGolem.newWeaponId("G"), 0);
		check("enchant", NpcActionJoeGolem.requiredEnchant(), 7);
		check("crystal", NpcActionJoeGolem.crystalCount(), 1000);
		check("courage", NpcActionJoeGolem.courageCrystalCount(), 10);
		if (failures > 0) {
			System.out.println("NpcActionJoeGolemTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionJoeGolemTest PASS");
	}
}
