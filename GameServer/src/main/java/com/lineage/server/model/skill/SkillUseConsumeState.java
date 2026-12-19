package com.lineage.server.model.skill;

/**
 * 技能消耗零件（實體拆解第八十七輪自 L1SkillUse 抽出）。
 * 欄位原樣搬移：_mpConsume/_hpConsume（初始 0，原值存取
 * 無夾取；施放前 INT 減免、>>1 減半、Math.max(…,1) 下限
 * 等計算全留呼叫端，零件只提供 get/set 與 addMpConsume
 * 供原 -- / -= 寫法轉呼叫）。每 L1SkillUse 一份。舊內部
 * 直接存取改走零件 accessor，外部介面零改動；不進 DB。
 */
public final class SkillUseConsumeState {

	private int _mpConsume = 0;

	private int _hpConsume = 0;

	public int getMpConsume() {
		return this._mpConsume;
	}

	public void setMpConsume(final int mpConsume) {
		this._mpConsume = mpConsume;
	}

	public void addMpConsume(final int delta) {
		this._mpConsume += delta;
	}

	public int getHpConsume() {
		return this._hpConsume;
	}

	public void setHpConsume(final int hpConsume) {
		this._hpConsume = hpConsume;
	}
}
