package com.lineage.server.model;

import java.io.Serializable;

/**
 * 選取位置/檢查旗標零件（實體拆解第五十三輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_mode_id（記錄選取位置，初始 0）、_check_item
 * （初始 false）、_global_time（初始 0），原值存取無夾取。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcModeCheckState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _mode_id = 0;

	public void set_mode_id(int mode) {
		_mode_id = mode;
	}

	public int get_mode_id() {
		return _mode_id;
	}

	private boolean _check_item = false;

	public void set_check_item(boolean b) {
		_check_item = b;
	}

	public boolean get_check_item() {
		return _check_item;
	}

	private long _global_time = 0;

	public long get_global_time() {
		return _global_time;
	}

	public void set_global_time(final long global_time) {
		_global_time = global_time;
	}
}
