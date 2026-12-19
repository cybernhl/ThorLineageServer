package com.lineage.server.model.skill;

/**
 * 技能施放類型零件（實體拆解第九十七輪自 L1SkillUse 抽出）。
 * 欄位原樣搬移：_type/_isPK/_itemobjid/_calcType
 * （初始 0/false/0/0，原值存取無夾取；_calcType 的
 * PC_PC/PC_NPC/NPC_PC/NPC_NPC 常數與判定留呼叫端，
 * _isPK 只在 checkUseSkill 設 true 不重置的既有寫法不變）。
 * 每 L1SkillUse 一份。內部存取轉呼叫，外部介面零改動；
 * 不進 DB。
 */
public final class SkillUseTypeState {

	private int _type = 0;

	private boolean _isPK = false;

	private int _itemobjid = 0;

	private int _calcType;

	public int getType() {
		return this._type;
	}

	public void setType(final int type) {
		this._type = type;
	}

	public boolean isPK() {
		return this._isPK;
	}

	public void setPK(final boolean isPK) {
		this._isPK = isPK;
	}

	public int getItemObjId() {
		return this._itemobjid;
	}

	public void setItemObjId(final int itemobjid) {
		this._itemobjid = itemobjid;
	}

	public int getCalcType() {
		return this._calcType;
	}

	public void setCalcType(final int calcType) {
		this._calcType = calcType;
	}
}
