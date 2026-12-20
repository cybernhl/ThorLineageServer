package com.lineage.server.model.skill;

/**
 * 技能傷害值零件（實體拆解第一百零八輪自 L1SkillUse 抽出，
 * 參照組分小步：先抽 _dmg，_skill/_skillId/_user/_player
 * 等大參照組留後續）。原值存取無夾取；倍增/減半/取負
 * 逐字保留原運算（<<1、>>1、*=-1，含負數右移怪癖）。
 * 每施放一份，內部存取轉呼叫，外部介面零改動。
 */
public final class SkillUseDamageState {

	private int _dmg = 0;

	public int getDmg() {
		return this._dmg;
	}

	public void setDmg(final int dmg) {
		this._dmg = dmg;
	}

	public void doubleDmg() {
		this._dmg = (this._dmg << 1);
	}

	public void halveDmg() {
		this._dmg = (this._dmg >> 1);
	}

	public void negateDmg() {
		this._dmg *= -1;
	}
}
