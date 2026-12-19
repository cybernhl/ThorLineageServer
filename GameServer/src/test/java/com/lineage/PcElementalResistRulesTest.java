package com.lineage;

import com.lineage.server.model.PcElementalResistRules;

/** PcElementalResistRules 屬性抗性係數邊界測試（無 DB/server，CI 直接執行）。 */
public class PcElementalResistRulesTest {

	private static int failures = 0;

	private static void check(final String name, final double actual, final double expected) {
		if (Math.abs(actual - expected) > 0.0000001) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		// 係數：resistFloor=(int)(0.32*|resist|) 帶號，coefficient=1-floor/32+3/32
		check("coeff0", PcElementalResistRules.coefficient(0), 1.09375);
		check("coeff3", PcElementalResistRules.coefficient(3), 1.09375);
		check("coeff4", PcElementalResistRules.coefficient(4), 1.0625);
		check("coeff50", PcElementalResistRules.coefficient(50), 0.59375);
		check("coeff100", PcElementalResistRules.coefficient(100), 0.09375);
		check("coeff109", PcElementalResistRules.coefficient(109), 0.03125);
		check("coeff112", PcElementalResistRules.coefficient(112), 0.0);
		check("coeff125", PcElementalResistRules.coefficient(125), -0.15625);
		check("coeffNeg50", PcElementalResistRules.coefficient(-50), 1.59375);
		check("coeffNeg100", PcElementalResistRules.coefficient(-100), 2.09375);

		// 套用：係數 >0 才乘；<=0 傷害原樣（既有行為，非歸零）
		check("apply0", PcElementalResistRules.applyResist(100.0, 0), 109.375);
		check("apply100", PcElementalResistRules.applyResist(100.0, 100), 9.375);
		check("apply109", PcElementalResistRules.applyResist(100.0, 109), 3.125);
		check("apply112Unchanged", PcElementalResistRules.applyResist(100.0, 112), 100.0);
		check("apply125Unchanged", PcElementalResistRules.applyResist(100.0, 125), 100.0);
		check("applyNeg100", PcElementalResistRules.applyResist(100.0, -100), 209.375);
		check("applyZeroDamage", PcElementalResistRules.applyResist(0.0, 50), 0.0);

		if (failures > 0) {
			System.out.println("PcElementalResistRulesTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcElementalResistRulesTest PASS");
	}
}
