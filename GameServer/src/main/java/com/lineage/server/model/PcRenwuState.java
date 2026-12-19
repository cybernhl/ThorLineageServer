package com.lineage.server.model;

import java.io.Serializable;

/**
 * 任務計數狀態零件（實體拆解第二十三輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_renwu1.._renwu5（任務1..5，初始 0、原值存取
 * 無夾取）。怪癖原樣保留：L1PcInstance 只有 getrenwu5、
 * 沒有 setrenwu5（全 repo 無呼叫者），零件同樣不提供 setter，
 * _renwu5 恆為 0；其餘四欄 get/set 一對一同名轉呼叫。
 * 外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcRenwuState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _renwu1;

	public int getrenwu1() {
		return this._renwu1;
	}

	public void setrenwu1(final int time) {
		this._renwu1 = time;
	}

	private int _renwu2;

	public int getrenwu2() {
		return this._renwu2;
	}

	public void setrenwu2(final int time) {
		this._renwu2 = time;
	}

	private int _renwu3;

	public int getrenwu3() {
		return this._renwu3;
	}

	public void setrenwu3(final int time) {
		this._renwu3 = time;
	}

	private int _renwu4;

	public int getrenwu4() {
		return this._renwu4;
	}

	public void setrenwu4(final int time) {
		this._renwu4 = time;
	}

	private int _renwu5;

	public int getrenwu5() {
		return this._renwu5;
	}
}
