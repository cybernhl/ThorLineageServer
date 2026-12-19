package com.lineage.server.model;

import java.io.Serializable;

/**
 * 合成相關零件（實體拆解第五十五輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_fwgj（初始 0，原值存取無夾取）、_craftkey
 * （道具合成系統，初始 null，原值存取，null 可寫回）。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcCraftState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _fwgj;

	public void set_fwgj(final int fwgj) {
		_fwgj = fwgj;
	}

	public int get_fwgj() {
		return _fwgj;
	}

	private String _craftkey = null;

	public void set_craftkey(String craftkey) {
		_craftkey = craftkey;
	}

	public String get_craftkey() {
		return _craftkey;
	}
}
