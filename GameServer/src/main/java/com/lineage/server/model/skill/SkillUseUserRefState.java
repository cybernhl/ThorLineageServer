package com.lineage.server.model.skill;

import com.lineage.server.model.L1Character;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * 技能施放者參照零件（實體拆解第一百二十四輪自
 * L1SkillUse 抽出，參照組小步：_user/_player）。
 * 初始 null、參照原值不複製；連動留呼叫端——施放者
 * 為 PC 時 _user 與 _player 同一實例、為 NPC 時
 * _user 與 _npc 同一實例且 _player 維持 null（零件
 * 不強制同步，setUser/setPlayer 互不連動）。每施放
 * 一份，外部介面零改動。
 */
public final class SkillUseUserRefState {

	private L1Character _user = null;

	private L1PcInstance _player = null;

	public L1Character getUser() {
		return this._user;
	}

	public void setUser(final L1Character user) {
		this._user = user;
	}

	public L1PcInstance getPlayer() {
		return this._player;
	}

	public void setPlayer(final L1PcInstance player) {
		this._player = player;
	}
}
