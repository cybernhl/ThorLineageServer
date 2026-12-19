package com.lineage.server.model;

import java.io.Serializable;

/**
 * 釣魚/料理狀態零件（實體拆解第二十二輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_isFishing（初始 false）、_fishX/_fishY（初始 -1）、
 * _cookingId（料理）、_dessertId（甜點，緊鄰料理欄位一併抽出），
 * 皆初始 0 且原值存取無夾取。setFishing 一次寫入旗標與座標，
 * 即使 flag=false 座標也照寫（不歸 -1）的既有行為原樣保留；
 * 釣魚封包副作用留 L1PcInstance。
 * 舊方法轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcFishingCookingState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean _isFishing = false;// 釣魚狀態

	public boolean isFishing() {
		return this._isFishing;
	}

	private int _fishX = -1;

	public int get_fishX() {
		return _fishX;
	}

	private int _fishY = -1;

	public int get_fishY() {
		return _fishY;
	}

	public void setFishing(final boolean flag, int fishX, int fishY) {
		this._isFishing = flag;
		_fishX = fishX;
		_fishY = fishY;
	}

	private int _cookingId = 0;

	public int getCookingId() {
		return this._cookingId;
	}

	public void setCookingId(final int i) {
		this._cookingId = i;
	}

	private int _dessertId = 0;

	public int getDessertId() {
		return this._dessertId;
	}

	public void setDessertId(final int i) {
		this._dessertId = i;
	}
}
