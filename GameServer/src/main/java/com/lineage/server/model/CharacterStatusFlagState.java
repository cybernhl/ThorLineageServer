package com.lineage.server.model;

import java.io.Serializable;

import com.lineage.server.model.poison.L1Poison;

/**
 * 角色狀態旗標零件（實體拆解第一百輪自 L1Character 抽出）。
 * 欄位原樣搬移：_poison/_sleeped/_paralyzed/_isSkillDelay/
 * _gongji（初始 null/false/false/false/0，原值存取；
 * curePoison 的 null 判定與 cure() 副作用、isParalyzedX
 * 的技能效果判定留呼叫端）。package-private _paralysis
 * 屬同 package 介面面，跳過不抽。每 Character 一份。
 * 舊方法一對一轉呼叫，外部介面零改動；不進 DB。
 * implements Serializable 以不破壞序列化鏈。
 */
public final class CharacterStatusFlagState implements Serializable {

	private static final long serialVersionUID = 1L;

	private L1Poison _poison = null;

	private boolean _sleeped;

	private boolean _paralyzed;

	private boolean _isSkillDelay = false;

	private int _gongji = 0;

	public L1Poison getPoison() {
		return this._poison;
	}

	public void setPoison(final L1Poison poison) {
		this._poison = poison;
	}

	public boolean isSleeped() {
		return this._sleeped;
	}

	public void setSleeped(final boolean sleeped) {
		this._sleeped = sleeped;
	}

	public boolean isParalyzed() {
		return this._paralyzed;
	}

	public void setParalyzed(final boolean paralyzed) {
		this._paralyzed = paralyzed;
	}

	public boolean isSkillDelay() {
		return this._isSkillDelay;
	}

	public void setSkillDelay(final boolean flag) {
		this._isSkillDelay = flag;
	}

	public int getGongji() {
		return this._gongji;
	}

	public void setGongji(final int i) {
		this._gongji = i;
	}
}
