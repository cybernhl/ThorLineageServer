package com.lineage;

import com.lineage.server.clientpackets.NpcActionElfUbDispatch;

/**
 * NpcActionElfUbDispatchTest 精靈/UB 段 route 邊界測試
 * （無 DB/server，CI 直接執行）：四屬性合併、morph
 * polyId 判定、haste 先於 morph、大小寫不敏感、
 * 未命中落回後段、null 拋 NPE 原行為。
 */
public class NpcActionElfUbDispatchTest {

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
		check("fire", NpcActionElfUbDispatch.route("fire", -1), 1);
		check("earthCase", NpcActionElfUbDispatch.route("EARTH", -1), 1);
		check("init", NpcActionElfUbDispatch.route("init", -1), 2);
		check("exp", NpcActionElfUbDispatch.route("exp", -1), 3);
		check("ent", NpcActionElfUbDispatch.route("ent", -1), 4);
		check("par", NpcActionElfUbDispatch.route("par", -1), 5);
		check("info", NpcActionElfUbDispatch.route("info", -1), 6);
		check("sco", NpcActionElfUbDispatch.route("sco", -1), 7);
		check("haste", NpcActionElfUbDispatch.route("haste", 2374), 8);
		check("morph", NpcActionElfUbDispatch.route("skeleton nbmorph",
				2374), 9);
		check("morphNo", NpcActionElfUbDispatch.route("unknown", -1), 0);
		check("buyNo", NpcActionElfUbDispatch.route("buy", -1), 0);
		boolean npe = false;
		try {
			NpcActionElfUbDispatch.route(null, -1);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("nullNpe", npe ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionElfUbDispatchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionElfUbDispatchTest PASS");
	}
}
