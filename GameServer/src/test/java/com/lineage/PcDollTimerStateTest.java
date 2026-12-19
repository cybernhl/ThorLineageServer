package com.lineage;

import com.lineage.server.model.PcDollTimerState;

/** PcDollTimerState DOLL 計時狀態邊界測試（無 DB/server，CI 直接執行）。 */
public class PcDollTimerStateTest {

	private static int failures = 0;

	private static void check(final String name, final int actual, final int expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcDollTimerState d = new PcDollTimerState();

		check("initHpr", d.get_doll_hpr(), 0);
		check("initHprTime", d.get_doll_hpr_time(), 0);
		check("initHprTimeSrc", d.get_doll_hpr_time_src(), 0);
		check("initMpr", d.get_doll_mpr(), 0);
		check("initMprTime", d.get_doll_mpr_time(), 0);
		check("initMprTimeSrc", d.get_doll_mpr_time_src(), 0);
		check("initGetItem", d.get_doll_get()[0], 0);
		check("initGetCount", d.get_doll_get()[1], 0);
		check("initGetTime", d.get_doll_get_time(), 0);
		check("initGetTimeSrc", d.get_doll_get_time_src(), 0);

		d.set_doll_hpr(5);
		d.set_doll_hpr_time(30);
		d.set_doll_hpr_time_src(60);
		d.set_doll_mpr(3);
		d.set_doll_mpr_time(20);
		d.set_doll_mpr_time_src(40);
		d.set_doll_get(40308, 2);
		d.set_doll_get_time(100);
		d.set_doll_get_time_src(3600);
		check("setHpr", d.get_doll_hpr(), 5);
		check("setHprTime", d.get_doll_hpr_time(), 30);
		check("setHprTimeSrc", d.get_doll_hpr_time_src(), 60);
		check("setMpr", d.get_doll_mpr(), 3);
		check("setMprTime", d.get_doll_mpr_time(), 20);
		check("setMprTimeSrc", d.get_doll_mpr_time_src(), 40);
		check("setGetItem", d.get_doll_get()[0], 40308);
		check("setGetCount", d.get_doll_get()[1], 2);
		check("setGetTime", d.get_doll_get_time(), 100);
		check("setGetTimeSrc", d.get_doll_get_time_src(), 3600);

		// get_doll_get 回內部陣列本體：外部改元素直接生效（既有行為）
		d.get_doll_get()[1] = 9;
		check("arrayAliasing", d.get_doll_get()[1], 9);
		// 負值原值存取無夾取、欄位獨立
		d.set_doll_hpr_time(-1);
		check("negativeTime", d.get_doll_hpr_time(), -1);
		check("hprUnchanged", d.get_doll_hpr(), 5);

		if (failures > 0) {
			System.out.println("PcDollTimerStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcDollTimerStateTest PASS");
	}
}
