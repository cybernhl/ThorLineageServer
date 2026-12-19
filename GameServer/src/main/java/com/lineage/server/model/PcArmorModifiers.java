package com.lineage.server.model;

import java.io.Serializable;
import java.util.Random;

/**
 * 傷害減免狀態零件（實體拆解第六輪自 L1PcInstance 抽出，第一個狀態零件）。
 * 設計見 docs/Entity_Decomposition_Discussion.md 第六輪設計節：
 * 五個欄位原樣搬移、方法與舊 L1PcInstance 方法一對一、舊方法轉呼叫，
 * 外部讀寫者零改動；不進 DB、無 setter/reset、無同步，語意與抽取前相同。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcArmorModifiers implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _damageReductionByArmor = 0; // 防具增加傷害減免

	/**
	 * 防具固定減免：總值 >10 時回傳 11..總值 的隨機值，<=10（含負值）原值。
	 * 隨機源由呼叫端傳入（原 L1PcInstance static _random），零件不自建。
	 */
	public int getDamageReductionByArmor(final Random random) {
		int damageReduction = 0;
		if (_damageReductionByArmor > 10) {
			damageReduction = 10 + (random.nextInt((_damageReductionByArmor - 10)) + 1);

		} else {
			damageReduction = _damageReductionByArmor;
		}
		return damageReduction;
	}

	public void addDamageReductionByArmor(final int i) {
		this._damageReductionByArmor += i;
	}

	private double _damageReductionByArmor1 = 0.0D; // 防具增加伤害减免（強化，比例）

	public double getDamageReductionByArmor1() {
		return this._damageReductionByArmor1;
	}

	public void addDamageReductionByArmor1(final int i) {
		this._damageReductionByArmor1 += (i / 100D);
	}

	private double _damageReductionByArmor2 = 0.0D; // 防具增加伤害减免（強化，原始值）

	public double getDamageReductionByArmor2() {
		return this._damageReductionByArmor2;
	}

	// 與 Armor1 單位不對稱（不除 100），原樣保留不修正。
	public void addDamageReductionByArmor2(final int i) {
		this._damageReductionByArmor2 += i;
	}

	private int _reductionDmg = 0; // 套裝減免物理傷害

	public void addReductionDmg(final int add) {
		_reductionDmg += add;
	}

	public int getReductionDmg() {
		return _reductionDmg;
	}

	private int _magicReductionDmg = 0; // 套裝減免魔法傷害

	public void addMagicReductionDmg(final int add) {
		_magicReductionDmg += add;
	}

	public int getMagicReductionDmg() {
		return _magicReductionDmg;
	}
}
