package com.lineage;

import com.lineage.server.model.PcHasteGresState;

/** PcHasteGresState 加速裝備/G-RES 有效邊界測試（無 DB/server，CI 直接執行）。 */
public class PcHasteGresStateTest {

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
		final PcHasteGresState s = new PcHasteGresState();

		check("initHasteItemEquipped", s.getHasteItemEquipped(), 0);
		checkBool("initGresValid", s.isGresValid(), false);

		s.addHasteItemEquipped(1);
		check("hasteAddOne", s.getHasteItemEquipped(), 1);
		s.addHasteItemEquipped(2);
		check("hasteAccumulates", s.getHasteItemEquipped(), 3);
		s.addHasteItemEquipped(-3);
		check("hasteBackToZero", s.getHasteItemEquipped(), 0);
		s.addHasteItemEquipped(-1);
		check("hasteNegativeNoClamp", s.getHasteItemEquipped(), -1);

		s.setGresValid(true);
		checkBool("gresValidSet", s.isGresValid(), true);
		s.setGresValid(false);
		checkBool("gresValidClear", s.isGresValid(), false);

		check("hasteIndependent", s.getHasteItemEquipped(), -1);
		final PcHasteGresState other = new PcHasteGresState();
		check("instanceIndependent", other.getHasteItemEquipped(), 0);


		if (failures > 0) {
			System.out.println("PcHasteGresStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcHasteGresStateTest PASS");
	}
}
