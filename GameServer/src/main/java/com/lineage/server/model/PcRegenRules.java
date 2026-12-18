package com.lineage.server.model;

/**
 * 玩家 HP/MP 自然回復判定純邏輯零件（實體拆解第二輪自 L1PcInstance 抽出）。
 * 公式與門檻逐字搬移，行為不變；輸入皆為值型別，可獨立測試。
 */
public final class PcRegenRules {

	private PcRegenRules() {
	}

	/** HP 回復所需的 regenType 門檻（原 regenMax）。 */
	public static int hpRegenMax(final int level, final boolean knight) {
		final int lvlTable[] = new int[] { 30, 25, 20, 16, 14, 12, 11, 10, 9, 3, 2 };

		int regenLvl = Math.min(10, level);
		if ((30 <= level) && knight) {
			regenLvl = 11;
		}
		return lvlTable[regenLvl - 1] << 2;
	}

	/** HP 回復成立判定（原 isRegenHp）。 */
	public static boolean isRegenHp(final boolean regenActive,
			final boolean exoticVitalize, final boolean additionalFire,
			final int hpRegenType, final int level, final boolean knight,
			final int weight182, final int food) {
		if (!regenActive) {
			return false;
		}
		if (exoticVitalize || additionalFire) {
			return hpRegenType >= hpRegenMax(level, knight);
		}
		if (120 <= weight182) {
			return false;
		}
		if ((food < 3)) {
			return false;
		}
		return hpRegenType >= hpRegenMax(level, knight);
	}

	/** MP 回復成立判定（原 isRegenMp，門檻固定 64）。 */
	public static boolean isRegenMp(final boolean regenActive,
			final boolean exoticVitalize, final boolean additionalFire,
			final int mpRegenType, final int weight182, final int food) {
		if (!regenActive) {
			return false;
		}
		if (exoticVitalize || additionalFire) {
			return mpRegenType >= 64;
		}
		if (120 <= weight182) {
			return false;
		}
		if ((food < 3)) {
			return false;
		}
		return mpRegenType >= 64;
	}
}
