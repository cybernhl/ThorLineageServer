package com.lineage.server.model;

import java.io.Serializable;

/**
 * 卡片/死亡不掉落限制狀態零件（實體拆解第四十輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_CardUseCount（特殊卡片限量張數）、
 * _ExpNotLose（死亡經驗值不掉落-不儲存）、
 * _ItemNotLose（死亡物品不掉落-不儲存），初始皆 0，
 * 原值存取無夾取；限量/掉落判定留呼叫端。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcCardLimitState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _CardUseCount = 0;

	public int getCardUseCount() {
		return _CardUseCount;
	}

	public void setCardUseCount(int i) {
		_CardUseCount = i;
	}

	private int _ExpNotLose = 0;

	public int getExpNotLose() {
		return _ExpNotLose;
	}

	public void setExpNotLose(int i) {
		_ExpNotLose = i;
	}

	private int _ItemNotLose = 0;

	public int getItemNotLose() {
		return _ItemNotLose;
	}

	public void setItemNotLose(int i) {
		_ItemNotLose = i;
	}
}
