package com.lineage.server.model;

import java.io.Serializable;

/**
 * 限制時間地圖計時零件（實體拆解第二十五輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_rocksPrisonActive（時間地圖狀態，初始 false，
 * 全 repo 無存取者——死欄位照搬不刪）、_rocksPrisonTime（奇岩地監
 * 時間，秒）、_rocksPrisonTime2（限制時間地圖2）、
 * _rocksPrisonTime3（限制時間地圖3），皆初始 0、原值存取無夾取。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcRocksPrisonState implements Serializable {

	private static final long serialVersionUID = 1L;

	/** 时间地图状态 */
	private boolean _rocksPrisonActive;

	public boolean isRocksPrisonActive() {
		return this._rocksPrisonActive;
	}

	public void setRocksPrisonActive(final boolean active) {
		this._rocksPrisonActive = active;
	}

	/** 奇岩地监时间(秒). */
	private int _rocksPrisonTime = 0;

	public int getRocksPrisonTime() {
		return this._rocksPrisonTime;
	}

	public void setRocksPrisonTime(final int time) {
		this._rocksPrisonTime = time;
	}

	/** 限制时间地图2 */
	private int _rocksPrisonTime2 = 0;

	public int getRocksPrisonTime2() {
		return this._rocksPrisonTime2;
	}

	public void setRocksPrisonTime2(final int time) {
		this._rocksPrisonTime2 = time;
	}

	private int _rocksPrisonTime3 = 0;

	public int getRocksPrisonTime3() {
		return this._rocksPrisonTime3;
	}

	public void setRocksPrisonTime3(final int time) {
		this._rocksPrisonTime3 = time;
	}
}
