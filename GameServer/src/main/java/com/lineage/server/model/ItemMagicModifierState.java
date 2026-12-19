package com.lineage.server.model;

import java.io.Serializable;

/**
 * 物品魔法修正零件（實體拆解第七十六輪自 L1ItemInstance 抽出）。
 * 欄位原樣搬移：_acByMagic/_dmgByMagic/_holyDmgByMagic/
 * _hitByMagic 基礎值（原值存取無夾取）。getDmgByMagic 的
 * 鑲嵌/寶石加成與 getHitByMagic 的寶石加成計算留呼叫端，
 * 零件只供基礎值。每 Item 一份。舊方法一對一轉呼叫，外部
 * 介面零改動；不進 DB。implements Serializable 以不破壞
 * 序列化鏈。
 */
public final class ItemMagicModifierState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _acByMagic = 0;

	private int _dmgByMagic = 0;

	private int _holyDmgByMagic = 0;

	private int _hitByMagic = 0;

	public int getAcByMagic() {
		return this._acByMagic;
	}

	public void setAcByMagic(final int i) {
		this._acByMagic = i;
	}

	public int getDmgByMagic() {
		return this._dmgByMagic;
	}

	public void setDmgByMagic(final int i) {
		this._dmgByMagic = i;
	}

	public int getHolyDmgByMagic() {
		return this._holyDmgByMagic;
	}

	public void setHolyDmgByMagic(final int i) {
		this._holyDmgByMagic = i;
	}

	public int getHitByMagic() {
		return this._hitByMagic;
	}

	public void setHitByMagic(final int i) {
		this._hitByMagic = i;
	}
}
