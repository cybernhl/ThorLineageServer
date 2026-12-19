package com.lineage;

import com.lineage.server.model.ItemEnchantState;

/** ItemEnchantStateTest item enchant邊界測試（無 DB/server，CI 直接執行）。 */
public class ItemEnchantStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	private static void checkBool(final String name, final boolean actual, final boolean expected) {
		check(name, actual ? 1 : 0, expected ? 1 : 0);
	}

	public static void main(final String[] args) {
		final ItemEnchantState s = new ItemEnchantState();

		check("initEnchantLevel", s.getEnchantLevel(), 0);
		check("initBless", s.getBless(), 0);
		check("initAttrKind", s.getAttrEnchantKind(), 0);
		check("initAttrLevel", s.getAttrEnchantLevel(), 0);
		s.setEnchantLevel(10);
		check("enchant10", s.getEnchantLevel(), 10);
		s.setEnchantLevel(-5);
		check("enchantNegativeNoClamp", s.getEnchantLevel(), -5);
		s.setBless(128);
		check("bless128", s.getBless(), 128);
		s.setBless(999);
		check("blessNoRangeCheck", s.getBless(), 999);
		s.setAttrEnchantKind(4);
		check("attrKind4", s.getAttrEnchantKind(), 4);
		s.setAttrEnchantLevel(5);
		check("attrLevel5", s.getAttrEnchantLevel(), 5);
		s.setAttrEnchantLevel(99);
		check("attrLevelNoClamp", s.getAttrEnchantLevel(), 99);

		final ItemEnchantState other = new ItemEnchantState();
		check("independenceEnchant", other.getEnchantLevel(), 0);
		check("independenceBless", other.getBless(), 0);


		if (failures > 0) {
			System.out.println("ItemEnchantStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ItemEnchantStateTest PASS");
	}
}
