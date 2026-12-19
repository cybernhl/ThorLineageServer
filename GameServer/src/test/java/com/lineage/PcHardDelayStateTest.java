package com.lineage;

import com.lineage.server.model.PcHardDelayState;

/** PcHardDelayState 動作延時旗標邊界測試（無 DB/server，CI 直接執行）。 */
public class PcHardDelayStateTest {

	private static int failures = 0;

	private static void check(final String name, final boolean actual, final boolean expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcHardDelayState s = new PcHardDelayState();

		check("initHardDelay", s.isHardDelay(), false);
		check("initSkillHardDelay", s.isskillHardDelay(), false);
		check("initFirstAttack", s.isFirstAttack(), false);

		s.setHardDelay(true);
		check("hardDelayOn", s.isHardDelay(), true);
		check("skillIndependent", s.isskillHardDelay(), false);
		s.setskillHardDelay(true);
		check("skillHardDelayOn", s.isskillHardDelay(), true);
		s.setFirstAttack(true);
		check("firstAttackOn", s.isFirstAttack(), true);

		s.setHardDelay(false);
		check("hardDelayOff", s.isHardDelay(), false);
		check("skillStillOn", s.isskillHardDelay(), true);
		s.setskillHardDelay(false);
		s.setFirstAttack(false);
		check("skillHardDelayOff", s.isskillHardDelay(), false);
		check("firstAttackOff", s.isFirstAttack(), false);

		final PcHardDelayState other = new PcHardDelayState();
		other.setHardDelay(true);
		check("instanceIndependent", s.isHardDelay(), false);

		if (failures > 0) {
			System.out.println("PcHardDelayStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcHardDelayStateTest PASS");
	}
}
