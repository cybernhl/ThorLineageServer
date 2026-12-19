package com.lineage.server.model;

import java.io.Serializable;

/**
 * NPC 速度/拾取/寵物成本零件（實體拆解第七十九輪自
 * L1NpcInstance 抽出）。欄位原樣搬移：_passispeed（移動
 * 速度）、_atkspeed（攻擊速度）、_pickupItem、_petcost，
 * 皆原值存取無夾取。每 Npc 一份。舊方法一對一同名轉呼叫，
 * 外部介面零改動；不進 DB。implements Serializable 以不
 * 破壞序列化鏈。
 */
public final class NpcSpeedState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _passispeed;

	private int _atkspeed;

	private boolean _pickupItem;

	private int _petcost;

	public int getPassispeed() {
		return this._passispeed;
	}

	public void setPassispeed(final int i) {
		this._passispeed = i;
	}

	public int getAtkspeed() {
		return this._atkspeed;
	}

	public void setAtkspeed(final int i) {
		this._atkspeed = i;
	}

	public boolean isPickupItem() {
		return this._pickupItem;
	}

	public void setPickupItem(final boolean flag) {
		this._pickupItem = flag;
	}

	public void setPetcost(final int i) {
		this._petcost = i;
	}

	public int getPetcost() {
		return this._petcost;
	}
}
