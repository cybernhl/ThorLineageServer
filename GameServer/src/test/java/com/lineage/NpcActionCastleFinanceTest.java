package com.lineage;

import com.lineage.server.clientpackets.NpcActionCastleFinance;

/**
 * NpcActionCastleFinanceTest 城堡財務判定邊界測試
 * （無 DB/server，CI 直接執行）：城主判定與空分支動作。
 */
public class NpcActionCastleFinanceTest {

	private static int failures = 0;

	private static void check(final String name, final boolean actual,
			final boolean expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected
					+ " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		check("castle0", NpcActionCastleFinance.isCastleOwner(0), false);
		check("castle1", NpcActionCastleFinance.isCastleOwner(1), true);
		check("castle8", NpcActionCastleFinance.isCastleOwner(8), true);
		check("castleNeg", NpcActionCastleFinance.isCastleOwner(-1), true);
		check("tax", NpcActionCastleFinance.isNoOpFinanceAction("tax"), true);
		check("taxCase", NpcActionCastleFinance.isNoOpFinanceAction("TAX"), true);
		check("employ", NpcActionCastleFinance.isNoOpFinanceAction("employ"), true);
		check("arrange", NpcActionCastleFinance.isNoOpFinanceAction("arrange"), true);
		check("inexNotNoOp", NpcActionCastleFinance.isNoOpFinanceAction("inex"), false);
		check("emptyNotNoOp", NpcActionCastleFinance.isNoOpFinanceAction(""), false);
		boolean threw = false;
		try {
			NpcActionCastleFinance.noOp("inex");
		} catch (final IllegalArgumentException e) {
			threw = true;
		}
		check("noOpRejectsInex", threw, true);
		boolean ok = true;
		try {
			NpcActionCastleFinance.noOp("tax");
		} catch (final RuntimeException e) {
			ok = false;
		}
		check("noOpTaxOk", ok, true);
		if (failures > 0) {
			System.out.println("NpcActionCastleFinanceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionCastleFinanceTest PASS");
	}
}
