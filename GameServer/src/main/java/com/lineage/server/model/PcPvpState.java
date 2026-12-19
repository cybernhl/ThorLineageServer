package com.lineage.server.model;

import java.io.Serializable;

/**
 * PVP 旗標零件（實體拆解第四十七輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_pvp（初始 false），原值存取無夾取；
 * 方法名 setPVP/isPVP 全大寫原樣保留。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcPvpState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean _pvp = false;

	public void setPVP(final boolean b) {
		_pvp = b;
	}

	public boolean isPVP() {
		return _pvp;
	}
}
