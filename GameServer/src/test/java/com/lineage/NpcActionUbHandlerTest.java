package com.lineage;

import com.lineage.server.clientpackets.NpcActionUbHandler;

/** NpcActionUbHandlerTest UB/鬼屋入場判定邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcActionUbHandlerTest {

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
		// UB: 時間外優先於競技中與滿員
		check("ubInactive", NpcActionUbHandler.ubEnterRejection(false, true,
				true, 99, 10), "colos2");
		check("ubCannotEnter", NpcActionUbHandler.ubEnterRejection(true,
				false, true, 99, 10), "colos2");
		check("ubInactiveCannotEnter",
				NpcActionUbHandler.ubEnterRejection(false, false, false, 0,
						10),
				"colos2");
		// UB: 競技中優先於滿員
		check("ubNowUb", NpcActionUbHandler.ubEnterRejection(true, true,
				true, 99, 10), "colos1");
		check("ubNowUbNotFull", NpcActionUbHandler.ubEnterRejection(true,
				true, true, 0, 10), "colos1");
		// UB: 滿員含等號
		check("ubFullEqual", NpcActionUbHandler.ubEnterRejection(true, true,
				false, 10, 10), "colos4");
		check("ubFullOver", NpcActionUbHandler.ubEnterRejection(true, true,
				false, 11, 10), "colos4");
		check("ubFullZeroMax", NpcActionUbHandler.ubEnterRejection(true, true,
				false, 0, 0), "colos4");
		// UB: 可入場
		check("ubEnterOk", NpcActionUbHandler.ubEnterRejection(true, true,
				false, 9, 10), null);
		check("ubEnterEmpty", NpcActionUbHandler.ubEnterRejection(true, true,
				false, 0, 10), null);
		// 鬼屋: 進行中優先於滿員
		check("hhPlaying", NpcActionUbHandler.hauntedHouseRejection(true, 99),
				1182);
		check("hhPlayingNotFull",
				NpcActionUbHandler.hauntedHouseRejection(true, 0), 1182);
		// 鬼屋: 滿 10 人含等號
		check("hhFullEqual",
				NpcActionUbHandler.hauntedHouseRejection(false, 10), 1184);
		check("hhFullOver",
				NpcActionUbHandler.hauntedHouseRejection(false, 11), 1184);
		// 鬼屋: 可入場
		check("hhEnter9", NpcActionUbHandler.hauntedHouseRejection(false, 9),
				0);
		check("hhEnter0", NpcActionUbHandler.hauntedHouseRejection(false, 0),
				0);

		if (failures > 0) {
			System.out.println("NpcActionUbHandlerTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionUbHandlerTest PASS");
	}
}
