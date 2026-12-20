package com.lineage;

import com.lineage.server.clientpackets.NpcActionKeplisha;

/**
 * NpcActionKeplishaTest 占星術師 Keplisha 參數邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionKeplishaTest {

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
		check("npc80079", NpcActionKeplisha.isKeplishaNpc(80079) ? 1 : 0, 1);
		check("npc80084No", NpcActionKeplisha.isKeplishaNpc(80084) ? 1 : 0, 0);
		check("fortuneCost", NpcActionKeplisha.fortuneCost(), 1000);
		check("horosA1", NpcActionKeplisha.horosHtml(1, 1).equals("horosa1") ? 1 : 0, 1);
		check("horosB100", NpcActionKeplisha.horosHtml(2, 100).equals("horosb100") ? 1 : 0, 1);
		check("horosC50", NpcActionKeplisha.horosHtml(3, 50).equals("horosc50") ? 1 : 0, 1);
		check("horosNull", NpcActionKeplisha.horosHtml(4, 1) == null ? 1 : 0, 1);
		check("horomon1", NpcActionKeplisha.horomonHtml(1).equals("horomon11") ? 1 : 0, 1);
		check("horomon5", NpcActionKeplisha.horomonHtml(5).equals("horomon22") ? 1 : 0, 1);
		check("horomon9", NpcActionKeplisha.horomonHtml(9).equals("horomon33") ? 1 : 0, 1);
		check("horomon0Null", NpcActionKeplisha.horomonHtml(0) == null ? 1 : 0, 1);
		check("horomon10Null", NpcActionKeplisha.horomonHtml(10) == null ? 1 : 0, 1);
		check("polyMin", NpcActionKeplisha.polyId(0), 6180);
		check("polyMax", NpcActionKeplisha.polyId(63), 6243);
		if (failures > 0) {
			System.out.println("NpcActionKeplishaTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionKeplishaTest PASS");
	}
}
