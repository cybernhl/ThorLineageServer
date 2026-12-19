package com.lineage.server.model;

import java.io.Serializable;

/**
 * 武器類型/隊伍編號零件（實體拆解第六十六輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_currentWeapon（裝備的武器類型，建構子原設
 * 0＝預設值）、_partyID，原值存取、不夾取。
 * _weapon/_party 參照本身屬核心欄位，留原處。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcWeaponPartyState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _currentWeapon;

	private int _partyID;

	public int getCurrentWeapon() {
		return this._currentWeapon;
	}

	public void setCurrentWeapon(final int i) {
		this._currentWeapon = i;
	}

	public int getPartyID() {
		return this._partyID;
	}

	public void setPartyID(final int partyID) {
		this._partyID = partyID;
	}
}
