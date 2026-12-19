package com.lineage;

import com.lineage.server.model.PcWeaponPartyState;

/** PcWeaponPartyStateTest 武器類型/隊伍編號邊界測試（無 DB/server，CI 直接執行）。 */
public class PcWeaponPartyStateTest {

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
		final PcWeaponPartyState s = new PcWeaponPartyState();

		check("initCurrentWeapon", s.getCurrentWeapon(), 0);
		check("initPartyID", s.getPartyID(), 0);

		s.setCurrentWeapon(4);
		check("currentWeaponSet", s.getCurrentWeapon(), 4);
		s.setCurrentWeapon(-1);
		check("currentWeaponNegativeRaw", s.getCurrentWeapon(), -1);
		s.setPartyID(12345);
		check("partyIDSet", s.getPartyID(), 12345);
		s.setPartyID(0);
		check("partyIDClear", s.getPartyID(), 0);

		check("currentWeaponIndependent", s.getCurrentWeapon(), -1);
		check("partyIDIndependent", s.getPartyID(), 0);

		final PcWeaponPartyState other = new PcWeaponPartyState();
		check("instanceIndependent", other.getCurrentWeapon(), 0);
		check("instancePartyIndependent", other.getPartyID(), 0);


		if (failures > 0) {
			System.out.println("PcWeaponPartyStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcWeaponPartyStateTest PASS");
	}
}
