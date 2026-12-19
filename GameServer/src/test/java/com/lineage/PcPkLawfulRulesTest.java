package com.lineage;

import com.lineage.server.model.PcPkLawfulRules;

/** PcPkLawfulRules PK 正義值懲罰邊界測試（無 DB/server，CI 直接執行）。 */
public class PcPkLawfulRulesTest {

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
		// 等級門檻：<50 用 -(level^2<<2)，>=50 用 -(int)(level^3*0.08)
		// currentLawful 給高值避免 -1000 夾取干擾
		check("lv48", PcPkLawfulRules.pkLawful(48, 30000), -9216);
		check("lv49", PcPkLawfulRules.pkLawful(49, 30000), -9604);
		check("lv50", PcPkLawfulRules.pkLawful(50, 30000), -10000);
		check("lv60", PcPkLawfulRules.pkLawful(60, 30000), -17280);
		check("lv65", PcPkLawfulRules.pkLawful(65, 30000), -21970);
		check("lv70", PcPkLawfulRules.pkLawful(70, 30000), -27440);

		// -1000 夾取：currentLawful-1000 比公式值低時取 currentLawful-1000
		check("clampLowLevel", PcPkLawfulRules.pkLawful(1, 0), -1000);
		check("clampLv10", PcPkLawfulRules.pkLawful(10, 0), -1000);
		check("noClampLv49Cur0", PcPkLawfulRules.pkLawful(49, 0), -9604);
		check("clampBoundaryEqual", PcPkLawfulRules.pkLawful(49, -8604), -9604);
		check("clampBoundaryBelow", PcPkLawfulRules.pkLawful(49, -8605), -9605);
		check("formulaOnly", PcPkLawfulRules.pkLawful(1, 1000), -4);
		check("level0", PcPkLawfulRules.pkLawful(0, 5000), 0);

		// -32768 下限：公式值與夾取都不能低於 -32768
		check("floorByFormulaLv80", PcPkLawfulRules.pkLawful(80, 30000), -32768);
		check("floorByFormulaLv100", PcPkLawfulRules.pkLawful(100, 30000), -32768);
		check("floorByClamp", PcPkLawfulRules.pkLawful(10, -32768), -32768);
		check("floorBelowClamp", PcPkLawfulRules.pkLawful(10, -40000), -32768);

		// pinkName 差異：fightPc 段（三參數）被害者 pinkName 時歸零，
		// 寵物段（兩參數）沒有這一步，不對稱原樣保留
		check("pinkZero", PcPkLawfulRules.pkLawful(49, 0, true), 0);
		check("pinkZeroFloor", PcPkLawfulRules.pkLawful(10, -40000, true), 0);
		check("pinkFalseSameAsPet", PcPkLawfulRules.pkLawful(49, 0, false), -9604);
		check("petNoPinkZero", PcPkLawfulRules.pkLawful(49, 0), -9604);
		check("pinkNonNegativeUnchanged", PcPkLawfulRules.pkLawful(0, 5000, true), 0);

		if (failures > 0) {
			System.out.println("PcPkLawfulRulesTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcPkLawfulRulesTest PASS");
	}
}
