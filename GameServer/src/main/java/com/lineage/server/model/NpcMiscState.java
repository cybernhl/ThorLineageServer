package com.lineage.server.model;

import java.io.Serializable;

/**
 * NPC 雜項狀態零件（實體拆解第一百零七輪自 L1NpcInstance
 * 抽出）。欄位原樣搬移：firstFound/shop_obj_id/glanceError/
 * _mprRunning/_drainedMana/_rest/_isResurrect/
 * _mobGroupInfo/_mobGroupId/_isDropitems/_forDropitems/
 * _bowActId/_ranged/_isremovearmor/_deadTimerTemp/_stop_time。
 * 怪癖逐字保留：getGlanceError 回傳賦值 0（讀即清）、
 * drainMana 上限 40、bow/ranged -1 為未設（template
 * fallback 留呼叫端）、shop 初始 -1、firstFound 初始 true。
 * public _destroyed 與 protected 欄位屬介面面跳過。
 * 每 NPC 一份，舊方法轉呼叫，外部介面零改動；不進 DB。
 */
public final class NpcMiscState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean _firstFound = true;

	private int _shopObjId = -1;

	private int _glanceError = 0;

	private boolean _mprRunning = false;

	private int _drainedMana = 0;

	private boolean _rest = false;

	private boolean _isResurrect = false;

	private L1MobGroupInfo _mobGroupInfo = null;

	private int _mobGroupId = 0;

	private boolean _isDropitems = false;

	private boolean _forDropitems = false;

	private int _bowActId = -1;

	private int _ranged = -1;

	private boolean _isRemoveArmor = false;

	private int _deadTimerTemp = -1;

	private int _stopTime = -1;

	public boolean isFirstFound() {
		return this._firstFound;
	}

	public void setFirstFound(final boolean flag) {
		this._firstFound = flag;
	}

	public int getShopObjId() {
		return this._shopObjId;
	}

	public void setShopObjId(final int id) {
		this._shopObjId = id;
	}

	public void addGlanceError() {
		this._glanceError++;
	}

	public void clearGlanceError() {
		this._glanceError = 0;
	}

	public int getGlanceError() {
		return this._glanceError = 0;
	}

	public boolean isMprRunning() {
		return this._mprRunning;
	}

	public void setMprRunning(final boolean flag) {
		this._mprRunning = flag;
	}

	public int drainMana(final int drain, final int currentMp) {
		if (this._drainedMana >= 40) {
			return 0;
		}
		int result = Math.min(drain, currentMp);
		if (this._drainedMana + result > 40) {
			result = 40 - this._drainedMana;
		}
		this._drainedMana += result;
		return result;
	}

	public boolean isRest() {
		return this._rest;
	}

	public void setRest(final boolean rest) {
		this._rest = rest;
	}

	public boolean isResurrect() {
		return this._isResurrect;
	}

	public void setResurrect(final boolean flag) {
		this._isResurrect = flag;
	}

	public L1MobGroupInfo getMobGroupInfo() {
		return this._mobGroupInfo;
	}

	public void setMobGroupInfo(final L1MobGroupInfo m) {
		this._mobGroupInfo = m;
	}

	public int getMobGroupId() {
		return this._mobGroupId;
	}

	public void setMobGroupId(final int i) {
		this._mobGroupId = i;
	}

	public boolean isDropitems() {
		return this._isDropitems;
	}

	public void setDropitems(final boolean i) {
		this._isDropitems = i;
	}

	public boolean isForDropitems() {
		return this._forDropitems;
	}

	public void setForDropitems(final boolean i) {
		this._forDropitems = i;
	}

	public int getBowActId() {
		return this._bowActId;
	}

	public void setBowActId(final int bowActId) {
		this._bowActId = bowActId;
	}

	public int getRanged() {
		return this._ranged;
	}

	public void setRanged(final int ranged) {
		this._ranged = ranged;
	}

	public boolean isRemoveArmor() {
		return this._isRemoveArmor;
	}

	public void setRemoveArmor(final boolean flag) {
		this._isRemoveArmor = flag;
	}

	public int getDeadTimerTemp() {
		return this._deadTimerTemp;
	}

	public void setDeadTimerTemp(final int time) {
		this._deadTimerTemp = time;
	}

	public int getStopTime() {
		return this._stopTime;
	}

	public void setStopTime(final int time) {
		this._stopTime = time;
	}
}
