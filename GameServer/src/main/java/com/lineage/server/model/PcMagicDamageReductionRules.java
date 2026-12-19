package com.lineage.server.model;

import java.util.HashMap;
import java.util.Map;

/**
 * 連續魔法減傷表零件（實體拆解第十一輪自 L1PcInstance 抽出）。
 * static 表與公式逐字搬移、行為不變；每 Pc 的時間狀態（_oldTime）
 * 與 isMagicDamager 入口仍留 L1PcInstance，GameServer 啟動仍呼叫
 * L1PcInstance.load() 轉呼叫本零件 load()。
 *
 * 表語意（原 load 迴圈）：interval 1..2000ms 有值，2000 起每跨
 * 100ms 門檻百分比少 3.33（2000..1901 -> 96.67、100..1 -> 33.40）；
 * interval 0、負值或 >2000 查無值，傷害原樣。load() 未呼叫時表為空，
 * 同樣原樣（既有行為保留）。
 */
public final class PcMagicDamageReductionRules {

	private static final Map<Long, Double> _magicDamagerList = new HashMap<Long, Double>();

	private PcMagicDamageReductionRules() {
	}

	/** 連續魔法減低損傷值預先載入（原 L1PcInstance.load 迴圈逐字）。 */
	public static void load() {
		double newdmg = 100.00;
		for (long i = 2000; i > 0; i--) {
			if (i % 100 == 0) {
				newdmg -= 3.33;
			}
			_magicDamagerList.put(i, newdmg);
		}
	}

	/**
	 * 依距上次魔法傷害的 interval（ms）減傷：
	 * damage < 0 原樣回傳；查表有值時 damage * percent / 100；
	 * 查無值原樣；非負路徑結果下限 0（原 Math.max(newdmg, 0)）。
	 * _oldTime 是否更新由呼叫端依原邏輯決定（damage >= 0 才更新）。
	 */
	public static double reduce(final double damage, final long interval) {
		double newdmg = 0;
		if (damage < 0) {
			newdmg = damage;

		} else {
			final Double tmpnewdmg = _magicDamagerList.get(interval);
			if (tmpnewdmg != null) {
				newdmg = (damage * tmpnewdmg) / 100;

			} else {
				newdmg = damage;
			}
			newdmg = Math.max(newdmg, 0);
		}
		return newdmg;
	}
}
