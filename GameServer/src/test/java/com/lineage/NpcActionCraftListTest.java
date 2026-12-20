package com.lineage;

import java.util.HashMap;
import java.util.Map;

import com.lineage.server.clientpackets.NpcActionCraftList;

/** NpcActionCraftListTest 製作清單鍵/收集邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcActionCraftListTest {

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

	private static void checkStr(final String name, final String actual,
			final String expected) {
		final boolean eq = expected == null ? actual == null
				: expected.equals(actual);
		if (!eq) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected
					+ " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final String[] keys = NpcActionCraftList.craftKeys(70514);
		check("keysLength", keys.length, 41);
		checkStr("keyA", keys[0], "70514A");
		checkStr("keyZ", keys[25], "70514Z");
		checkStr("keyA1", keys[26], "70514a1");
		checkStr("keyA15", keys[40], "70514a15");
		checkStr("keyB", keys[1], "70514B");
		checkStr("keyA9", keys[34], "70514a9");
		checkStr("keyA10", keys[35], "70514a10");

		final Map<String, String> empty = new HashMap<String, String>();
		final String[] emptyMsgs = NpcActionCraftList.collectMsgs(empty, 70514);
		check("emptyLength", emptyMsgs.length, 41);
		checkStr("emptyMsg0", emptyMsgs[0], "");
		checkStr("emptyMsg40", emptyMsgs[40], "");
		check("emptyMsg0NonNull", emptyMsgs[0] != null ? 1 : 0, 1);

		final Map<String, String> map = new HashMap<String, String>();
		map.put("70514A", "first");
		map.put("70514a15", "last");
		final String[] msgs = NpcActionCraftList.collectMsgs(map, 70514);
		checkStr("msg0", msgs[0], "first");
		checkStr("msg40", msgs[40], "last");
		checkStr("missingNull", msgs[1], null);
		checkStr("missingNullMid", msgs[20], null);

		final Map<String, String> other = new HashMap<String, String>();
		other.put("99999A", "x");
		checkStr("otherNpcMsg0Null",
				NpcActionCraftList.collectMsgs(other, 70514)[0], null);

		if (failures > 0) {
			System.out.println("NpcActionCraftListTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionCraftListTest PASS");
	}
}
