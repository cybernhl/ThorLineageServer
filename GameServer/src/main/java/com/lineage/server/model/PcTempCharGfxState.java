package com.lineage.server.model;

import java.io.Serializable;

/**
 * 死亡時外型零件（實體拆解第六十輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_tempCharGfxAtDead（死亡時外型代號，初始 0，
 * 原值存取無夾取；L1PcInstance 的 setTempCharGfxAtDead 為
 * private，轉呼叫後仍 private，外部介面不變）。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcTempCharGfxState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _tempCharGfxAtDead;

	public int getTempCharGfxAtDead() {
		return this._tempCharGfxAtDead;
	}

	public void setTempCharGfxAtDead(final int i) {
		this._tempCharGfxAtDead = i;
	}
}
