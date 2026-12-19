package com.lineage;

import com.lineage.server.model.ItemDurabilityChargeState;

/** ItemDurabilityChargeStateTest 物品耐久/次數邊界測試（無 DB/server，CI 直接執行）。 */
public class ItemDurabilityChargeStateTest {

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
		final ItemDurabilityChargeState s = new ItemDurabilityChargeState();

		check("initDurability", s.getDurability(), 0);
		check("initChargeCount", s.getChargeCount(), 0);
		check("initRemainingTime", s.getRemainingTime(), 0);
		s.setDurability(50);
		check("durability50", s.getDurability(), 50);
		s.setDurability(127);
		check("durabilityExact127", s.getDurability(), 127);
		s.setDurability(128);
		check("durabilityClamp127", s.getDurability(), 127);
		s.setDurability(-1);
		check("durabilityClamp0", s.getDurability(), 0);
		s.setChargeCount(10);
		check("chargeCount10", s.getChargeCount(), 10);
		s.setChargeCount(-3);
		check("chargeCountNegativeKept", s.getChargeCount(), -3);
		s.setRemainingTime(3600);
		check("remainingTime3600", s.getRemainingTime(), 3600);
		s.setRemainingTime(-99);
		check("remainingTimeNegativeKept", s.getRemainingTime(), -99);

		final ItemDurabilityChargeState other = new ItemDurabilityChargeState();
		check("independenceDurability", other.getDurability(), 0);
		check("independenceChargeCount", other.getChargeCount(), 0);

		if (failures > 0) {
			System.out.println("ItemDurabilityChargeStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ItemDurabilityChargeStateTest PASS");
	}
}
