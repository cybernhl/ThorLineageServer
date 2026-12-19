package com.lineage.server.model;

import java.io.Serializable;

/**
 * 物品耐久/次數零件（實體拆解第九十五輪自 L1ItemInstance 抽出）。
 * 欄位原樣搬移：_durability/_chargeCount/_remainingTime
 * （初始 0）。setDurability 夾 0..127 逐字保留；
 * chargeCount/remainingTime 原值無夾取、負值照存。
 * LastStatus 快照的 public 同名欄位不動。每 Item 一份。
 * 舊方法一對一轉呼叫，外部介面零改動；不進 DB。
 * implements Serializable 以不破壞序列化鏈。
 */
public final class ItemDurabilityChargeState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _durability;

	private int _chargeCount;

	private int _remainingTime;

	public int getDurability() {
		return this._durability;
	}

	public void setDurability(int i) {
		if (i < 0) {
			i = 0;
		}

		if (i > 127) {
			i = 127;
		}
		this._durability = i;
	}

	public int getChargeCount() {
		return this._chargeCount;
	}

	public void setChargeCount(final int i) {
		this._chargeCount = i;
	}

	public int getRemainingTime() {
		return this._remainingTime;
	}

	public void setRemainingTime(final int i) {
		this._remainingTime = i;
	}
}
