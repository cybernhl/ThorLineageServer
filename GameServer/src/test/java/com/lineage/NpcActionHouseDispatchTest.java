package com.lineage;

import com.lineage.server.clientpackets.NpcActionHouseDispatch;

/**
 * NpcActionHouseDispatchTest 房屋段 route 邊界測試
 * （無 DB/server，CI 直接執行）：open/close 合併、
 * tel0-3 合併、hall 管家旗標、大小寫不敏感、
 * 未命中落回後段、null 拋 NPE 原行為。
 */
public class NpcActionHouseDispatchTest {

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
		check("open", NpcActionHouseDispatch.route("open", false), 1);
		check("closeCase", NpcActionHouseDispatch.route("CLOSE", false), 1);
		check("expel", NpcActionHouseDispatch.route("expel", false), 2);
		check("pay", NpcActionHouseDispatch.route("pay", false), 3);
		check("payfee", NpcActionHouseDispatch.route("payfee", false), 4);
		check("name", NpcActionHouseDispatch.route("name", false), 5);
		check("rem", NpcActionHouseDispatch.route("rem", false), 6);
		check("tel0", NpcActionHouseDispatch.route("tel0", false), 7);
		check("tel3", NpcActionHouseDispatch.route("tel3", false), 7);
		check("tel4No", NpcActionHouseDispatch.route("tel4", false), 0);
		check("upgrade", NpcActionHouseDispatch.route("upgrade", false), 8);
		check("hallKeeper", NpcActionHouseDispatch.route("hall", true), 9);
		check("hallNonKeeper", NpcActionHouseDispatch.route("hall", false), 0);
		check("fireNo", NpcActionHouseDispatch.route("fire", true), 0);
		boolean npe = false;
		try {
			NpcActionHouseDispatch.route(null, true);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("nullNpe", npe ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionHouseDispatchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionHouseDispatchTest PASS");
	}
}
