package com.lineage;

import com.lineage.server.model.PcRegenState;

/** PcRegenState HP/MP 回復狀態邊界測試（無 DB/server，CI 直接執行）。 */
public class PcRegenStateTest {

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
		final PcRegenState r = new PcRegenState();

		check("initHpr", r.getHpr(), 0);
		check("initMpr", r.getMpr(), 0);
		check("initHprAdd", r.getHprAdd(), 0);
		check("initHpRegenState", r.getHpRegenState(), 4);
		check("initMpRegenState", r.getMpRegenState(), 4);
		check("initHpRegenType", r.hpRegenType(), 0);
		check("initMpRegenType", r.mpRegenType(), 0);
		check("initHpActive", r.getHpRegeneration() ? 1 : 0, 0);
		check("initMpActive", r.getMpRegeneration() ? 1 : 0, 0);

		// hpr：true 值累加、顯示夾 0、負債還清才回升
		r.addHpr(10);
		check("hprPlus10", r.getHpr(), 10);
		r.addHpr(-15);
		check("hprFloor0", r.getHpr(), 0);
		r.addHpr(3);
		check("hprStillDebt", r.getHpr(), 0);
		r.addHpr(5);
		check("hprRecovered", r.getHpr(), 3);
		r.addHpr(-3);
		check("hprBackZero", r.getHpr(), 0);

		// mpr 同形狀、與 hpr 獨立
		r.addMpr(7);
		check("mprPlus7", r.getMpr(), 7);
		r.addMpr(-10);
		check("mprFloor0", r.getMpr(), 0);
		check("hprUnaffected", r.getHpr(), 0);

		// true short 溢位繞回：0+40000 繞成負值，顯示夾 0（既有行為）
		final PcRegenState r2 = new PcRegenState();
		r2.addHpr(40000);
		check("hprShortWrap", r2.getHpr(), 0);
		r2.addHpr(-40000);
		check("hprShortWrapBack", r2.getHpr(), 0);

		// hpr_add：累加、<=0 夾 0（無負債記憶，與 _trueHpr 不同）
		r.addHprAdd(3);
		check("hprAdd3", r.getHprAdd(), 3);
		r.addHprAdd(-5);
		check("hprAddClamp0", r.getHprAdd(), 0);
		r.addHprAdd(2);
		check("hprAddNoDebt", r.getHprAdd(), 2);

		// type/state 原值存取
		r.set_hpRegenType(2);
		r.set_mpRegenType(1);
		r.setHPRegenState(1);
		r.setMPRegenState(2);
		check("hpRegenType", r.hpRegenType(), 2);
		check("mpRegenType", r.mpRegenType(), 1);
		check("hpRegenState", r.getHpRegenState(), 1);
		check("mpRegenState", r.getMpRegenState(), 2);

		// active start/stop 冪等
		r.startHpRegeneration();
		r.startHpRegeneration();
		check("hpActive", r.getHpRegeneration() ? 1 : 0, 1);
		r.stopHpRegeneration();
		r.stopHpRegeneration();
		check("hpInactive", r.getHpRegeneration() ? 1 : 0, 0);
		r.startMpRegeneration();
		check("mpActive", r.getMpRegeneration() ? 1 : 0, 1);
		r.stopMpRegeneration();
		check("mpInactive", r.getMpRegeneration() ? 1 : 0, 0);

		if (failures > 0) {
			System.out.println("PcRegenStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcRegenStateTest PASS");
	}
}
