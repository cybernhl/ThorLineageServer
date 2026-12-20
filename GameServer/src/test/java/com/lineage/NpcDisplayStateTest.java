package com.lineage;

import com.lineage.server.model.NpcDisplayState;

/** NpcDisplayStateTest NPC 顯示/行動邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcDisplayStateTest {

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
		final NpcDisplayState s = new NpcDisplayState();
		check("initLight", s.getLightSize(), 0);
		check("initWeaponBreaked", s.isWeaponBreaked() ? 1 : 0, 0);
		check("initHidden", s.getHiddenStatus(), 0);
		check("initMovement", s.getMovementDistance(), 0);
		check("initTempLawful", s.getTempLawful(), 0);
		s.setLightSize(14);
		check("light14", s.getLightSize(), 14);
		s.setLightSize(-1);
		check("lightNegativeKept", s.getLightSize(), -1);
		s.setWeaponBreaked(true);
		check("weaponBreakedTrue", s.isWeaponBreaked() ? 1 : 0, 1);
		s.setHiddenStatus(3);
		check("hidden3", s.getHiddenStatus(), 3);
		s.setMovementDistance(20);
		check("movement20", s.getMovementDistance(), 20);
		s.setTempLawful(-32768);
		check("tempLawfulMin", s.getTempLawful(), -32768);
		final NpcDisplayState other = new NpcDisplayState();
		check("independenceLight", other.getLightSize(), 0);
		check("independenceHidden", other.getHiddenStatus(), 0);
		if (failures > 0) {
			System.out.println("NpcDisplayStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcDisplayStateTest PASS");
	}
}
