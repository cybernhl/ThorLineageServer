package com.lineage.server.model;

import java.io.Serializable;

/**
 * NPC AI 旗標零件（實體拆解第七十八輪自 L1NpcInstance 抽出）。
 * 欄位原樣搬移：_aiRunning/_actived/_firstAttack/
 * _deathProcessing 旗標與 _sleep_time（AI 停止時間 ms，
 * 不驗範圍），皆原值存取。每 Npc 一份。舊方法一對一同名
 * 轉呼叫（protected/public 可見性留呼叫端不變），外部
 * 介面零改動；不進 DB。implements Serializable 以不破壞
 * 序列化鏈。
 */
public final class NpcAiState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean _aiRunning = false;

	private boolean _actived = false;

	private boolean _firstAttack = false;

	private int _sleep_time;

	private boolean _deathProcessing = false;

	public void setAiRunning(final boolean aiRunning) {
		this._aiRunning = aiRunning;
	}

	public boolean isAiRunning() {
		return this._aiRunning;
	}

	public void setActived(final boolean actived) {
		this._actived = actived;
	}

	public boolean isActived() {
		return this._actived;
	}

	public void setFirstAttack(final boolean firstAttack) {
		this._firstAttack = firstAttack;
	}

	public boolean isFirstAttack() {
		return this._firstAttack;
	}

	public void setSleepTime(final int sleep_time) {
		this._sleep_time = sleep_time;
	}

	public int getSleepTime() {
		return this._sleep_time;
	}

	public void setDeathProcessing(final boolean deathProcessing) {
		this._deathProcessing = deathProcessing;
	}

	public boolean isDeathProcessing() {
		return this._deathProcessing;
	}
}
