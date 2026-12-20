package com.lineage;

import com.lineage.server.clientpackets.NpcActionUbHandler;

/**
 * NpcActionUbEntRouteTest UB ent 分流邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionUbEntRouteTest {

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
		check("haunted80085", NpcActionUbHandler.entRoute(80085), 1);
		check("haunted80086", NpcActionUbHandler.entRoute(80086), 1);
		check("haunted80087", NpcActionUbHandler.entRoute(80087), 1);
		check("watch50038", NpcActionUbHandler.entRoute(50038), 2);
		check("watch50042", NpcActionUbHandler.entRoute(50042), 2);
		check("watch50029", NpcActionUbHandler.entRoute(50029), 2);
		check("watch50019", NpcActionUbHandler.entRoute(50019), 2);
		check("watch50062", NpcActionUbHandler.entRoute(50062), 2);
		check("enterUnknown", NpcActionUbHandler.entRoute(50039), 0);
		check("enterZero", NpcActionUbHandler.entRoute(0), 0);
		check("isHauntedTrue",
				NpcActionUbHandler.isHauntedHouseNpc(80086) ? 1 : 0, 1);
		check("isHauntedFalse",
				NpcActionUbHandler.isHauntedHouseNpc(80088) ? 1 : 0, 0);
		if (failures > 0) {
			System.out.println("NpcActionUbEntRouteTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionUbEntRouteTest PASS");
	}
}
