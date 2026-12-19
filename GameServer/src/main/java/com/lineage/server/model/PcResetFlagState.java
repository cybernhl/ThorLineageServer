package com.lineage.server.model;

import java.io.Serializable;

/**
 * 重設旗標零件（實體拆解第四十六輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_rname（重設名稱）、pcShopReName、
 * _retitle（重設封號）、_repass（重設密碼，int 非 boolean），
 * 初始皆 false/0，原值存取無夾取；方法名 rename/retitle/repass
 * 與 is_rname/is_retitle/is_repass 的不對稱原樣保留。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcResetFlagState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean _rname = false;

	public void rename(final boolean b) {
		_rname = b;
	}

	public boolean is_rname() {
		return _rname;
	}

	private boolean pcShopReName = false;

	public void setPcShopReName(final boolean set) {
		this.pcShopReName = set;
	}

	public boolean isPcShopReName() {
		return this.pcShopReName;
	}

	private boolean _retitle = false;

	public boolean is_retitle() {
		return _retitle;
	}

	public void retitle(final boolean b) {
		_retitle = b;
	}

	private int _repass = 0;

	public int is_repass() {
		return _repass;
	}

	public void repass(final int b) {
		_repass = b;
	}
}
