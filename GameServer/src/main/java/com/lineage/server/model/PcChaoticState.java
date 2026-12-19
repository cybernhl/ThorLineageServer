package com.lineage.server.model;

import java.io.Serializable;

/**
 * 混亂旗標零件（實體拆解第四十三輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_isCHAOTIC（初始 false），原值存取無夾取；
 * 混亂效果封包留 sendVisualEffectAtTeleport 呼叫端。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcChaoticState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean _isCHAOTIC = false;

	public boolean isCHAOTIC() {
		return this._isCHAOTIC;
	}

	public void setCHAOTIC(final boolean flag) {
		this._isCHAOTIC = flag;
	}
}
