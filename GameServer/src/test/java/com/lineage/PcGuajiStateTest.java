package com.lineage;

import com.lineage.server.model.PcGuajiState;

/** PcGuajiState 掛機狀態邊界測試（無 DB/server，CI 直接執行）。 */
public class PcGuajiStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	private static void check(final String name, final boolean actual, final boolean expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcGuajiState s = new PcGuajiState();

		check("initGongji", s.getgongji(), 0);
		check("initGjsy", s.isgjsy(), false);
		check("initDmgMessage1", s.getDmgMessage1(), 0);
		check("initAutoHpType", s.get_AutoHpType(), 0);
		check("initHpPercent", s.get_HpPercent(), 0);
		check("initLslocx", s.getlslocx(), 0);
		check("initLslocy", s.getlslocy(), 0);
		check("initGuajikg", s.getguajikg(), 0);
		check("initSanchong", s.getsanchong(), 0);
		check("initLieyang", s.getlieyang(), 0);
		check("initGuanj", s.getguanj(), 0);
		check("initLimao", s.getlimao(), 0);
		check("initGjslz", s.getgjslz(), 0);

		s.setgongji(1);
		s.setgjsy(true);
		s.setDmgMessage1(2);
		s.set_AutoHpType(3);
		s.set_HpPercent(50);
		s.setlslocx(32768);
		s.setlslocy(32769);
		s.setguajikg(1);
		s.setsanchong(1);
		s.setlieyang(1);
		s.setguanj(1);
		s.setlimao(1);
		s.setgjslz(1);
		check("gongji", s.getgongji(), 1);
		check("gjsy", s.isgjsy(), true);
		check("dmgMessage1", s.getDmgMessage1(), 2);
		check("autoHpType", s.get_AutoHpType(), 3);
		check("hpPercent", s.get_HpPercent(), 50);
		check("lslocx", s.getlslocx(), 32768);
		check("lslocy", s.getlslocy(), 32769);
		check("guajikg", s.getguajikg(), 1);
		check("sanchong", s.getsanchong(), 1);
		check("lieyang", s.getlieyang(), 1);
		check("guanj", s.getguanj(), 1);
		check("limao", s.getlimao(), 1);
		check("gjslz", s.getgjslz(), 1);

		// 原值存取無夾取：負值與超範圍照收，各欄獨立
		s.set_HpPercent(150);
		s.setgongji(-1);
		check("hpPercentRaw", s.get_HpPercent(), 150);
		check("gongjiNegativeRaw", s.getgongji(), -1);
		check("guajikgIndependent", s.getguajikg(), 1);

		final PcGuajiState other = new PcGuajiState();
		check("instanceIndependent", other.getguajikg(), 0);
		check("instanceIndependentFlag", other.isgjsy(), false);

		if (failures > 0) {
			System.out.println("PcGuajiStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcGuajiStateTest PASS");
	}
}
