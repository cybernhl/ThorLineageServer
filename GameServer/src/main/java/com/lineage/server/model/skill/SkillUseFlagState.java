package com.lineage.server.model.skill;

/**
 * 技能施放旗標零件（實體拆解第八十一輪自 L1SkillUse 抽出）。
 * 欄位原樣搬移：_bookmarkId、_checkedUseSkill、_leverage
 * （初始 10，1/10 倍）、_isFreeze（初始 false）、
 * _isCounterMagic（初始 true）、_isGlanceCheckFail，皆原值
 * 存取無夾取。每 L1SkillUse 一份。舊方法與內部直接存取
 * 改走零件 accessor，外部介面零改動；不進 DB。
 */
public final class SkillUseFlagState {

	private int _bookmarkId = 0;

	private boolean _checkedUseSkill = false;

	private int _leverage = 10;

	private boolean _isFreeze = false;

	private boolean _isCounterMagic = true;

	private boolean _isGlanceCheckFail = false;

	public int getBookmarkId() {
		return this._bookmarkId;
	}

	public void setBookmarkId(final int bookmarkId) {
		this._bookmarkId = bookmarkId;
	}

	public boolean isCheckedUseSkill() {
		return this._checkedUseSkill;
	}

	public void setCheckedUseSkill(final boolean flg) {
		this._checkedUseSkill = flg;
	}

	public int getLeverage() {
		return this._leverage;
	}

	public void setLeverage(final int i) {
		this._leverage = i;
	}

	public boolean isFreeze() {
		return this._isFreeze;
	}

	public void setFreeze(final boolean freeze) {
		this._isFreeze = freeze;
	}

	public boolean isCounterMagic() {
		return this._isCounterMagic;
	}

	public void setCounterMagic(final boolean counterMagic) {
		this._isCounterMagic = counterMagic;
	}

	public boolean isGlanceCheckFail() {
		return this._isGlanceCheckFail;
	}

	public void setGlanceCheckFail(final boolean glanceCheckFail) {
		this._isGlanceCheckFail = glanceCheckFail;
	}
}
