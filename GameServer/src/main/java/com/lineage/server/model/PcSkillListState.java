package com.lineage.server.model;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * 可用技能編號列表零件（實體拆解第六十七輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_skillList（ArrayList<Integer>，初始空清單）。
 * setSkillMastery 已存在不重複加入、removeSkillMastery 不存在
 * 不動作的既有判定逐字保留；死亡掉技能的隨機挑選/封包/DB
 * 刪除留呼叫端，零件提供 size/get/removeSkillId。
 * getSkillList 回傳清單本體（stopEtcMonitor 的 ListMapUtil.clear
 * 路徑不變）。舊方法一對一同名轉呼叫，外部介面零改動；
 * 不進 DB、無同步。implements Serializable 以不破壞序列化鏈。
 */
public final class PcSkillListState implements Serializable {

	private static final long serialVersionUID = 1L;

	private ArrayList<Integer> _skillList = new ArrayList<Integer>();

	public void setSkillMastery(final int skillid) {
		if (!this._skillList.contains(new Integer(skillid))) {
			this._skillList.add(new Integer(skillid));
		}
	}

	public void removeSkillMastery(final int skillid) {
		if (this._skillList.contains(new Integer(skillid))) {
			this._skillList.remove(new Integer(skillid));
		}
	}

	public boolean isSkillMastery(final int skillid) {
		return this._skillList.contains(new Integer(skillid));
	}

	public void clearSkillMastery() {
		this._skillList.clear();
	}

	public int size() {
		return this._skillList.size();
	}

	public Integer get(final int index) {
		return this._skillList.get(index);
	}

	public boolean removeSkillId(final Integer skillid) {
		return this._skillList.remove(skillid);
	}

	public ArrayList<Integer> getSkillList() {
		return this._skillList;
	}
}
