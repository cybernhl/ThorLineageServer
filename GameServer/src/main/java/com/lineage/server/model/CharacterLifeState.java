package com.lineage.server.model;

import java.io.Serializable;

/**
 * 角色生命/雜項狀態零件（實體拆解第一百零五輪自 L1Character
 * 抽出）。欄位原樣搬移：_isDead/_status/_tmp/_tmp_mr/
 * _dodge_up/_dodge_down/_Bloodletting/_innKeyId/
 * _innRoomNumber/_isHall（原值存取；dodge add 夾 0..10
 * 逐字進零件，resurrect 副作用留呼叫端）。package-private
 * _paralysis 屬介面面跳過。每 Character 一份，舊方法轉呼叫，
 * 外部介面零改動；不進 DB。implements Serializable。
 */
public final class CharacterLifeState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean _isDead;

	private int _status;

	private int _tmp;

	private int _tmpMr;

	private int _dodgeUp = 0;

	private int _dodgeDown = 0;

	private int _bloodletting;

	private int _innKeyId;

	private int _innRoomNumber;

	private boolean _isHall;

	public boolean isDead() {
		return this._isDead;
	}

	public void setDead(final boolean flag) {
		this._isDead = flag;
	}

	public int getStatus() {
		return this._status;
	}

	public void setStatus(final int i) {
		this._status = i;
	}

	public int getTmp() {
		return this._tmp;
	}

	public void setTmp(final int tmp) {
		this._tmp = tmp;
	}

	public int getTmpMr() {
		return this._tmpMr;
	}

	public void setTmpMr(final int tmp) {
		this._tmpMr = tmp;
	}

	public int getDodge() {
		return this._dodgeUp;
	}

	public void addDodge(final int i) {
		this._dodgeUp += i;
		if (this._dodgeUp > 10) {
			this._dodgeUp = 10;
		} else if (this._dodgeUp < 0) {
			this._dodgeUp = 0;
		}
	}

	public int getDodgeDown() {
		return this._dodgeDown;
	}

	public void addDodgeDown(final int i) {
		this._dodgeDown += i;
		if (this._dodgeDown > 10) {
			this._dodgeDown = 10;
		} else if (this._dodgeDown < 0) {
			this._dodgeDown = 0;
		}
	}

	public int getBloodletting() {
		return this._bloodletting;
	}

	public void setBloodletting(final int i) {
		this._bloodletting = i;
	}

	public int getInnKeyId() {
		return this._innKeyId;
	}

	public void setInnKeyId(final int i) {
		this._innKeyId = i;
	}

	public int getInnRoomNumber() {
		return this._innRoomNumber;
	}

	public void setInnRoomNumber(final int i) {
		this._innRoomNumber = i;
	}

	public boolean isHall() {
		return this._isHall;
	}

	public void setHall(final boolean i) {
		this._isHall = i;
	}
}
