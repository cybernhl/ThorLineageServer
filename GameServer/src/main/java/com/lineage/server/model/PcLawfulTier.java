package com.lineage.server.model;

/**
 * 正義值階級判定純邏輯零件（實體拆解第三輪自 L1PcInstance.lawfulUpdate 抽出）。
 * 區間逐字搬移，行為不變；封包與旗標狀態仍由 L1PcInstance 處理。
 */
public final class PcLawfulTier {

	public static final int NONE = 0;
	public static final int JUSTICE_L1 = 1;
	public static final int JUSTICE_L2 = 2;
	public static final int JUSTICE_L3 = 3;
	public static final int EVIL_L1 = -1;
	public static final int EVIL_L2 = -2;
	public static final int EVIL_L3 = -3;

	private PcLawfulTier() {
	}

	public static int tier(final int lawful) {
		if (lawful >= 10000 && lawful <= 19999) {
			return JUSTICE_L1;
		} else if (lawful >= 20000 && lawful <= 29999) {
			return JUSTICE_L2;
		} else if (lawful >= 30000 && lawful <= 39999) {
			return JUSTICE_L3;
		} else if (lawful >= -19999 && lawful <= -10000) {
			return EVIL_L1;
		} else if (lawful >= -29999 && lawful <= -20000) {
			return EVIL_L2;
		} else if (lawful >= -39999 && lawful <= -30000) {
			return EVIL_L3;
		}
		return NONE;
	}
}
