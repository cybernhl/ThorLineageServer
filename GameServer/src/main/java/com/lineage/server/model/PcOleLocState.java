package com.lineage.server.model;

import java.io.Serializable;

/**
 * 移動前座標暫存零件（實體拆解第四十九輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_oleLocX、_oleLocY，初始皆 0，
 * 原值存取無夾取（負座標不驗證）；方法名 Ole 拼字原樣保留。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcOleLocState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _oleLocX;

	public void setOleLocX(final int oleLocx) {
		this._oleLocX = oleLocx;
	}

	public int getOleLocX() {
		return this._oleLocX;
	}

	private int _oleLocY;

	public void setOleLocY(final int oleLocy) {
		this._oleLocY = oleLocy;
	}

	public int getOleLocY() {
		return this._oleLocY;
	}
}
