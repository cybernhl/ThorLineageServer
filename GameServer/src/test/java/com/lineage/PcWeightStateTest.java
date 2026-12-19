package com.lineage;

import com.lineage.server.model.PcWeightState;

/** PcWeightState 負重狀態零件邊界測試（無 DB/server，CI 直接執行）。 */
public class PcWeightStateTest {

	private static int failures = 0;

	private static void check(final String name, final double actual, final double expected) {
		if (Math.abs(actual - expected) > 0.000001) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcWeightState w = new PcWeightState();

		// 初始值：比例 1.0、其餘 0
		check("initWeightUP", w.get_weightUP(), 1.0);
		check("initWeightReduction", w.getWeightReduction(), 0);
		check("initOriginalStr", w.getOriginalStrWeightReduction(), 0);
		check("initOriginalCon", w.getOriginalConWeightReduction(), 0);

		// _weightUP 以 i/100 累加，卸下傳負值對稱歸位
		w.add_weightUP(10);
		check("weightUPPlus10", w.get_weightUP(), 1.10);
		w.add_weightUP(33);
		check("weightUPPlus33", w.get_weightUP(), 1.43);
		w.add_weightUP(-43);
		check("weightUPBackTo1", w.get_weightUP(), 1.0);
		w.add_weightUP(-150);
		check("weightUPNegativeNoClamp", w.get_weightUP(), -0.5);

		// 減重 add/負值卸下，無夾取
		w.addWeightReduction(4);
		w.addWeightReduction(3);
		check("weightReductionSum", w.getWeightReduction(), 7);
		w.addWeightReduction(-7);
		check("weightReductionZero", w.getWeightReduction(), 0);
		w.addWeightReduction(-5);
		check("weightReductionNegative", w.getWeightReduction(), -5);

		// original Str/Con 減重 set 後原值回傳、兩欄獨立
		w.setOriginalStrWeightReduction(12);
		w.setOriginalConWeightReduction(9);
		check("originalStr", w.getOriginalStrWeightReduction(), 12);
		check("originalCon", w.getOriginalConWeightReduction(), 9);
		w.setOriginalStrWeightReduction(0);
		check("originalStrReset", w.getOriginalStrWeightReduction(), 0);
		check("originalConUnchanged", w.getOriginalConWeightReduction(), 9);

		if (failures > 0) {
			System.out.println("PcWeightStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcWeightStateTest PASS");
	}
}
