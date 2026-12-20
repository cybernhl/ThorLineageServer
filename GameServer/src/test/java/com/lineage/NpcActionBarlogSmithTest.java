package com.lineage;

import com.lineage.server.clientpackets.NpcActionBarlogSmith;

/**
 * NpcActionBarlogSmithTest 巴洛古鍛冶屋參數邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionBarlogSmithTest {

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
		check("smith80072", NpcActionBarlogSmith.isSmithNpc(80072) ? 1 : 0, 1);
		check("smith80073No", NpcActionBarlogSmith.isSmithNpc(80073) ? 1 : 0, 0);
		check("menu0", "lsmitha".equals(NpcActionBarlogSmith.menuHtml("0")) ? 1 : 0, 1);
		check("menu6Empty", "".equals(NpcActionBarlogSmith.menuHtml("6")) ? 1 : 0, 1);
		check("menu8", "lsmithh".equals(NpcActionBarlogSmith.menuHtml("8")) ? 1 : 0, 1);
		check("menuUnknown", NpcActionBarlogSmith.menuHtml("9") == null ? 1 : 0, 1);
		check("reqA", NpcActionBarlogSmith.craftRequiredLevel("a"), 1);
		check("reqH", NpcActionBarlogSmith.craftRequiredLevel("H"), 8);
		check("reqUnknown", NpcActionBarlogSmith.craftRequiredLevel("z"), 0);
		check("matA0", NpcActionBarlogSmith.craftMaterials("a")[0], 20158);
		check("countD1", NpcActionBarlogSmith.craftCounts("d")[1], 20);
		check("createH", NpcActionBarlogSmith.craftCreateItem("h"), 20031);
		check("failG", "lsmithgg".equals(NpcActionBarlogSmith.craftFailureHtml("g")) ? 1 : 0, 1);
		check("failUnknown", NpcActionBarlogSmith.craftFailureHtml("z") == null ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionBarlogSmithTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionBarlogSmithTest PASS");
	}
}
