package com.lineage.server.model;

import java.io.Serializable;

/**
 * GM 旗標零件（實體拆解第六十四輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_gm、removePcShop（初始 false）、_monitor、
 * _gmInvis、_accessLevel（short，建構子原設 0＝預設值），
 * 原值存取、不夾取（accessLevel 負值照收）。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcGmState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean _gm, removePcShop = false;

	private boolean _monitor;

	private boolean _gmInvis;

	private short _accessLevel;

	public boolean isGm() {
		return this._gm;
	}

	public void setGm(final boolean flag) {
		this._gm = flag;
	}

	public boolean isRemovePcShop() {
		return this.removePcShop;
	}

	public final void setRemovePcShop(final boolean set) {
		this.removePcShop = set;
	}

	public boolean isMonitor() {
		return this._monitor;
	}

	public void setMonitor(final boolean flag) {
		this._monitor = flag;
	}

	public boolean isGmInvis() {
		return this._gmInvis;
	}

	public void setGmInvis(final boolean flag) {
		this._gmInvis = flag;
	}

	public short getAccessLevel() {
		return this._accessLevel;
	}

	public void setAccessLevel(final short i) {
		this._accessLevel = i;
	}
}
