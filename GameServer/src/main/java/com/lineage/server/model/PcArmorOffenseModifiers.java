package com.lineage.server.model;

import java.io.Serializable;

/**
 * 命中/傷害/弓系進攻 modifier 狀態零件（實體拆解第十輪自 L1PcInstance
 * 抽出，第二個狀態零件）。設計見
 * docs/Entity_Decomposition_Discussion.md 第十輪設計節：
 * 四個欄位原樣搬移、方法與舊 L1PcInstance 方法一對一、舊方法轉呼叫，
 * 外部讀寫者（L1EquipmentSlot/CardSet 寫、L1AttackPc 讀）零改動；
 * 不進 DB、無 setter/reset、無同步，語意與抽取前相同。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcArmorOffenseModifiers implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _hitModifierByArmor = 0; // 防具增加物理命中

	public int getHitModifierByArmor() {
		return this._hitModifierByArmor;
	}

	public void addHitModifierByArmor(final int i) {
		this._hitModifierByArmor += i;
	}

	private int _dmgModifierByArmor = 0; // 防具增加物理傷害

	public int getDmgModifierByArmor() {
		return this._dmgModifierByArmor;
	}

	public void addDmgModifierByArmor(final int i) {
		this._dmgModifierByArmor += i;
	}

	private int _bowHitModifierByArmor = 0; // 防具增加遠距離物理命中

	public int getBowHitModifierByArmor() {
		return this._bowHitModifierByArmor;
	}

	public void addBowHitModifierByArmor(final int i) {
		this._bowHitModifierByArmor += i;
	}

	private int _bowDmgModifierByArmor = 0; // 防具增加遠距離物理傷害

	public int getBowDmgModifierByArmor() {
		return this._bowDmgModifierByArmor;
	}

	public void addBowDmgModifierByArmor(final int i) {
		this._bowDmgModifierByArmor += i;
	}
}
