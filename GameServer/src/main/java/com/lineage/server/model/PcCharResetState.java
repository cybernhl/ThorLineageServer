package com.lineage.server.model;

import java.io.Serializable;

/**
 * 人物重設/控制選單零件（實體拆解第五十二輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_isInCharReset（執行人物重設狀態，初始 false）、
 * _tempLevel/_tempMaxLevel（人物重置等級暫存最低/最高，初始皆 1，
 * 原值存取無夾取、不驗 min<=max）、_isSummonMonster/_isShapeChange
 * （是否展開召喚/變身控制選單，初始 false）。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcCharResetState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean _isInCharReset = false;

	public boolean isInCharReset() {
		return this._isInCharReset;
	}

	public void setInCharReset(final boolean flag) {
		this._isInCharReset = flag;
	}

	private int _tempLevel = 1;

	public int getTempLevel() {
		return this._tempLevel;
	}

	public void setTempLevel(final int i) {
		this._tempLevel = i;
	}

	private int _tempMaxLevel = 1;

	public int getTempMaxLevel() {
		return this._tempMaxLevel;
	}

	public void setTempMaxLevel(final int i) {
		this._tempMaxLevel = i;
	}

	private boolean _isSummonMonster = false;

	public void setSummonMonster(final boolean SummonMonster) {
		this._isSummonMonster = SummonMonster;
	}

	public boolean isSummonMonster() {
		return this._isSummonMonster;
	}

	private boolean _isShapeChange = false;

	public void setShapeChange(final boolean isShapeChange) {
		this._isShapeChange = isShapeChange;
	}

	public boolean isShapeChange() {
		return this._isShapeChange;
	}
}
