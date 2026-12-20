package com.lineage.server.model;

import java.io.Serializable;

import com.lineage.server.templates.L1ItemGem;
import com.lineage.server.templates.L1ItemPower_name;

/**
 * 物品凹槽/寶石參照零件（實體拆解第一百三十九輪自
 * L1ItemInstance 抽出）：凹槽 _power_name、武器寶石
 * _Gem_name，初始 null、參照原值不複製。名稱組裝與
 * 屬性計算副作用留呼叫端。非 Serializable 型別不加
 * transient、比照原欄位原樣保留。每物品一份，
 * 外部介面零改動（set/get_power_name、set/get_Gem_name
 * 簽名不變）。
 */
public final class ItemNameRefState implements Serializable {

	private static final long serialVersionUID = 1L;

	private L1ItemPower_name _powerName = null;

	private L1ItemGem _gemName = null;

	public L1ItemPower_name getPowerName() {
		return this._powerName;
	}

	public void setPowerName(final L1ItemPower_name powerName) {
		this._powerName = powerName;
	}

	public L1ItemGem getGemName() {
		return this._gemName;
	}

	public void setGemName(final L1ItemGem gemName) {
		this._gemName = gemName;
	}
}
