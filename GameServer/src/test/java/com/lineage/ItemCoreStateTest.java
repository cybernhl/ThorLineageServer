package com.lineage;

import java.sql.Timestamp;

import com.lineage.server.model.ItemCoreState;

/** ItemCoreStateTest 物品核心邊界測試（無 DB/server，CI 直接執行）。 */
public class ItemCoreStateTest {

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
		final ItemCoreState s = new ItemCoreState();
		check("initCount1", s.getCount(), 1);
		check("initItemId", s.getItemId(), 0);
		check("initEquipped", s.isEquipped() ? 1 : 0, 0);
		check("initEquippedTemp", s.isEquippedTemp() ? 1 : 0, 0);
		check("initIdentified", s.isIdentified() ? 1 : 0, 0);
		check("initLastWeight", s.getLastWeight(), 0);
		check("initGamnoNull", s.getGamno() == null ? 1 : 0, 1);
		check("initLastUsedNull", s.getLastUsed() == null ? 1 : 0, 1);
		s.setCount(0);
		check("countZeroKept", s.getCount(), 0);
		s.setCount(-5);
		check("countNegativeKept", s.getCount(), -5);
		s.setItemId(40308);
		check("itemId", s.getItemId(), 40308);
		s.setEquipped(true);
		check("equippedTrue", s.isEquipped() ? 1 : 0, 1);
		s.setEquippedTemp(true);
		check("equippedTempTrue", s.isEquippedTemp() ? 1 : 0, 1);
		s.setIdentified(true);
		check("identifiedTrue", s.isIdentified() ? 1 : 0, 1);
		s.setLastWeight(120);
		check("lastWeight", s.getLastWeight(), 120);
		s.setGamno("g1");
		check("gamno", "g1".equals(s.getGamno()) ? 1 : 0, 1);
		final Timestamp t = new Timestamp(123456789L);
		s.setLastUsed(t);
		check("lastUsedSameRef", s.getLastUsed() == t ? 1 : 0, 1);
		final ItemCoreState other = new ItemCoreState();
		check("independenceCount", other.getCount(), 1);
		check("independenceEquipped", other.isEquipped() ? 1 : 0, 0);
		if (failures > 0) {
			System.out.println("ItemCoreStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ItemCoreStateTest PASS");
	}
}
