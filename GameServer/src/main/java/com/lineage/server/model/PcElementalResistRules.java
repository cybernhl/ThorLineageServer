package com.lineage.server.model;

/**
 * 屬性抗性係數純計算零件（實體拆解第八輪自
 * L1PcInstance.receiveDamage(attacker, damage, attr) 抽出）。
 * 公式逐字搬移，行為不變；MR 減半擲骰與屬性抗性讀取仍留 L1PcInstance。
 */
public final class PcElementalResistRules {

	private PcElementalResistRules() {
	}

	/**
	 * 抗性值 -> 傷害係數：resistFloor = 帶號 (int)(0.32*|resist|)，
	 * coefficient = 1 - resistFloor/32 + 3/32。
	 * 例：resist 0 -> 1.09375、100 -> 0.09375、112 -> 0、-100 -> 2.09375。
	 */
	public static double coefficient(final int resist) {
		int resistFloor = (int) (0.32 * Math.abs(resist));
		if (resist >= 0) {
			resistFloor *= 1;

		} else {
			resistFloor *= -1;
		}

		final double attrDeffence = resistFloor / 32.0;

		final double coefficient = (1.0 - attrDeffence + 3.0 / 32.0);//0.09375
		return coefficient;
	}

	/**
	 * 套用係數：係數 >0 才乘，係數 <=0 時傷害原樣回傳
	 * （既有行為：高抗性不是歸零，而是完全不套用）。
	 */
	public static double applyResist(final double damage, final int resist) {
		final double coefficient = coefficient(resist);
		if (coefficient > 0) {
			return damage * coefficient;
		}
		return damage;
	}
}
