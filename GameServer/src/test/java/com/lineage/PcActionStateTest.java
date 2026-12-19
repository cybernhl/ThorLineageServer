package com.lineage;

import com.lineage.server.model.PcActionState;

/** PcActionState 表情動作/解除卡點邊界測試（無 DB/server，CI 直接執行）。 */
public class PcActionStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcActionState s = new PcActionState();

		check("initActionId", s.get_actionId(), -1);
		check("initUnfreezingTime", s.get_unfreezingTime(), 0);

		s.set_actionId(12);
		check("actionIdSet", s.get_actionId(), 12);
		s.set_actionId(0);
		check("actionIdZero", s.get_actionId(), 0);
		s.set_actionId(-99);
		check("actionIdNegativeNoClamp", s.get_actionId(), -99);

		s.set_unfreezingTime(300);
		check("unfreezingTimeSet", s.get_unfreezingTime(), 300);
		s.set_unfreezingTime(-1);
		check("unfreezingTimeNegativeNoClamp", s.get_unfreezingTime(), -1);

		check("actionIndependent", s.get_actionId(), -99);
		final PcActionState other = new PcActionState();
		check("instanceIndependent", other.get_actionId(), -1);

		if (failures > 0) {
			System.out.println("PcActionStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcActionStateTest PASS");
	}
}
