package com.lineage.server.model;

import java.io.Serializable;

/**
 * 媽祖祝福狀態零件（實體拆解第二十九輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_mazu（媽祖祝福，初始 false）、
 * _mazu_time（媽祖祝福時間，初始 0），原值存取無夾取；
 * 2400 秒到期判定留呼叫端（C_Windows/Item_Mazu/Npc_Mazu），
 * 零件只存旗標與時間。舊方法一對一同名轉呼叫，
 * 外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcMazuState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean _mazu = false;// 媽祖祝福

	public void set_mazu(boolean b) {
		_mazu = b;
	}

	public boolean is_mazu() {
		return _mazu;
	}

	private long _mazu_time = 0;// 媽祖祝福時間

	public long get_mazu_time() {
		return _mazu_time;
	}

	public void set_mazu_time(long time) {
		_mazu_time = time;
	}
}
