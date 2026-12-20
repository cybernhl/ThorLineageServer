package com.lineage;

import com.lineage.server.clientpackets.NpcActionHouseKeeper;

/**
 * NpcActionHouseKeeperTest 小屋 tel 對照邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionHouseKeeperTest {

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
		check("tel0", NpcActionHouseKeeper.telIndex("tel0"), 0);
		check("tel1", NpcActionHouseKeeper.telIndex("tel1"), 1);
		check("tel2", NpcActionHouseKeeper.telIndex("tel2"), 2);
		check("tel3", NpcActionHouseKeeper.telIndex("tel3"), 3);
		check("telCase", NpcActionHouseKeeper.telIndex("TEL2"), 2);
		check("tel4Unknown", NpcActionHouseKeeper.telIndex("tel4"), -1);
		check("telUnknown", NpcActionHouseKeeper.telIndex("tel"), -1);
		check("emptyUnknown", NpcActionHouseKeeper.telIndex(""), -1);
		check("nameUnknown", NpcActionHouseKeeper.telIndex("name"), -1);
		boolean npe = false;
		try {
			NpcActionHouseKeeper.telIndex(null);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("nullNpe", npe ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionHouseKeeperTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionHouseKeeperTest PASS");
	}
}
