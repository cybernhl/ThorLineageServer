package com.lineage.server.model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * 物品旅館資料零件（實體拆解第一百二十輪自
 * L1ItemInstance 抽出）。原 _keyId/_innNpcId/
 * _dueTime/_isHall 原值存取無夾取、初始 0/0/null/
 * false；checkRoomOrHall 命名不對稱保留在呼叫端
 * 舊方法。每物品一份，外部介面零改動；
 * implements Serializable 以不破壞序列化鏈。
 */
public final class ItemInnState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _keyId = 0;

	private int _innNpcId = 0;

	private Timestamp _dueTime;

	private boolean _isHall;

	public int getKeyId() {
		return this._keyId;
	}

	public void setKeyId(final int keyId) {
		this._keyId = keyId;
	}

	public int getInnNpcId() {
		return this._innNpcId;
	}

	public void setInnNpcId(final int innNpcId) {
		this._innNpcId = innNpcId;
	}

	public boolean isHall() {
		return this._isHall;
	}

	public void setHall(final boolean hall) {
		this._isHall = hall;
	}

	public Timestamp getDueTime() {
		return this._dueTime;
	}

	public void setDueTime(final Timestamp dueTime) {
		this._dueTime = dueTime;
	}
}
