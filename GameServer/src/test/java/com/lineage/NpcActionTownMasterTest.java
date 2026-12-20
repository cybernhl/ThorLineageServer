package com.lineage;

import com.lineage.server.clientpackets.NpcActionTownMaster;

/**
 * NpcActionTownMasterTest 村莊管理人參數邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionTownMasterTest {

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
		check("townSet", NpcActionTownMaster.isTownAction("set") ? 1 : 0, 1);
		check("townClear", NpcActionTownMaster.isTownAction("CLEAR") ? 1 : 0, 1);
		check("townAsk", NpcActionTownMaster.isTownAction("ask") ? 1 : 0, 1);
		check("townUnknown", NpcActionTownMaster.isTownAction("pandora6") ? 1 : 0, 0);
		check("validTown0", NpcActionTownMaster.isValidTownId(0) ? 1 : 0, 0);
		check("validTown1", NpcActionTownMaster.isValidTownId(1) ? 1 : 0, 1);
		check("validTown10", NpcActionTownMaster.isValidTownId(10) ? 1 : 0, 1);
		check("validTown11", NpcActionTownMaster.isValidTownId(11) ? 1 : 0, 0);
		check("cost10", NpcActionTownMaster.registerCost(10), 1000);
		check("cost50", NpcActionTownMaster.registerCost(50), 25000);
		check("level9", NpcActionTownMaster.canRegisterLevel(9) ? 1 : 0, 0);
		check("level10", NpcActionTownMaster.canRegisterLevel(10) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionTownMasterTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionTownMasterTest PASS");
	}
}
