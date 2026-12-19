package com.lineage.server.model;

import java.io.Serializable;

/**
 * 加速裝備/G-RES 有效零件（實體拆解第五十九輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_hasteItemEquipped（裝備有加速能力裝備數量，
 * 初始 0；只有 addHasteItemEquipped 累加、無 setter，
 * 累加原值無夾取可成負值）、_gresValid（G-RES 是否有效，
 * 初始 false；L1PcInstance 的 setGresValid 為 private，
 * 轉呼叫後仍 private，外部介面不變）。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcHasteGresState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _hasteItemEquipped = 0;

	public int getHasteItemEquipped() {
		return this._hasteItemEquipped;
	}

	public void addHasteItemEquipped(final int i) {
		this._hasteItemEquipped += i;
	}

	private boolean _gresValid;

	public void setGresValid(final boolean valid) {
		this._gresValid = valid;
	}

	public boolean isGresValid() {
		return this._gresValid;
	}
}
