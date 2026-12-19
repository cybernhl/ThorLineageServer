package com.lineage.server.model.skill;

/**
 * 技能時間零件（實體拆解第八十八輪自 L1SkillUse 抽出）。
 * 欄位原樣搬移：_getBuffDuration/_shockStunDuration/
 * _getBuffIconDuration/_skillTime（初始 0，原值存取無
 * 夾取）。既有怪癖保留：_shockStunDuration 在 L1SkillUse
 * 內從未被賦值（恆 0），SHOCK_STUN 路徑把 buff 時間覆寫
 * 為該值（即 0）的寫法留呼叫端逐字不變，本輪不修正；
 * _skillTime==0 取技能表時間、否則 _skillTime*1000 與
 * 圖示時間判定亦留呼叫端。每 L1SkillUse 一份。舊內部
 * 直接存取改走零件 accessor，外部介面零改動；不進 DB。
 */
public final class SkillUseDurationState {

	private int _getBuffDuration;

	private int _shockStunDuration;

	private int _getBuffIconDuration;

	private int _skillTime = 0;

	public int getBuffDuration() {
		return this._getBuffDuration;
	}

	public void setBuffDuration(final int buffDuration) {
		this._getBuffDuration = buffDuration;
	}

	public int getShockStunDuration() {
		return this._shockStunDuration;
	}

	public void setShockStunDuration(final int shockStunDuration) {
		this._shockStunDuration = shockStunDuration;
	}

	public int getBuffIconDuration() {
		return this._getBuffIconDuration;
	}

	public void setBuffIconDuration(final int buffIconDuration) {
		this._getBuffIconDuration = buffIconDuration;
	}

	public int getSkillTime() {
		return this._skillTime;
	}

	public void setSkillTime(final int skillTime) {
		this._skillTime = skillTime;
	}
}
