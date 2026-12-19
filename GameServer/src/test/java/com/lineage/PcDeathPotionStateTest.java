package com.lineage;

import com.lineage.server.model.PcDeathPotionState;

/** PcDeathPotionState 死亡時間/藥水回復邊界測試（無 DB/server，CI 直接執行）。 */
public class PcDeathPotionStateTest {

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
		final PcDeathPotionState s = new PcDeathPotionState();

		check("initDeleteTime", s.get_delete_time(), 0);
		check("initUpHpPotion", s.get_up_hp_potion(), 0);

		s.set_delete_time(1700000000);
		check("deleteTimeSet", s.get_delete_time(), 1700000000);
		s.set_delete_time(0);
		check("deleteTimeBackToZero", s.get_delete_time(), 0);
		s.set_delete_time(-1);
		check("deleteTimeNegativeNoClamp", s.get_delete_time(), -1);

		s.set_up_hp_potion(50);
		check("upHpPotionSet", s.get_up_hp_potion(), 50);
		s.set_up_hp_potion(999);
		check("upHpPotionOver100NoClamp", s.get_up_hp_potion(), 999);
		s.set_up_hp_potion(-10);
		check("upHpPotionNegativeNoClamp", s.get_up_hp_potion(), -10);

		check("deleteIndependent", s.get_delete_time(), -1);
		final PcDeathPotionState other = new PcDeathPotionState();
		check("instanceIndependent", other.get_up_hp_potion(), 0);

		if (failures > 0) {
			System.out.println("PcDeathPotionStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcDeathPotionStateTest PASS");
	}
}
