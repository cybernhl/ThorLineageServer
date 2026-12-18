package com.lineage;

import com.lineage.server.model.PcWeightRules;

/** PcWeightRules 負重公式邊界測試（無 DB/server，CI 直接執行）。 */
public class PcWeightRulesTest {

	private static int failures = 0;

	private static void check(final String name, final double actual, final double expected) {
		if (Math.abs(actual - expected) > 0.0001) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " maxWeight=" + actual);
		}
	}

	public static void main(final String[] args) {
		// 基準：STR/CON 10、無加成 -> 150*floor(6+4+1)=1650
		check("base", PcWeightRules.maxWeight(10, 10, 1.0, 0, false, 0, 0, 1.0), 1650.0);
		// 高能力值：150*floor(10.8+6.4+1)=150*18=2700
		check("highStats", PcWeightRules.maxWeight(18, 16, 1.0, 0, false, 0, 0, 1.0), 2700.0);
		// 全加成：負重提高 1.2、減重 50、減重術 +180、原始減重 5+5、倍率 2
		check("allBonus", PcWeightRules.maxWeight(10, 10, 1.2, 50, true, 5, 5, 2.0), 7884.0);
		// 零能力值下限：150*floor(1)=150
		check("zeroStats", PcWeightRules.maxWeight(0, 0, 1.0, 0, false, 0, 0, 1.0), 150.0);
		// 減重 100 + 原始 STR 減重 10：150*floor(15+7.2+1)=3450，*（1+1+0.4）=8280
		check("armorReduction", PcWeightRules.maxWeight(25, 18, 1.0, 100, false, 10, 0, 1.0), 8280.0);
		// 減重術單獨：1650+180=1830（加在倍率前）
		check("decreaseWeightOnly", PcWeightRules.maxWeight(10, 10, 1.0, 0, true, 0, 0, 1.0), 1830.0);

		if (failures > 0) {
			System.out.println("PcWeightRulesTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcWeightRulesTest PASS");
	}
}
