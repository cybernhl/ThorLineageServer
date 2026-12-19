package com.lineage.server.model;

import java.io.Serializable;

/**
 * 決鬥/呼喚盟友零件（實體拆解第四十四輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_fightId（決鬥對像 OBJID）、_callClanId
 * （呼喚盟友對像 OBJID）、_callClanHeading（呼喚盟友時自己的面向），
 * 初始皆 0，原值存取無夾取（負值/面向範圍不驗證）。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcFightClanState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _fightId;

	public int getFightId() {
		return this._fightId;
	}

	public void setFightId(final int i) {
		this._fightId = i;
	}

	private int _callClanId;

	public int getCallClanId() {
		return this._callClanId;
	}

	public void setCallClanId(final int i) {
		this._callClanId = i;
	}

	private int _callClanHeading;

	public int getCallClanHeading() {
		return this._callClanHeading;
	}

	public void setCallClanHeading(final int i) {
		this._callClanHeading = i;
	}
}
