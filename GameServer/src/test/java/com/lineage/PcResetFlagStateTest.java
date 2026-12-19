package com.lineage;

import com.lineage.server.model.PcResetFlagState;

/** PcResetFlagState 重設旗標邊界測試（無 DB/server，CI 直接執行）。 */
public class PcResetFlagStateTest {

	private static int failures = 0;

	private static void check(final String name, final boolean actual, final boolean expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcResetFlagState s = new PcResetFlagState();

		check("initRname", s.is_rname(), false);
		check("initPcShopReName", s.isPcShopReName(), false);
		check("initRetitle", s.is_retitle(), false);
		check("initRepass", s.is_repass(), 0);

		s.rename(true);
		check("rnameSetTrue", s.is_rname(), true);
		s.rename(false);
		check("rnameSetFalse", s.is_rname(), false);

		s.setPcShopReName(true);
		check("pcShopReNameSet", s.isPcShopReName(), true);

		s.retitle(true);
		check("retitleSetTrue", s.is_retitle(), true);
		s.retitle(false);
		check("retitleSetFalse", s.is_retitle(), false);

		s.repass(1);
		check("repassSet1", s.is_repass(), 1);
		s.repass(-5);
		check("repassNegativeNoClamp", s.is_repass(), -5);
		s.repass(0);
		check("repassBackToZero", s.is_repass(), 0);

		check("pcShopIndependent", s.isPcShopReName(), true);
		final PcResetFlagState other = new PcResetFlagState();
		check("instanceIndependent", other.isPcShopReName(), false);

		if (failures > 0) {
			System.out.println("PcResetFlagStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcResetFlagStateTest PASS");
	}
}
