package com.lineage.server.model;

import java.io.Serializable;

import com.lineage.server.model.Instance.L1EffectInstance;

/**
 * 目標/墓碑參照零件（實體拆解第七十輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_target（目前攻擊對象，初始 null）、
 * _tomb（墓碑），參照原值存取不複製。AI 目標判定邏輯留
 * 呼叫端，內部直接存取改走 getNowTarget/setNowTarget。
 * 型別未 implements Serializable 與原欄位相同，原樣保留
 * 不加 transient。舊方法一對一同名轉呼叫，外部介面零改動；
 * 不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcTargetRefState implements Serializable {

	private static final long serialVersionUID = 1L;

	private L1Character _target = null;

	private L1EffectInstance _tomb;

	public void setNowTarget(final L1Character target) {
		this._target = target;
	}

	public L1Character getNowTarget() {
		return this._target;
	}

	public void set_tomb(L1EffectInstance tomb) {
		_tomb = tomb;
	}

	public L1EffectInstance get_tomb() {
		return _tomb;
	}
}
