package com.lineage;

import com.lineage.server.model.ItemMagicModifierState;

/** ItemMagicModifierStateTest 物品魔法修正邊界測試（無 DB/server，CI 直接執行）。 */
public class ItemMagicModifierStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final ItemMagicModifierState s = new ItemMagicModifierState();

		check("initAc", s.getAcByMagic(), 0);
		check("initDmg", s.getDmgByMagic(), 0);
		check("initHoly", s.getHolyDmgByMagic(), 0);
		check("initHit", s.getHitByMagic(), 0);

		s.setAcByMagic(-5);
		check("acNegNoClamp", s.getAcByMagic(), -5);
		s.setDmgByMagic(10);
		check("dmg10", s.getDmgByMagic(), 10);
		s.setDmgByMagic(3);
		check("dmgAssignNotAdd", s.getDmgByMagic(), 3);
		s.setHolyDmgByMagic(7);
		check("holy7", s.getHolyDmgByMagic(), 7);
		s.setHitByMagic(-2);
		check("hitNegNoClamp", s.getHitByMagic(), -2);

		final ItemMagicModifierState other = new ItemMagicModifierState();
		check("independence", other.getDmgByMagic(), 0);

		if (failures > 0) {
			System.out.println("ItemMagicModifierStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ItemMagicModifierStateTest PASS");
	}
}
