package com.lineage;

import com.lineage.server.model.PcModeCheckState;

/** PcModeCheckState 選取位置/檢查旗標邊界測試（無 DB/server，CI 直接執行）。 */
public class PcModeCheckStateTest {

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
		final PcModeCheckState s = new PcModeCheckState();

		check("initModeId", s.get_mode_id(), 0);
		checkBool("initCheckItem", s.get_check_item(), false);
		check("initGlobalTime", s.get_global_time(), 0);

		s.set_mode_id(7);
		check("modeIdSet", s.get_mode_id(), 7);
		s.set_mode_id(-3);
		check("modeIdNegativeNoClamp", s.get_mode_id(), -3);

		s.set_check_item(true);
		checkBool("checkItemSet", s.get_check_item(), true);
		s.set_check_item(false);
		checkBool("checkItemClear", s.get_check_item(), false);

		s.set_global_time(1700000000000L);
		check("globalTimeSet", s.get_global_time(), 1700000000000L);
		s.set_global_time(-1L);
		check("globalTimeNegativeNoClamp", s.get_global_time(), -1L);

		check("modeIndependent", s.get_mode_id(), -3);
		final PcModeCheckState other = new PcModeCheckState();
		check("instanceIndependent", other.get_global_time(), 0);


		if (failures > 0) {
			System.out.println("PcModeCheckStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcModeCheckStateTest PASS");
	}
}
