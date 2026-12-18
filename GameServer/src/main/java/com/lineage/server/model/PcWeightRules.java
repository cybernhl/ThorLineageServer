package com.lineage.server.model;

/**
 * 背包最大負重純計算零件（實體拆解第四輪自 L1PcInstance.getMaxWeight 抽出）。
 * 公式逐字搬移，行為不變；狀態讀取（能力值、技能效果、設定倍率）
 * 仍由 L1PcInstance 處理後傳入。
 */
public final class PcWeightRules {

	private PcWeightRules() {
	}

	public static double maxWeight(final int str, final int con, final double weightUP,
			final int weightReduction, final boolean decreaseWeight,
			final int originalStrWeightReduction, final int originalConWeightReduction,
			final double rateWeightLimit) {
		double maxWeight = (150 * (Math.floor(0.6 * str + 0.4 * con + 1))) * weightUP;

		double weightReductionByArmor = weightReduction; // 減重設置
		weightReductionByArmor /= 100;

		int weightReductionByMagic = 0;
		if (decreaseWeight) { // 減重術效果
			weightReductionByMagic = 180;
		}

		double originalWeightReduction = 0;
		originalWeightReduction += 0.04 * (originalStrWeightReduction + originalConWeightReduction);

		final double weightReductionTotal = 1 + weightReductionByArmor + originalWeightReduction;

		maxWeight *= weightReductionTotal;

		maxWeight += weightReductionByMagic;

		maxWeight *= rateWeightLimit; // 服務器提高設置

		return maxWeight;
	}
}
