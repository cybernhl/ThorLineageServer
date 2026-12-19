package com.lineage;

import com.lineage.server.model.PcTargetRefState;

/** PcTargetRefStateTest 目標/墓碑參照邊界測試（無 DB/server，CI 直接執行）。 */
public class PcTargetRefStateTest {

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
		final PcTargetRefState s = new PcTargetRefState();

		checkBool("initTargetNull", s.getNowTarget() == null, true);
		checkBool("initTombNull", s.get_tomb() == null, true);

		final com.lineage.server.model.L1Character target = new com.lineage.server.model.L1Character();
		s.setNowTarget(target);
		checkBool("targetIdentity", s.getNowTarget() == target, true);
		s.setNowTarget(null);
		checkBool("targetClearNull", s.getNowTarget() == null, true);
		s.set_tomb(null);
		checkBool("tombSetNull", s.get_tomb() == null, true);

		s.setNowTarget(target);
		checkBool("targetIndependent", s.getNowTarget() == target, true);
		checkBool("tombIndependent", s.get_tomb() == null, true);

		final PcTargetRefState other = new PcTargetRefState();
		checkBool("instanceTargetIndependent", other.getNowTarget() == null, true);
		checkBool("instanceTombIndependent", other.get_tomb() == null, true);


		if (failures > 0) {
			System.out.println("PcTargetRefStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcTargetRefStateTest PASS");
	}
}
