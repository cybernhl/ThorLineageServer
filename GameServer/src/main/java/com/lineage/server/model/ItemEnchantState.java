package com.lineage.server.model;

import java.io.Serializable;

/**
 * 物品強化零件（實體拆解第八十六輪自 L1ItemInstance 抽出）。
 * 欄位原樣搬移：_enchantLevel/_bless/_attrEnchantKind/
 * _attrEnchantLevel，皆原值存取無夾取/無範圍驗證（祝福值
 * 0/128 等編碼與屬性強化等級超出註解範圍照存的怪癖保留）。
 * 建構子 _enchantLevel=0 為預設值移除。名稱組裝的屬性
 * 字串表留呼叫端。
 * 每 Item 一份。舊方法一對一轉呼叫，外部介面零改動；
 * 不進 DB。implements Serializable 以不破壞序列化鏈。
 */
public final class ItemEnchantState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _enchantLevel;

	private int _bless;

	private int _attrEnchantKind;

	private int _attrEnchantLevel;

	public int getEnchantLevel() {
		return this._enchantLevel;
	}

	public void setEnchantLevel(final int v) {
		this._enchantLevel = v;
	}

	public int getBless() {
		return this._bless;
	}

	public void setBless(final int v) {
		this._bless = v;
	}

	public int getAttrEnchantKind() {
		return this._attrEnchantKind;
	}

	public void setAttrEnchantKind(final int v) {
		this._attrEnchantKind = v;
	}

	public int getAttrEnchantLevel() {
		return this._attrEnchantLevel;
	}

	public void setAttrEnchantLevel(final int v) {
		this._attrEnchantLevel = v;
	}
}
