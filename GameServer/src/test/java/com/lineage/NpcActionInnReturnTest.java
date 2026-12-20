package com.lineage;

import com.lineage.server.clientpackets.NpcActionInnReturn;

/**
 * NpcActionInnReturnTest 旅館進入座標邊界測試（無 DB/server，
 * CI 直接執行）：八旅館座標表與未知 null。
 */
public class NpcActionInnReturnTest {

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
		check("70012len", NpcActionInnReturn.innEnterData(70012).length, 6);
		check("70012roomMap", NpcActionInnReturn.innEnterData(70012)[2], 16384);
		check("70012hallMap", NpcActionInnReturn.innEnterData(70012)[5], 16896);
		check("70019roomMap", NpcActionInnReturn.innEnterData(70019)[2], 17408);
		check("70031hallX", NpcActionInnReturn.innEnterData(70031)[3], 32744);
		check("70065roomY", NpcActionInnReturn.innEnterData(70065)[1], 32803);
		check("70070hallMap", NpcActionInnReturn.innEnterData(70070)[5], 20992);
		check("70075roomMap", NpcActionInnReturn.innEnterData(70075)[2], 21504);
		check("70084hallMap", NpcActionInnReturn.innEnterData(70084)[5], 23040);
		check("70096hallMap", NpcActionInnReturn.innEnterData(70096)[5], 24064);
		check("unknownNull", NpcActionInnReturn.innEnterData(70013) == null ? 1 : 0, 1);
		check("zeroNull", NpcActionInnReturn.innEnterData(0) == null ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionInnReturnTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionInnReturnTest PASS");
	}
}
