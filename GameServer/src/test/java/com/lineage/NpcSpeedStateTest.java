package com.lineage;

import com.lineage.server.model.NpcSpeedState;

/** NpcSpeedStateTest NPC 速度邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcSpeedStateTest {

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
		final NpcSpeedState s = new NpcSpeedState();

		check("initPassispeed", s.getPassispeed(), 0);
		check("initAtkspeed", s.getAtkspeed(), 0);
		checkBool("initPickup", s.isPickupItem(), false);
		check("initPetcost", s.getPetcost(), 0);

		s.setPassispeed(640);
		check("passi640", s.getPassispeed(), 640);
		s.setPassispeed(-1);
		check("passiNegNoClamp", s.getPassispeed(), -1);
		s.setAtkspeed(800);
		check("atk800", s.getAtkspeed(), 800);
		s.setPickupItem(true);
		checkBool("pickupTrue", s.isPickupItem(), true);
		s.setPetcost(6);
		check("petcost6", s.getPetcost(), 6);

		final NpcSpeedState other = new NpcSpeedState();
		check("independence", other.getAtkspeed(), 0);

		if (failures > 0) {
			System.out.println("NpcSpeedStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcSpeedStateTest PASS");
	}
}
