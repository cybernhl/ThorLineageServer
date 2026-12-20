package com.lineage.server.model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * 物品使用狀態零件（實體拆解第一百二十一輪自
 * L1ItemInstance 抽出）。原 _isNowLighting/_isMatch/
 * _char_objid（初始 -1）/_time（使用期限）原值存取
 * 無夾取；名稱組裝讀 _time、強化流程寫 _char_objid
 * 留呼叫端。每物品一份，外部介面零改動；
 * implements Serializable 以不破壞序列化鏈。
 */
public final class ItemUseState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean _isNowLighting = false;

	private boolean _isMatch = false;

	private int _charObjid = -1;

	private Timestamp _time = null;

	public boolean isNowLighting() {
		return this._isNowLighting;
	}

	public void setNowLighting(final boolean flag) {
		this._isNowLighting = flag;
	}

	public boolean isMatch() {
		return this._isMatch;
	}

	public void setMatch(final boolean match) {
		this._isMatch = match;
	}

	public int getCharObjid() {
		return this._charObjid;
	}

	public void setCharObjid(final int charObjid) {
		this._charObjid = charObjid;
	}

	public Timestamp getTime() {
		return this._time;
	}

	public void setTime(final Timestamp time) {
		this._time = time;
	}
}
