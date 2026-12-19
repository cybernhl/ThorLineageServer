package com.lineage;

import com.lineage.server.model.ItemProtectState;

/** ItemProtectStateTest 物品保護邊界測試（無 DB/server，CI 直接執行）。 */
public class ItemProtectStateTest {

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
		final ItemProtectState s = new ItemProtectState();

		checkBool("initProctect", s.getproctect(), false);
		check("initRom", s.getProctectRom(), 0);
		check("initType", s.getProctectType(), 0);
		check("initCardUse", s.get_card_use(), 0);
		check("initOwner", s.getItemOwnerId(), 0);

		s.setproctect(true);
		checkBool("proctectTrue", s.getproctect(), true);
		s.setProctectRom(-3);
		check("romNegNoClamp", s.getProctectRom(), -3);
		s.setProctectType(2);
		check("type2", s.getProctectType(), 2);
		s.set_card_use(1);
		check("cardUse1", s.get_card_use(), 1);
		s.set_card_use(99);
		check("cardUseNoRangeCheck", s.get_card_use(), 99);
		s.setItemOwnerId(12345);
		check("owner", s.getItemOwnerId(), 12345);

		final ItemProtectState other = new ItemProtectState();
		checkBool("independence", other.getproctect(), false);

		if (failures > 0) {
			System.out.println("ItemProtectStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ItemProtectStateTest PASS");
	}
}
