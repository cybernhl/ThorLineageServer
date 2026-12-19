package com.lineage.server.model;

import java.io.Serializable;
import java.util.Random;

/**
 * 機率 modifier 狀態零件（實體拆解第十四輪自 L1PcInstance 抽出）。
 * 兩組欄位原樣搬移：_int1/_int2 機率增加攻擊力、_dd1/_dd2 機率傷害減免，
 * set_dmgAdd/set_dmgDowe 名為 set、實為 += 累加（卸下傳負值）。
 * 擲骰判定逐字：機率欄為 0 直接不觸發（不擲骰）；
 * (random.nextInt(100)+1) <= 機率欄 才觸發，機率欄 >=100 必觸發、
 * 負值永不觸發。roll 回傳 Integer：null=未觸發、非 null=觸發值
 * （觸發值可為 0），讓 L1PcInstance 保留觸發時 doll show_action
 * 副作用的原邏輯。舊方法轉呼叫，外部讀寫者（Doll_DmgR/Doll_DmgDownR
 * 寫、L1AttackPc/L1AttackNpc/L1MagicPc/L1MagicNpc 讀）零改動；
 * 不進 DB、無同步。implements Serializable 以不破壞序列化鏈。
 */
public final class PcChanceModifiers implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _int1;// 機率增加攻擊力
	private int _int2;// 機率(1/100)

	public void set_dmgAdd(int int1, int int2) {
		_int1 += int1;
		_int2 += int2;
	}

	/** 觸發回傳 _int1、未觸發回傳 null（原 dmgAdd 判定逐字）。 */
	public Integer rollDmgAdd(final Random random) {
		if (_int2 == 0) {
			return null;
		}
		if ((random.nextInt(100) + 1) <= _int2) {
			return _int1;
		}
		return null;
	}

	private int _dd1;// 機率傷害減免
	private int _dd2;// 機率(1/100)

	public void set_dmgDowe(int int1, int int2) {
		_dd1 += int1;
		_dd2 += int2;
	}

	/** 觸發回傳 _dd1、未觸發回傳 null（原 dmgDowe 判定逐字）。 */
	public Integer rollDmgDowe(final Random random) {
		if (_dd2 == 0) {
			return null;
		}
		if ((random.nextInt(100) + 1) <= _dd2) {
			return _dd1;
		}
		return null;
	}
}
