package com.lineage;

import com.lineage.server.clientpackets.NpcActionAliceSmith;

/**
 * NpcActionAliceSmithTest alice 製作參數邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionAliceSmithTest {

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
		check("smith80052", NpcActionAliceSmith.isSmithNpc(80052) ? 1 : 0, 1);
		check("smith80053", NpcActionAliceSmith.isSmithNpc(80053) ? 1 : 0, 1);
		check("smith80055No", NpcActionAliceSmith.isSmithNpc(80055) ? 1 : 0, 0);
		check("firstMaterial", NpcActionAliceSmith.aliceParams(40991)[0], 40995);
		check("firstReq", NpcActionAliceSmith.aliceParams(40991)[3], -1);
		check("midCount", NpcActionAliceSmith.aliceParams(198)[1], 50);
		check("midCreate", NpcActionAliceSmith.aliceParams(199)[2], 200);
		check("lastReq", NpcActionAliceSmith.aliceParams(202)[3], -8);
		check("lastSuccess", NpcActionAliceSmith.aliceParams(202)[4], 8);
		check("final203Zero", NpcActionAliceSmith.aliceParams(203)[0], 0);
		check("unknownZero", NpcActionAliceSmith.aliceParams(0)[0], 0);
		check("scanFirst", NpcActionAliceSmith.materialScanOrder()[0], 40991);
		check("scanLast", NpcActionAliceSmith.materialScanOrder()[8], 203);
		check("scanLength", NpcActionAliceSmith.materialScanOrder().length, 9);
		if (failures > 0) {
			System.out.println("NpcActionAliceSmithTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionAliceSmithTest PASS");
	}
}
