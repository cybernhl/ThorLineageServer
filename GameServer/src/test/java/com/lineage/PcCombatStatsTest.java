package com.lineage;

import com.lineage.server.model.PcCombatStats;

/**
 * PcCombatStats.er 邊界值測試（無 DB/server，CI 直接執行）。
 * 期望值依原 L1PcInstance.getEr 公式手算。
 */
public class PcCombatStatsTest {

	private static int failures = 0;

	private static void check(final String name, final int expected, final int actual) {
		if (expected != actual) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " = " + actual);
		}
	}

	public static void main(final String[] args) {
		// strikerGale 直接歸零（即使其他加成全開）
		check("strikerGale", 0, PcCombatStats.er(true, true, false, false, false, false, 80, 18, 5, true, true, true, true));
		// 騎士 80/4=20, dex18 -> +5, original 0
		check("knight80", 25, PcCombatStats.er(false, true, false, false, false, false, 80, 18, 0, false, false, false, false));
		// 君主 80/8=10, dex8 -> +0
		check("crown80", 10, PcCombatStats.er(false, false, true, false, false, false, 80, 8, 0, false, false, false, false));
		// 妖精同君主
		check("elf80", 10, PcCombatStats.er(false, false, false, true, false, false, 80, 8, 0, false, false, false, false));
		// 黑妖 60/6=10
		check("darkelf60", 10, PcCombatStats.er(false, false, false, false, true, false, 60, 8, 0, false, false, false, false));
		// 法師 50/10=5, dex 低於 8 為負修正 (6-8)>>1=-1
		check("wizard50lowDex", 4, PcCombatStats.er(false, false, false, false, false, true, 50, 6, 0, false, false, false, false));
		// 無職業旗標只剩 dex/original/技能加成
		check("noClassBuffs", 3 + 12 + 15 + 30 + 15, PcCombatStats.er(false, false, false, false, false, false, 80, 8, 3, true, true, true, true));
		// 職業優先序：騎士與法師同時 true 取騎士
		check("priority", 20, PcCombatStats.er(false, true, false, false, false, true, 80, 8, 0, false, false, false, false));

		if (failures > 0) {
			System.out.println("PcCombatStatsTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcCombatStatsTest PASS");
	}
}
