package com.lineage.server.model;

import java.io.Serializable;

/**
 * DOLL 指定時間回復/給予物品計時狀態零件（實體拆解第二十輪
 * 自 L1PcInstance 抽出）。欄位原樣搬移：_doll_hpr 與其計算/恢復時間、
 * _doll_mpr 與其計算/恢復時間、_doll_get[2]（物品id/數量）與其
 * 計算/給予時間。皆 get/set 原值存取；get_doll_get 回傳內部陣列
 * 本體（呼叫端可直接改元素）的既有行為原樣保留。
 * 舊方法轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcDollTimerState implements Serializable {

	private static final long serialVersionUID = 1L;

	// DOLL 指定時間HP恢復
	private int _doll_hpr = 0;

	public int get_doll_hpr() {
		return _doll_hpr;
	}

	public void set_doll_hpr(int hpr) {
		_doll_hpr = hpr;
	}

	private int _doll_hpr_time = 0;// 計算用時間(秒)

	public int get_doll_hpr_time() {
		return _doll_hpr_time;
	}

	public void set_doll_hpr_time(int time) {
		_doll_hpr_time = time;
	}

	private int _doll_hpr_time_src = 0;// 恢復時間(秒)

	public int get_doll_hpr_time_src() {
		return _doll_hpr_time_src;
	}

	public void set_doll_hpr_time_src(int time) {
		_doll_hpr_time_src = time;
	}

	// DOLL 指定時間MP恢復
	private int _doll_mpr = 0;

	public int get_doll_mpr() {
		return _doll_mpr;
	}

	public void set_doll_mpr(int mpr) {
		_doll_mpr = mpr;
	}

	private int _doll_mpr_time = 0;// 計算用時間(秒)

	public int get_doll_mpr_time() {
		return _doll_mpr_time;
	}

	public void set_doll_mpr_time(int time) {
		_doll_mpr_time = time;
	}

	private int _doll_mpr_time_src = 0;// 恢復時間(秒)

	public int get_doll_mpr_time_src() {
		return _doll_mpr_time_src;
	}

	public void set_doll_mpr_time_src(int time) {
		_doll_mpr_time_src = time;
	}

	// DOLL 指定時間給予物品
	private int[] _doll_get = new int[2];

	public int[] get_doll_get() {
		return _doll_get;
	}

	public void set_doll_get(int itemid, int count) {
		_doll_get[0] = itemid;
		_doll_get[1] = count;
	}

	private int _doll_get_time = 0;// 計算用時間(秒)

	public int get_doll_get_time() {
		return _doll_get_time;
	}

	public void set_doll_get_time(int time) {
		_doll_get_time = time;
	}

	private int _doll_get_time_src = 0;// 給予時間(秒)

	public int get_doll_get_time_src() {
		return _doll_get_time_src;
	}

	public void set_doll_get_time_src(int time) {
		_doll_get_time_src = time;
	}
}
