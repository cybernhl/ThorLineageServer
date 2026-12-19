package com.lineage.server.model;

import java.io.Serializable;

/**
 * 物品鑲嵌/能力零件（實體拆解第八十九輪自 L1ItemInstance 抽出）。
 * 欄位原樣搬移：attach_index/specialStat/gem_hole/
 * gem_hole_index/can_ability_type/ability_pos_1..3（初始 0，
 * 原值存取無夾取）。setAttachIndex 查 CustomAttachStatTable
 * 並 setAttachStat 的副作用、custom_attach_stat 參照與
 * specialStat>0 的加成計算留呼叫端。
 * 每 Item 一份。舊方法一對一轉呼叫，外部介面零改動；
 * 不進 DB。implements Serializable 以不破壞序列化鏈。
 */
public final class ItemAttachState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int attach_index = 0;

	private int specialStat = 0;

	private int gem_hole = 0;

	private int gem_hole_index = 0;

	private int can_ability_type = 0;

	private int ability_pos_1 = 0;

	private int ability_pos_2 = 0;

	private int ability_pos_3 = 0;

	public int getAttachIndex() {
		return this.attach_index;
	}

	public void setAttachIndex(final int v) {
		this.attach_index = v;
	}

	public int getSpecialStat() {
		return this.specialStat;
	}

	public void setSpecialStat(final int v) {
		this.specialStat = v;
	}

	public int getGemHole() {
		return this.gem_hole;
	}

	public void setGemHole(final int v) {
		this.gem_hole = v;
	}

	public int getGemHoleIndex() {
		return this.gem_hole_index;
	}

	public void setGemHoleIndex(final int v) {
		this.gem_hole_index = v;
	}

	public int getCanAbilityType() {
		return this.can_ability_type;
	}

	public void setCanAbilityType(final int v) {
		this.can_ability_type = v;
	}

	public int getAbilityPos1ID() {
		return this.ability_pos_1;
	}

	public void setAbilityPos1(final int v) {
		this.ability_pos_1 = v;
	}

	public int getAbilityPos2ID() {
		return this.ability_pos_2;
	}

	public void setAbilityPos2(final int v) {
		this.ability_pos_2 = v;
	}

	public int getAbilityPos3ID() {
		return this.ability_pos_3;
	}

	public void setAbilityPos3(final int v) {
		this.ability_pos_3 = v;
	}
}
