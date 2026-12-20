package com.lineage.server.model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * 物品核心狀態零件（實體拆解第一百零九輪自 L1ItemInstance
 * 抽出）。欄位原樣搬移：_count/_itemId/_isEquipped/
 * _isEquippedTemp/_isIdentified/_lastWeight/_gamno/
 * _lastUsed（原值存取無夾取；count 初始 1 原在建構子，
 * 移入零件預設；_item/_pc 參照與 setItem 連動 itemId
 * 留呼叫端）。每物品一份，舊方法轉呼叫，外部介面零改動；
 * 不進 DB。implements Serializable 以不破壞序列化鏈。
 */
public final class ItemCoreState implements Serializable {

	private static final long serialVersionUID = 1L;

	private long _count = 1;

	private int _itemId;

	private boolean _isEquipped = false;

	private boolean _isEquippedTemp = false;

	private boolean _isIdentified = false;

	private int _lastWeight;

	private String _gamno = null;

	private Timestamp _lastUsed = null;

	public long getCount() {
		return this._count;
	}

	public void setCount(final long count) {
		this._count = count;
	}

	public int getItemId() {
		return this._itemId;
	}

	public void setItemId(final int itemId) {
		this._itemId = itemId;
	}

	public boolean isEquipped() {
		return this._isEquipped;
	}

	public void setEquipped(final boolean equipped) {
		this._isEquipped = equipped;
	}

	public boolean isEquippedTemp() {
		return this._isEquippedTemp;
	}

	public void setEquippedTemp(final boolean isEquippedTemp) {
		this._isEquippedTemp = isEquippedTemp;
	}

	public boolean isIdentified() {
		return this._isIdentified;
	}

	public void setIdentified(final boolean identified) {
		this._isIdentified = identified;
	}

	public int getLastWeight() {
		return this._lastWeight;
	}

	public void setLastWeight(final int weight) {
		this._lastWeight = weight;
	}

	public String getGamno() {
		return this._gamno;
	}

	public void setGamno(final String gamno) {
		this._gamno = gamno;
	}

	public Timestamp getLastUsed() {
		return this._lastUsed;
	}

	public void setLastUsed(final Timestamp t) {
		this._lastUsed = t;
	}
}
