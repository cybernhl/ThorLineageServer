package com.lineage.server.model;

import java.io.Serializable;

/**
 * 正義/邪惡守護旗標零件（實體拆解第二十四輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_jl1.._jl3（正義的守護 Lv.1..3）、
 * _el1.._el3（邪惡的守護 Lv.1..3），初始皆 false。
 * lawfulUpdate/overUpdate/guardianEncounter 的封包副作用留
 * L1PcInstance，零件只提供旗標存取與兩個判定：
 * guardianIndex() 逐字搬 guardianEncounter 的優先序
 * （jl1>jl2>jl3>el1>el2>el3，皆無回 -1）；
 * clearFirstActive() 逐字搬 overUpdate 的 else-if 鏈語意：
 * 只清第一個為 true 的旗標並回傳其 index（同上編號），
 * 皆 false 回 -1——多旗標同時 true 時一次只清一個的
 * 既有行為原樣保留。舊方法轉呼叫，外部介面零改動；
 * 不進 DB、無同步。implements Serializable 以不破壞
 * L1Object 的序列化鏈。
 */
public final class PcGuardianState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean _jl1 = false;// 正義的守護 Lv.1
	private boolean _jl2 = false;// 正義的守護 Lv.2
	private boolean _jl3 = false;// 正義的守護 Lv.3
	private boolean _el1 = false;// 邪惡的守護 Lv.1
	private boolean _el2 = false;// 邪惡的守護 Lv.2
	private boolean _el3 = false;// 邪惡的守護 Lv.3

	public boolean isJl1() {
		return this._jl1;
	}

	public void setJl1(final boolean flag) {
		this._jl1 = flag;
	}

	public boolean isJl2() {
		return this._jl2;
	}

	public void setJl2(final boolean flag) {
		this._jl2 = flag;
	}

	public boolean isJl3() {
		return this._jl3;
	}

	public void setJl3(final boolean flag) {
		this._jl3 = flag;
	}

	public boolean isEl1() {
		return this._el1;
	}

	public void setEl1(final boolean flag) {
		this._el1 = flag;
	}

	public boolean isEl2() {
		return this._el2;
	}

	public void setEl2(final boolean flag) {
		this._el2 = flag;
	}

	public boolean isEl3() {
		return this._el3;
	}

	public void setEl3(final boolean flag) {
		this._el3 = flag;
	}

	/** 原 guardianEncounter 判定逐字：jl1=0..el3=5，皆無 -1。 */
	public int guardianIndex() {
		if (_jl1) {
			return 0;
		} else if (_jl2) {
			return 1;
		} else if (_jl3) {
			return 2;
		} else if (_el1) {
			return 3;
		} else if (_el2) {
			return 4;
		} else if (_el3) {
			return 5;
		}
		return -1;
	}

	/**
	 * 原 overUpdate 的 else-if 鏈逐字：只清第一個 true 旗標，
	 * 回傳其 index（封包由呼叫端依 index 發送）；皆 false 回 -1。
	 */
	public int clearFirstActive() {
		if (_jl1) {
			_jl1 = false;
			return 0;
		} else if (_jl2) {
			_jl2 = false;
			return 1;
		} else if (_jl3) {
			_jl3 = false;
			return 2;
		} else if (_el1) {
			_el1 = false;
			return 3;
		} else if (_el2) {
			_el2 = false;
			return 4;
		} else if (_el3) {
			_el3 = false;
			return 5;
		}
		return -1;
	}
}
