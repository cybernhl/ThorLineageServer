package com.lineage;

import com.lineage.server.model.PcBaseStats;

/** PcBaseStats base 能力邊界測試（無 DB/server，CI 直接執行）。 */
public class PcBaseStatsTest {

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
		final PcBaseStats s = new PcBaseStats();

		check("initBaseMaxHp", s.getBaseMaxHp(), 0);
		check("initBaseMaxMp", s.getBaseMaxMp(), 0);
		check("initBaseAc", s.getBaseAc(), 0);
		check("initBaseStr", s.getBaseStr(), 0);
		check("initBaseCon", s.getBaseCon(), 0);
		check("initBaseDex", s.getBaseDex(), 0);
		check("initBaseCha", s.getBaseCha(), 0);
		check("initBaseInt", s.getBaseInt(), 0);
		check("initBaseWis", s.getBaseWis(), 0);
		check("initBaseDmgup", s.getBaseDmgup(), 0);
		check("initBaseBowDmgup", s.getBaseBowDmgup(), 0);
		check("initBaseHitup", s.getBaseHitup(), 0);
		check("initBaseBowHitup", s.getBaseBowHitup(), 0);
		check("initBaseMr", s.getBaseMr(), 0);

		s.setBaseMaxHp(500);
		s.setBaseMaxMp((short) 300);
		s.setBaseAc(-20);
		s.setBaseStr(18);
		s.setBaseCon(16);
		s.setBaseDex(14);
		s.setBaseCha(12);
		s.setBaseInt(10);
		s.setBaseWis(11);
		s.setBaseDmgup(3);
		s.setBaseBowDmgup(4);
		s.setBaseHitup(5);
		s.setBaseBowHitup(6);
		s.setBaseMr(25);
		check("setBaseMaxHp", s.getBaseMaxHp(), 500);
		check("setBaseMaxMp", s.getBaseMaxMp(), 300);
		check("setBaseAc", s.getBaseAc(), -20);
		check("setBaseStr", s.getBaseStr(), 18);
		check("setBaseCon", s.getBaseCon(), 16);
		check("setBaseDex", s.getBaseDex(), 14);
		check("setBaseCha", s.getBaseCha(), 12);
		check("setBaseInt", s.getBaseInt(), 10);
		check("setBaseWis", s.getBaseWis(), 11);
		check("setBaseDmgup", s.getBaseDmgup(), 3);
		check("setBaseBowDmgup", s.getBaseBowDmgup(), 4);
		check("setBaseHitup", s.getBaseHitup(), 5);
		check("setBaseBowHitup", s.getBaseBowHitup(), 6);
		check("setBaseMr", s.getBaseMr(), 25);

		// 夾取邊界（原 addBase* 公式）
		check("clampHpHigh", PcBaseStats.clampBaseMaxHp(70000), 65535);
		check("clampHpEdge", PcBaseStats.clampBaseMaxHp(65535), 65535);
		check("clampHpLow", PcBaseStats.clampBaseMaxHp(0), 1);
		check("clampHpNegative", PcBaseStats.clampBaseMaxHp(-5), 1);
		check("clampHpMid", PcBaseStats.clampBaseMaxHp(1000), 1000);
		check("clampMpHigh", PcBaseStats.clampBaseMaxMp((short) 32767), 32767);
		check("clampMpLow", PcBaseStats.clampBaseMaxMp((short) 0), 1);
		// short 先繞回再夾取：(short)(32767+100) 為負值，夾成 1（既有行為）
		check("clampMpShortWrap", PcBaseStats.clampBaseMaxMp((short) (32767 + 100)), 1);
		check("clampAbilityHigh", PcBaseStats.clampBaseAbility(300), 254);
		check("clampAbilityEdge", PcBaseStats.clampBaseAbility(254), 254);
		check("clampAbility127NotCap", PcBaseStats.clampBaseAbility(200), 200);
		check("clampAbilityLow", PcBaseStats.clampBaseAbility(0), 1);
		check("clampAbilityNegative", PcBaseStats.clampBaseAbility(-3), 1);

		if (failures > 0) {
			System.out.println("PcBaseStatsTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcBaseStatsTest PASS");
	}
}
