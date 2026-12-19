package com.lineage.server.model.skill;

/**
 * 技能目標座標零件（實體拆解第九十六輪自 L1SkillUse 抽出；
 * 參照組 _user/_player/_npc/_target/_targetNpc 共約 247 處
 * 內部存取，本輪先抽邊界清楚的目標座標組，參照組留後續）。
 * 欄位原樣搬移：_targetID/_targetX/_targetY（初始 0，
 * 原值存取無夾取；none 目標時改寫為施放者自身 id/座標的
 * 流程留呼叫端）。每 L1SkillUse 一份。內部存取轉呼叫，
 * 外部介面零改動；不進 DB。
 */
public final class SkillUseTargetCoordState {

	private int _targetID;

	private int _targetX = 0;

	private int _targetY = 0;

	public int getTargetID() {
		return this._targetID;
	}

	public void setTargetID(final int targetID) {
		this._targetID = targetID;
	}

	public int getTargetX() {
		return this._targetX;
	}

	public void setTargetX(final int targetX) {
		this._targetX = targetX;
	}

	public int getTargetY() {
		return this._targetY;
	}

	public void setTargetY(final int targetY) {
		this._targetY = targetY;
	}
}
