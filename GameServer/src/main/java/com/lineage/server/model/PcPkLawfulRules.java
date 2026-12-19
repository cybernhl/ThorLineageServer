package com.lineage.server.model;

/**
 * PK 正義值懲罰純計算零件（實體拆解第九輪自 L1PcInstance 死亡處理抽出）。
 * 原公式在 fightPc 與 lastAttacker（寵物）兩段重複，逐字搬移、行為不變；
 * PK 計數、封包與 setLawful 仍留 L1PcInstance。
 *
 * 不對稱原樣保留：fightPc 段在被害者 pinkName 時把結果歸零，
 * lastAttacker（寵物）段沒有這一步——以兩個入口區分，不擅自統一。
 */
public final class PcPkLawfulRules {

	private PcPkLawfulRules() {
	}

	/**
	 * 寵物（lastAttacker）段：無 pinkName 歸零。
	 * level &lt; 50 用 -(level^2 &lt;&lt; 2)，否則 -(int)(level^3 * 0.08)；
	 * 再與 currentLawful - 1000 取較小者（連續 PK 至少再扣 1000），
	 * 下限 -32768。
	 */
	public static int pkLawful(final int level, final int currentLawful) {
		int lawful;

		if (level < 50) {
			lawful = -1 * (((int) Math.pow(level, 2)) << 2);

		} else {
			lawful = -1 * (int) ((Math.pow(level, 3) * 0.08));
		}
		if ((currentLawful - 1000) < lawful) {
			lawful = currentLawful - 1000;
		}

		if (lawful <= -32768) {
			lawful = -32768;
		}
		return lawful;
	}

	/**
	 * fightPc 段：同上公式，外加被害者 pinkName 且結果為負時歸零
	 * （原 `if (this.pinkName && lawful < 0) lawful = 0;`，this 為被害者）。
	 */
	public static int pkLawful(final int level, final int currentLawful,
			final boolean victimPinkName) {
		int lawful = pkLawful(level, currentLawful);
		if (victimPinkName && lawful < 0) {
			lawful = 0;
		}
		return lawful;
	}
}
