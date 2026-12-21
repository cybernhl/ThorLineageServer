package com.lineage;

import com.lineage.server.clientpackets.NpcActionBasicDispatch;

/**
 * NpcActionBasicDispatchTest 基本段 route 邊界測試
 * （無 DB/server，CI 直接執行）：十個 action 順序、
 * hall 商人旗標、大小寫不敏感、未命中落回後段、
 * null 拋 NPE 原行為。
 */
public class NpcActionBasicDispatchTest {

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
		check("buy", NpcActionBasicDispatch.route("buy", false), 1);
		check("sellCase", NpcActionBasicDispatch.route("SELL", false), 2);
		check("retrieve", NpcActionBasicDispatch.route("retrieve", false), 3);
		check("retrieveElven",
				NpcActionBasicDispatch.route("retrieve-elven", false), 4);
		check("retrievePledge",
				NpcActionBasicDispatch.route("retrieve-pledge", false), 5);
		check("get", NpcActionBasicDispatch.route("get", false), 6);
		check("room", NpcActionBasicDispatch.route("room", false), 7);
		check("hallMerchant", NpcActionBasicDispatch.route("hall", true), 8);
		check("hallNonMerchant",
				NpcActionBasicDispatch.route("hall", false), 0);
		check("return", NpcActionBasicDispatch.route("return", false), 9);
		check("enter", NpcActionBasicDispatch.route("enter", false), 10);
		check("openigateNo",
				NpcActionBasicDispatch.route("openigate", true), 0);
		check("emptyNo", NpcActionBasicDispatch.route("", true), 0);
		boolean npe = false;
		try {
			NpcActionBasicDispatch.route(null, true);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("nullNpe", npe ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionBasicDispatchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionBasicDispatchTest PASS");
	}
}
