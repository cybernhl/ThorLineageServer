package com.lineage;

import com.lineage.server.clientpackets.NpcActionExpRestore;

/**
 * NpcActionExpRestoreTest 經驗恢復費用邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionExpRestoreTest {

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
		check("lv1Lawful", NpcActionExpRestore.cost(1, 0), 50);
		check("lv1Chaotic", NpcActionExpRestore.cost(1, -1), 100);
		check("lv44Lawful", NpcActionExpRestore.cost(44, 100), 96800);
		check("lv44Chaotic", NpcActionExpRestore.cost(44, -100), 193600);
		check("lv45Lawful", NpcActionExpRestore.cost(45, 0), 202500);
		check("lv45Chaotic", NpcActionExpRestore.cost(45, -1), 405000);
		check("lv50Lawful", NpcActionExpRestore.cost(50, 32767), 250000);
		check("lv0", NpcActionExpRestore.cost(0, 0), 0);
		check("lvNegative", NpcActionExpRestore.cost(-2, -1), 400);
		check("lawfulBoundary", NpcActionExpRestore.cost(10, 0), 5000);
		if (failures > 0) {
			System.out.println("NpcActionExpRestoreTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionExpRestoreTest PASS");
	}
}
