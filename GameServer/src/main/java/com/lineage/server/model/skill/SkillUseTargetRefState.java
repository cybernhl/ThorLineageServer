package com.lineage.server.model.skill;

import java.util.ArrayList;

import com.lineage.server.model.L1Character;

/**
 * 技能目標參照零件（實體拆解第一百二十五輪自
 * L1SkillUse 抽出，參照組小步：_target/_targetList）。
 * 初始皆 null（_targetList 由呼叫端在施放初始化時
 * 注入新 ArrayList，時機不變）、參照原值不複製、
 * 清單回傳本體供呼叫端增刪；目標入替（summon 換位）
 * 留呼叫端。每施放一份，外部介面零改動。
 */
public final class SkillUseTargetRefState {

	private L1Character _target = null;

	private ArrayList<TargetStatus> _targetList;

	public L1Character getTarget() {
		return this._target;
	}

	public void setTarget(final L1Character target) {
		this._target = target;
	}

	public ArrayList<TargetStatus> getTargetList() {
		return this._targetList;
	}

	public void setTargetList(
			final ArrayList<TargetStatus> targetList) {
		this._targetList = targetList;
	}
}
