package com.lineage;

import com.lineage.server.model.PcTempFlagState;

/** PcTempFlagState 暫存 objid/狀態旗標邊界測試（無 DB/server，CI 直接執行）。 */
public class PcTempFlagStateTest {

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
		final PcTempFlagState s = new PcTempFlagState();

		check("initTempID", s.getTempID(), 0);
		checkBool("initTeleport", s.isTeleport(), false);
		checkBool("initDrink", s.isDrink(), false);
		checkBool("initGres", s.isGres(), false);
		checkBool("initPinkName", s.isPinkName(), false);

		s.setTempID(12345);
		check("tempIDSet", s.getTempID(), 12345);
		s.setTempID(-1);
		check("tempIDNegativeNoClamp", s.getTempID(), -1);

		s.setTeleport(true);
		checkBool("teleportSet", s.isTeleport(), true);
		s.setTeleport(false);
		checkBool("teleportClear", s.isTeleport(), false);

		s.setDrink(true);
		checkBool("drinkSet", s.isDrink(), true);
		s.setGres(true);
		checkBool("gresSet", s.isGres(), true);
		s.setPinkName(true);
		checkBool("pinkNameSet", s.isPinkName(), true);
		checkBool("drinkIndependent", s.isDrink(), true);
		checkBool("teleportIndependent", s.isTeleport(), false);

		final PcTempFlagState other = new PcTempFlagState();
		checkBool("instanceIndependent", other.isPinkName(), false);


		if (failures > 0) {
			System.out.println("PcTempFlagStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcTempFlagStateTest PASS");
	}
}
