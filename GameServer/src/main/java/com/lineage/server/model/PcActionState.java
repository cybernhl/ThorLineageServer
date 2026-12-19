package com.lineage.server.model;

import java.io.Serializable;

/**
 * 表情動作/解除卡點零件（實體拆解第五十輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_actionId（角色表情動作代號，初始 -1）、
 * _unfreezingTime（解除人物卡點，初始 0），原值存取無夾取。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcActionState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _actionId = -1;

	public void set_actionId(final int actionId) {
		_actionId = actionId;
	}

	public int get_actionId() {
		return _actionId;
	}

	private int _unfreezingTime = 0;

	public void set_unfreezingTime(final int i) {
		_unfreezingTime = i;
	}

	public int get_unfreezingTime() {
		return _unfreezingTime;
	}
}
