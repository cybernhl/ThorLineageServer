package com.lineage.server.model;

import java.io.Serializable;

/**
 * 元件參照零件（實體拆解第六十九輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_quest、_action、_actionPet、_actionSummon、
 * _equipSlot，皆由 L1PcInstance 建構子以 this 建立後經 setter
 * 注入（建立時機與順序不變），參照原值存取不複製。
 * 型別未 implements Serializable 與原欄位相同，原樣保留
 * 不加 transient。舊 getter 一對一同名轉呼叫，外部介面
 * 零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcComponentRefState implements Serializable {

	private static final long serialVersionUID = 1L;

	private L1PcQuest _quest;

	private L1ActionPc _action;

	private L1ActionPet _actionPet;

	private L1ActionSummon _actionSummon;

	private L1EquipmentSlot _equipSlot;

	public L1PcQuest getQuest() {
		return this._quest;
	}

	public void setQuest(final L1PcQuest quest) {
		this._quest = quest;
	}

	public L1ActionPc getAction() {
		return this._action;
	}

	public void setAction(final L1ActionPc action) {
		this._action = action;
	}

	public L1ActionPet getActionPet() {
		return this._actionPet;
	}

	public void setActionPet(final L1ActionPet actionPet) {
		this._actionPet = actionPet;
	}

	public L1ActionSummon getActionSummon() {
		return this._actionSummon;
	}

	public void setActionSummon(final L1ActionSummon actionSummon) {
		this._actionSummon = actionSummon;
	}

	public L1EquipmentSlot getEquipSlot() {
		return this._equipSlot;
	}

	public void setEquipSlot(final L1EquipmentSlot equipSlot) {
		this._equipSlot = equipSlot;
	}
}
