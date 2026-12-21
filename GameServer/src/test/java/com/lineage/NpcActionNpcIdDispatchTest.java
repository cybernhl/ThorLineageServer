package com.lineage;

import com.lineage.server.clientpackets.NpcActionNpcIdDispatch;

/**
 * NpcActionNpcIdDispatchTest npcId 段 route 邊界測試
 * （無 DB/server，CI 直接執行）：24 組順序抽查、
 * tax/town 字串判定位置、未命中、s null 在
 * tax 判定處 NPE 原行為（npcId 先命中則不拋）。
 */
public class NpcActionNpcIdDispatchTest {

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
		check("orc", NpcActionNpcIdDispatch.route(71038, "x"), 1);
		check("karmaMeet", NpcActionNpcIdDispatch.route(71078, "x"), 2);
		check("alice", NpcActionNpcIdDispatch.route(80052, "x"), 3);
		check("barlogMeet", NpcActionNpcIdDispatch.route(80055, "x"), 4);
		check("yahee", NpcActionNpcIdDispatch.route(80066, "x"), 5);
		check("barlogSmith", NpcActionNpcIdDispatch.route(80072, "x"), 6);
		check("karmaDoor", NpcActionNpcIdDispatch.route(80074, "x"), 7);
		check("taxAction", NpcActionNpcIdDispatch.route(99999, "pandora6"), 7);
		check("townAction", NpcActionNpcIdDispatch.route(99999, "set"), 8);
		check("advisor", NpcActionNpcIdDispatch.route(70534, "x"), 9);
		check("cancelQuest", NpcActionNpcIdDispatch.route(71002, "x"), 10);
		check("treasure", NpcActionNpcIdDispatch.route(71063, "x"), 11);
		check("pirate", NpcActionNpcIdDispatch.route(71059, "x"), 12);
		check("crystal", NpcActionNpcIdDispatch.route(71090, "x"), 13);
		check("keplisha", NpcActionNpcIdDispatch.route(80079, "x"), 14);
		check("arum", NpcActionNpcIdDispatch.route(80084, "x"), 15);
		check("eris", NpcActionNpcIdDispatch.route(71126, "x"), 16);
		check("perita", NpcActionNpcIdDispatch.route(71128, "x"), 17);
		check("rumtis", NpcActionNpcIdDispatch.route(71129, "x"), 18);
		check("las", NpcActionNpcIdDispatch.route(71119, "x"), 19);
		check("desire", NpcActionNpcIdDispatch.route(80067, "x"), 20);
		check("shadow", NpcActionNpcIdDispatch.route(81202, "x"), 21);
		check("joe", NpcActionNpcIdDispatch.route(71252, "x"), 22);
		check("tebe", NpcActionNpcIdDispatch.route(71253, "x"), 23);
		check("rarson", NpcActionNpcIdDispatch.route(80099, "x"), 24);
		check("noMatch", NpcActionNpcIdDispatch.route(99999, "x"), 0);
		check("nullEarlyHit", NpcActionNpcIdDispatch.route(71038, null), 1);
		boolean npe = false;
		try {
			NpcActionNpcIdDispatch.route(99999, null);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("nullTaxNpe", npe ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionNpcIdDispatchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionNpcIdDispatchTest PASS");
	}
}
