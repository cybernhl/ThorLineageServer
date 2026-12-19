package com.lineage.server.model;

import java.io.Serializable;

/**
 * 角色目前 HP/MP 零件（實體拆解第九十三輪自 L1Character 抽出）。
 * 欄位原樣搬移：_currentHp/_currentMp（初始 0）與 HP 廣播
 * 快取 _secHp（初始 -1）。setCurrentHp/Mp 只夾上限
 * （>= max 時設為 max，max 由呼叫端傳入 getMaxHp/Mp），
 * 不夾下限、負值照存；Direct 版完全不夾；setMaxHp/Mp
 * 連動的 Math.min(current, 新 max) 以 clampToMaxHp/Mp
 * 原樣保留。封包廣播與 max 計算留呼叫端。每 Character
 * 一份。舊方法一對一轉呼叫，外部介面零改動；不進 DB。
 * implements Serializable 以不破壞序列化鏈。
 */
public final class CharacterCurrentHpMpState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _currentHp;

	private int _currentMp;

	private int _secHp = -1;

	public int getCurrentHp() {
		return this._currentHp;
	}

	public void setCurrentHp(final int i, final int maxHp) {
		this._currentHp = i;
		if (this._currentHp >= maxHp) {
			this._currentHp = maxHp;
		}
	}

	public void setCurrentHpDirect(final int i) {
		this._currentHp = i;
	}

	public void clampToMaxHp(final int maxHp) {
		this._currentHp = Math.min(this._currentHp, maxHp);
	}

	public int getCurrentMp() {
		return this._currentMp;
	}

	public void setCurrentMp(final int i, final int maxMp) {
		this._currentMp = i;
		if (this._currentMp >= maxMp) {
			this._currentMp = maxMp;
		}
	}

	public void setCurrentMpDirect(final int i) {
		this._currentMp = i;
	}

	public void clampToMaxMp(final int maxMp) {
		this._currentMp = Math.min(this._currentMp, maxMp);
	}

	public int getSecHp() {
		return this._secHp;
	}

	public void setSecHp(final int secHp) {
		this._secHp = secHp;
	}
}
