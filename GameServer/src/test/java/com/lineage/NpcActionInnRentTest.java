package com.lineage;

import com.lineage.server.clientpackets.NpcActionInnRent;

/**
 * NpcActionInnRentTest 旅館租用判定邊界測試（無 DB/server，
 * CI 直接執行）：已租/滿房門檻/canRent/無動作。
 */
public class NpcActionInnRentTest {

	private static int failures = 0;

	private static void check(final String name, final String actual,
			final String expected) {
		if (expected == null ? actual != null : !expected.equals(actual)) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected
					+ " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		check("rentHall", NpcActionInnRent.rentOutcome(true, true, 0, false, false), "inn15");
		check("rentRoom", NpcActionInnRent.rentOutcome(true, false, 0, false, false), "inn5");
		check("rentBeatsFull", NpcActionInnRent.rentOutcome(true, false, 99, true, false), "inn5");
		check("roomFull12", NpcActionInnRent.rentOutcome(false, false, 12, true, false), "inn6");
		check("room11CanRent", NpcActionInnRent.rentOutcome(false, false, 11, true, false), "canRent");
		check("hallFull4", NpcActionInnRent.rentOutcome(false, false, 4, true, true), "inn16");
		check("hall3CanRent", NpcActionInnRent.rentOutcome(false, false, 3, true, true), "canRent");
		check("room4NotFull", NpcActionInnRent.rentOutcome(false, false, 4, false, false), null);
		check("noneRoom", NpcActionInnRent.rentOutcome(false, false, 0, false, false), null);
		check("noneHall", NpcActionInnRent.rentOutcome(false, true, 0, false, true), null);
		check("hallRentHall", NpcActionInnRent.rentOutcome(true, true, 4, true, true), "inn15");
		check("roomOverFull", NpcActionInnRent.rentOutcome(false, false, 13, false, false), "inn6");
		if (failures > 0) {
			System.out.println("NpcActionInnRentTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionInnRentTest PASS");
	}
}
