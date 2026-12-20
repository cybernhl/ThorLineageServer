package com.lineage.server.model;

import java.io.Serializable;

/**
 * 物品裝備計時參照零件（實體拆解第一百三十八輪自
 * L1ItemInstance 抽出）：裝備計時器 _equipmentTimer，
 * 初始 null、參照原值不複製。排程/cancel 副作用與
 * stop 時計時器為 null 直接 cancel 的 NPE 行為留
 * 呼叫端。非 Serializable 型別不加 transient、比照
 * 原欄位原樣保留。每物品一份，外部介面零改動。
 */
public final class ItemEquipmentTimerRefState implements Serializable {

	private static final long serialVersionUID = 1L;

	private L1EquipmentTimer _equipmentTimer;

	public L1EquipmentTimer getEquipmentTimer() {
		return this._equipmentTimer;
	}

	public void setEquipmentTimer(final L1EquipmentTimer equipmentTimer) {
		this._equipmentTimer = equipmentTimer;
	}
}
