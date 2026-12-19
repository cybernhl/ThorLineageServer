package com.lineage;

import com.lineage.server.model.NpcAgroHomeState;

/** NpcAgroHomeStateTest NPC 仇恨/回家點邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcAgroHomeStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	private static void checkBool(final String name, final boolean actual, final boolean expected) {
		check(name, actual ? 1 : 0, expected ? 1 : 0);
	}

	public static void main(final String[] args) {
		final NpcAgroHomeState s = new NpcAgroHomeState();

		checkBool("initNameIdNull", s.getNameId() == null, true);
		checkBool("initAgro", s.isAgro(), false);
		checkBool("initAgrocoi", s.isAgrocoi(), false);
		checkBool("initAgrososc", s.isAgrososc(), false);
		check("initHomeX", s.getHomeX(), 0);
		check("initHomeY", s.getHomeY(), 0);
		s.setNameId("npc_123");
		checkBool("nameIdSet", "npc_123".equals(s.getNameId()), true);
		s.setNameId(null);
		checkBool("nameIdNullKept", s.getNameId() == null, true);
		s.setAgro(true);
		checkBool("agroTrue", s.isAgro(), true);
		s.setAgrocoi(true);
		checkBool("agrocoiTrue", s.isAgrocoi(), true);
		s.setAgrososc(true);
		checkBool("agrososcTrue", s.isAgrososc(), true);
		s.setHomeX(33000);
		check("homeX33000", s.getHomeX(), 33000);
		s.setHomeY(-5);
		check("homeYNegativeKept", s.getHomeY(), -5);

		final NpcAgroHomeState other = new NpcAgroHomeState();
		checkBool("independenceAgro", other.isAgro(), false);
		check("independenceHomeX", other.getHomeX(), 0);

		if (failures > 0) {
			System.out.println("NpcAgroHomeStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcAgroHomeStateTest PASS");
	}
}
