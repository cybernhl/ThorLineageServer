package com.lineage.server.model;

import java.io.Serializable;

/**
 * 暫存 objid/狀態旗標零件（實體拆解第五十七輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_tempID（暫時紀錄的 objid，初始 0）、_isTeleport
 * （傳送狀態中）、_isDrink（醉酒）、_isGres、_isPinkName（紅名），
 * 旗標初始皆 false，原值存取無夾取。setTeleport(true) 解除攻擊目標
 * 的副作用留在 L1PcInstance 舊方法，本零件只存旗標。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcTempFlagState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _tempID;

	public int getTempID() {
		return this._tempID;
	}

	public void setTempID(final int tempID) {
		this._tempID = tempID;
	}

	private boolean _isTeleport = false;

	public boolean isTeleport() {
		return this._isTeleport;
	}

	public void setTeleport(final boolean flag) {
		this._isTeleport = flag;
	}

	private boolean _isDrink = false;

	public boolean isDrink() {
		return this._isDrink;
	}

	public void setDrink(final boolean flag) {
		this._isDrink = flag;
	}

	private boolean _isGres = false;

	public boolean isGres() {
		return this._isGres;
	}

	public void setGres(final boolean flag) {
		this._isGres = flag;
	}

	private boolean _isPinkName = false;

	public boolean isPinkName() {
		return this._isPinkName;
	}

	public void setPinkName(final boolean flag) {
		this._isPinkName = flag;
	}
}
