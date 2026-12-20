package com.lineage.server.model.skill;

import com.lineage.server.templates.L1Skills;

/**
 * 技能模板參照零件（實體拆解第一百一十九輪自 L1SkillUse
 * 抽出，參照組分小步：_skill/_skillId，_user/_player/
 * _target 留後續）。初始 null/0、原值存取無夾取；
 * SkillsTable 查表與查無技能 return false 留呼叫端，
 * skill 與 skillId 不保證同步的原行為不修正。每施放
 * 一份，外部介面零改動。
 */
public final class SkillUseSkillRefState {

	private L1Skills _skill;

	private int _skillId;

	public L1Skills getSkill() {
		return this._skill;
	}

	public void setSkill(final L1Skills skill) {
		this._skill = skill;
	}

	public int getSkillId() {
		return this._skillId;
	}

	public void setSkillId(final int skillId) {
		this._skillId = skillId;
	}
}
