package com.lineage.server.model;

import java.io.Serializable;

/**
 * HP/MP 回復狀態零件（實體拆解第十七輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_hpr/_trueHpr、_mpr/_trueMpr（add 時 true 值累加、
 * 顯示值夾 0 下限，true 為 short 相加溢位繞回的既有行為保留）、
 * hpr_add（add 後 <=0 夾 0）、mpr_add 與 _mpReductionActiveByAwake
 * （現況無讀寫者的死欄位，照樣搬移不刪除）、
 * hp/mp regen 的 active/type/state（state 初始 4=REGENSTATE_NONE）。
 * isRegenHp/isRegenMp 判定（PcRegenRules，第二輪）與技能/負重/食物
 * 讀取留 L1PcInstance，改經本零件 getter 取狀態。
 * 舊方法轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcRegenState implements Serializable {

	private static final long serialVersionUID = 1L;

	private short _hpr = 0;

	private short _trueHpr = 0;

	public short getHpr() {
		return this._hpr;
	}

	public void addHpr(final int i) {
		this._trueHpr += i;
		this._hpr = (short) Math.max(0, this._trueHpr);
	}

	private short _mpr = 0;

	private short _trueMpr = 0;

	public short getMpr() {
		return this._mpr;
	}

	public void addMpr(final int i) {
		this._trueMpr += i;
		this._mpr = (short) Math.max(0, this._trueMpr);
	}

	private int hpr_add = 0;

	private int mpr_add = 0;

	public int getHprAdd() {
		return hpr_add;
	}

	public void addHprAdd(int add) {
		this.hpr_add += add;
		if (this.hpr_add <= 0) {
			this.hpr_add = 0;
		}
	}

	private boolean _mpRegenActive;

	private boolean _mpReductionActiveByAwake;

	private boolean _hpRegenActive;

	private int _hpRegenType = 0;

	private int _hpRegenState = 4;

	public int getHpRegenState() {
		return this._hpRegenState;
	}

	public void set_hpRegenType(final int hpRegenType) {
		this._hpRegenType = hpRegenType;
	}

	public int hpRegenType() {
		return this._hpRegenType;
	}

	private int _mpRegenType = 0;

	private int _mpRegenState = 4;

	public int getMpRegenState() {
		return this._mpRegenState;
	}

	public void set_mpRegenType(final int hpmpRegenType) {
		this._mpRegenType = hpmpRegenType;
	}

	public int mpRegenType() {
		return this._mpRegenType;
	}

	public void setHPRegenState(final int state) {
		this._hpRegenState = state;
	}

	public void setMPRegenState(final int state) {
		this._mpRegenState = state;
	}

	public void startHpRegeneration() {
		if (!this._hpRegenActive) {
			this._hpRegenActive = true;
		}
	}

	public void stopHpRegeneration() {
		if (this._hpRegenActive) {
			this._hpRegenActive = false;
		}
	}

	public boolean getHpRegeneration() {
		return _hpRegenActive;
	}

	public void startMpRegeneration() {
		if (!this._mpRegenActive) {
			this._mpRegenActive = true;
		}
	}

	public void stopMpRegeneration() {
		if (this._mpRegenActive) {
			this._mpRegenActive = false;
		}
	}

	public boolean getMpRegeneration() {
		return _mpRegenActive;
	}
}
