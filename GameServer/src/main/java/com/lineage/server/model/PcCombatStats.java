package com.lineage.server.model;

/**
 * 玩家戰鬥數值純計算零件（實體拆解第一輪自 L1PcInstance 抽出）。
 * 公式逐字搬移自 L1PcInstance.getEr()，行為不變；
 * 輸入皆為值型別，不參照 L1PcInstance，可獨立測試。
 */
public final class PcCombatStats {

	private PcCombatStats() {
	}

	/**
	 * ER（迴避率）計算。職業旗標互斥由呼叫端保證（原 if-else 順序：
	 * 騎士 → 君主/妖精 → 黑暗妖精 → 法師）。
	 */
	public static int er(final boolean strikerGale, final boolean knight,
			final boolean crown, final boolean elf, final boolean darkelf,
			final boolean wizard, final int level, final int dex,
			final int originalEr, final boolean dressEvasion,
			final boolean solidCarriage, final boolean adlv80_1,
			final boolean adlv80_2) {
		if (strikerGale) {
			return 0;
		}

		int er = 0;
		if (knight) {
			er = level >> 2;// /4
		} else if (crown || elf) {
			er = level >> 3;// / 8
		} else if (darkelf) {
			er = level / 6;
		} else if (wizard) {
			er = level / 10;
		}

		er += (dex - 8) >> 1;// / 2
		er += originalEr;

		if (dressEvasion) {// 閃避提升
			er += 12;
		}
		if (solidCarriage) {// 堅固防護
			er += 15;
		}
		if (adlv80_1) {// 卡瑞的祝福(地龍副本)
			er += 30;
		}
		if (adlv80_2) {// 莎爾的祝福(水龍副本)
			er += 15;
		}
		return er;
	}
}
