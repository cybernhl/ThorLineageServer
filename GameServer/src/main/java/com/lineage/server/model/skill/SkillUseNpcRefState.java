package com.lineage.server.model.skill;

import com.lineage.server.model.Instance.L1NpcInstance;

/**
 * 技能 NPC 參照零件（實體拆解第一百一十五輪自 L1SkillUse
 * 抽出，參照組分小步：先 _npc/_targetNpc，_skill/
 * _skillId/_user/_player/_target 留後續小步）。初始
 * null、參照原值不複製；施放者為 NPC 時 _user 與 _npc
 * 同一實例的連動留呼叫端。每施放一份，外部介面零改動。
 */
public final class SkillUseNpcRefState {

	private L1NpcInstance _npc = null;

	private L1NpcInstance _targetNpc = null;

	public L1NpcInstance getNpc() {
		return this._npc;
	}

	public void setNpc(final L1NpcInstance npc) {
		this._npc = npc;
	}

	public L1NpcInstance getTargetNpc() {
		return this._targetNpc;
	}

	public void setTargetNpc(final L1NpcInstance targetNpc) {
		this._targetNpc = targetNpc;
	}
}
