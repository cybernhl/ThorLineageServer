package com.lineage;

import com.lineage.server.clientpackets.NpcActionCastleDispatch;

/**
 * NpcActionCastleDispatchTest 城堡段 route 邊界測試
 * （無 DB/server，CI 直接執行）：十四個 action 順序、
 * noOp 三字串、大小寫不敏感、未命中落回後段、
 * null 拋 NPE 原行為。
 */
public class NpcActionCastleDispatchTest {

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
		check("openigate", NpcActionCastleDispatch.route("openigate"), 1);
		check("closeigate", NpcActionCastleDispatch.route("CLOSEIGATE"), 2);
		check("askwartime", NpcActionCastleDispatch.route("askwartime"), 3);
		check("inex", NpcActionCastleDispatch.route("inex"), 4);
		check("tax", NpcActionCastleDispatch.route("tax"), 5);
		check("withdrawal", NpcActionCastleDispatch.route("withdrawal"), 6);
		check("cdeposit", NpcActionCastleDispatch.route("cdeposit"), 7);
		check("employ", NpcActionCastleDispatch.route("employ"), 8);
		check("arrange", NpcActionCastleDispatch.route("arrange"), 9);
		check("castlegate", NpcActionCastleDispatch.route("castlegate"), 10);
		check("encw", NpcActionCastleDispatch.route("encw"), 11);
		check("enca", NpcActionCastleDispatch.route("enca"), 12);
		check("depositnpc", NpcActionCastleDispatch.route("depositnpc"), 13);
		check("withdrawnpc",
				NpcActionCastleDispatch.route("withdrawnpc"), 14);
		check("openNo", NpcActionCastleDispatch.route("open"), 0);
		check("buyNo", NpcActionCastleDispatch.route("buy"), 0);
		boolean npe = false;
		try {
			NpcActionCastleDispatch.route(null);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("nullNpe", npe ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionCastleDispatchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionCastleDispatchTest PASS");
	}
}
