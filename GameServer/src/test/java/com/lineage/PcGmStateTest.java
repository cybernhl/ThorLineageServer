package com.lineage;

import com.lineage.server.model.PcGmState;

/** PcGmStateTest GM 旗標邊界測試（無 DB/server，CI 直接執行）。 */
public class PcGmStateTest {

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
		final PcGmState s = new PcGmState();

		checkBool("initGm", s.isGm(), false);
		checkBool("initRemovePcShop", s.isRemovePcShop(), false);
		checkBool("initMonitor", s.isMonitor(), false);
		checkBool("initGmInvis", s.isGmInvis(), false);
		check("initAccessLevel", s.getAccessLevel(), 0);

		s.setGm(true);
		checkBool("gmSet", s.isGm(), true);
		s.setGm(false);
		checkBool("gmClear", s.isGm(), false);
		s.setRemovePcShop(true);
		checkBool("removePcShopSet", s.isRemovePcShop(), true);
		s.setMonitor(true);
		checkBool("monitorSet", s.isMonitor(), true);
		s.setGmInvis(true);
		checkBool("gmInvisSet", s.isGmInvis(), true);
		s.setAccessLevel((short) 200);
		check("accessLevelSet", s.getAccessLevel(), 200);
		s.setAccessLevel((short) -1);
		check("accessLevelNegativeRaw", s.getAccessLevel(), -1);

		checkBool("gmIndependent", s.isGm(), false);
		checkBool("removePcShopIndependent", s.isRemovePcShop(), true);

		final PcGmState other = new PcGmState();
		checkBool("instanceIndependent", other.isMonitor(), false);
		check("instanceAccessIndependent", other.getAccessLevel(), 0);


		if (failures > 0) {
			System.out.println("PcGmStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcGmStateTest PASS");
	}
}
