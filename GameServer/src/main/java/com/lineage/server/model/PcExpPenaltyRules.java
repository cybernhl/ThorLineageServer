package com.lineage.server.model;

/**
 * 經驗懲罰/恢復比率純計算零件（實體拆解第七輪自 L1PcInstance
 * deathPenalty/resExp 抽出）。等級比率表逐字搬移，行為不變；
 * needExp 查詢（ExpTable）與 addExp 仍由 L1PcInstance 處理。
 */
public final class PcExpPenaltyRules {

	private PcExpPenaltyRules() {
	}

	/**
	 * 死亡經驗懲罰量：等級 1-10 無懲罰、11-44 扣升等需求 10%、
	 * 45 起逐級遞減至 49 以上 5%。
	 */
	public static long deathPenaltyExp(final int level, final long needExp) {
		long exp = 0;
		switch (level) {
		case 1: case 2: case 3: case 4: case 5:
		case 6: case 7: case 8: case 9: case 10:
			exp = 0;
			break;

		case 11: case 12: case 13: case 14: case 15:
		case 16: case 17: case 18: case 19: case 20:
		case 21: case 22: case 23: case 24: case 25:
		case 26: case 27: case 28: case 29: case 30:
		case 31: case 32: case 33: case 34: case 35:
		case 36: case 37: case 38: case 39: case 40:
		case 41: case 42: case 43: case 44:
			exp = (long) (needExp * 0.1);
			break;

		case 45:
			exp = (long) (needExp * 0.09);
			break;

		case 46:
			exp = (long) (needExp * 0.08);
			break;

		case 47:
			exp = (long) (needExp * 0.07);
			break;

		case 48:
			exp = (long) (needExp * 0.06);
			break;

		case 49:
			exp = (long) (needExp * 0.05);
			break;

		default:
			exp = (long) (needExp * 0.05);
			break;
		}
		return exp;
	}

	/**
	 * 經驗恢復量（resExp）：等級 1-44 恢復升等需求 5%（與懲罰表不同，
	 * 低等級也有）、45 起逐級遞減至 49 以上 2.5%。
	 */
	public static long resExpAmount(final int level, final long needExp) {
		long exp = 0;
		switch (level) {
		case 1: case 2: case 3: case 4: case 5:
		case 6: case 7: case 8: case 9: case 10:
		case 11: case 12: case 13: case 14: case 15:
		case 16: case 17: case 18: case 19: case 20:
		case 21: case 22: case 23: case 24: case 25:
		case 26: case 27: case 28: case 29: case 30:
		case 31: case 32: case 33: case 34: case 35:
		case 36: case 37: case 38: case 39: case 40:
		case 41: case 42: case 43: case 44:
			exp = (long) (needExp * 0.05);
			break;

		case 45:
			exp = (long) (needExp * 0.045);
			break;

		case 46:
			exp = (long) (needExp * 0.04);
			break;

		case 47:
			exp = (long) (needExp * 0.035);
			break;

		case 48:
			exp = (long) (needExp * 0.03);
			break;

		case 49:
			exp = (long) (needExp * 0.025);
			break;

		default:
			exp = (long) (needExp * 0.025);
			break;
		}
		return exp;
	}
}
