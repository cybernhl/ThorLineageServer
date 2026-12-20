package com.lineage;

import com.lineage.server.clientpackets.NpcActionCastleDoor;

/** NpcActionCastleDoorTest 開關門判定邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcActionCastleDoorTest {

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
		check("open", NpcActionCastleDoor.doorAction("open"), 1);
		check("close", NpcActionCastleDoor.doorAction("close"), -1);
		check("openUpper", NpcActionCastleDoor.doorAction("OPEN"), 1);
		check("closeMixed", NpcActionCastleDoor.doorAction("Close"), -1);
		check("empty", NpcActionCastleDoor.doorAction(""), 0);
		check("other", NpcActionCastleDoor.doorAction("enter"), 0);
		check("openSpace", NpcActionCastleDoor.doorAction(" open"), 0);
		check("closeSpace", NpcActionCastleDoor.doorAction("close "), 0);
		check("openSuffix", NpcActionCastleDoor.doorAction("open1"), 0);
		check("closePrefix", NpcActionCastleDoor.doorAction("clos"), 0);

		boolean npe = false;
		try {
			NpcActionCastleDoor.doorAction(null);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("nullNpe", npe ? 1 : 0, 1);

		if (failures > 0) {
			System.out.println("NpcActionCastleDoorTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionCastleDoorTest PASS");
	}
}
