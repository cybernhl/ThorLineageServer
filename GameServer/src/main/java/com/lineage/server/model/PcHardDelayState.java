package com.lineage.server.model;

import java.io.Serializable;

/**
 * 動作延時旗標狀態零件（實體拆解第三十八輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_isHardDelay（動作延遲）、_isskillHardDelay
 * （技能動作延遲）、_firstAttack（首攻旗標，舊存取為 protected），
 * 初始皆 false 原值存取；setskillHardDelay(true) 觸發
 * skillHardDelay.onHardUse(this) 的副作用留 L1PcInstance 舊方法。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcHardDelayState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean _isHardDelay = false;

	public void setHardDelay(final boolean flag) {
		_isHardDelay = flag;
	}

	public boolean isHardDelay() {
		return _isHardDelay;
	}

	private boolean _isskillHardDelay = false;

	public void setskillHardDelay(final boolean flag) {
		_isskillHardDelay = flag;
	}

	public boolean isskillHardDelay() {
		return _isskillHardDelay;
	}

	private boolean _firstAttack = false;

	public void setFirstAttack(final boolean firstAttack) {
		this._firstAttack = firstAttack;
	}

	public boolean isFirstAttack() {
		return this._firstAttack;
	}
}
