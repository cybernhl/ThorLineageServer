package com.lineage.server.model;

import java.io.Serializable;

/**
 * NPC 顯示/行動狀態零件（實體拆解第一百零六輪自
 * L1NpcInstance 抽出）。欄位原樣搬移：_lightSize/
 * _weaponBreaked/_hiddenStatus/_movementDistance/
 * _tempLawful（原值存取無夾取，hidden 常數判定留呼叫端）。
 * 每 NPC 一份，舊方法轉呼叫，外部介面零改動；不進 DB。
 * implements Serializable 以不破壞序列化鏈。
 */
public final class NpcDisplayState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _lightSize;

	private boolean _weaponBreaked;

	private int _hiddenStatus;

	private int _movementDistance = 0;

	private int _tempLawful = 0;

	public int getLightSize() {
		return this._lightSize;
	}

	public void setLightSize(final int i) {
		this._lightSize = i;
	}

	public boolean isWeaponBreaked() {
		return this._weaponBreaked;
	}

	public void setWeaponBreaked(final boolean flag) {
		this._weaponBreaked = flag;
	}

	public int getHiddenStatus() {
		return this._hiddenStatus;
	}

	public void setHiddenStatus(final int i) {
		this._hiddenStatus = i;
	}

	public int getMovementDistance() {
		return this._movementDistance;
	}

	public void setMovementDistance(final int i) {
		this._movementDistance = i;
	}

	public int getTempLawful() {
		return this._tempLawful;
	}

	public void setTempLawful(final int i) {
		this._tempLawful = i;
	}
}
