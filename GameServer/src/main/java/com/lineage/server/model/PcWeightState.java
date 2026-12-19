package com.lineage.server.model;

import java.io.Serializable;

/**
 * 負重狀態零件（實體拆解第十二輪自 L1PcInstance 抽出，第三個狀態零件）。
 * 四個欄位原樣搬移：_weightUP 為比例（初始 1.0，add 以 i/100 累加）、
 * _weightReduction 減重、original Str/Con 減重（由 L1PcInstance 的
 * resetOriginal*WeightReduction 依 L1PcOriginal 計算後 set 回本零件）。
 * 舊方法轉呼叫，外部讀寫者（L1EquipmentSlot/Doll_Weight/技能等 add、
 * getMaxWeight 讀）零改動；不進 DB、無同步，語意與抽取前相同。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcWeightState implements Serializable {

	private static final long serialVersionUID = 1L;

	private double _weightUP = 1.0D;// 負重提高%

	public double get_weightUP() {
		return _weightUP;
	}

	public void add_weightUP(final int i) {
		_weightUP += (i / 100D);
	}

	private int _weightReduction = 0;// 減重

	public int getWeightReduction() {
		return this._weightReduction;
	}

	public void addWeightReduction(final int i) {
		this._weightReduction += i;
	}

	private int _originalStrWeightReduction = 0; // original STR 重量輕減

	public int getOriginalStrWeightReduction() {
		return this._originalStrWeightReduction;
	}

	public void setOriginalStrWeightReduction(final int i) {
		this._originalStrWeightReduction = i;
	}

	private int _originalConWeightReduction = 0; // original CON 重量輕減

	public int getOriginalConWeightReduction() {
		return this._originalConWeightReduction;
	}

	public void setOriginalConWeightReduction(final int i) {
		this._originalConWeightReduction = i;
	}
}
