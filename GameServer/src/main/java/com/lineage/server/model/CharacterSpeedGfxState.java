package com.lineage.server.model;

import java.io.Serializable;

/**
 * 速度/外型/亮度零件（實體拆解第八十三輪自 L1Character 抽出）。
 * 欄位原樣搬移：_moveSpeed/_braveSpeed/_tempCharGfx/_gfxid/
 * _chaLightSize/_ownLightSize，皆原值存取無夾取（速度與亮度
 * 超出註解範圍照存的怪癖保留）。getChaLightSize/getOwnLightSize
 * 的隱形回 0 與 ConfigOther.LIGHT 回 14 判定留呼叫端，零件
 * 只存原始值。
 * 每 Character 一份。舊方法一對一轉呼叫，外部介面零改動；
 * 不進 DB。implements Serializable 以不破壞序列化鏈。
 */
public final class CharacterSpeedGfxState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _moveSpeed;

	private int _braveSpeed;

	private int _tempCharGfx;

	private int _gfxid;

	private int _chaLightSize;

	private int _ownLightSize;

	public int getMoveSpeed() {
		return this._moveSpeed;
	}

	public void setMoveSpeed(final int v) {
		this._moveSpeed = v;
	}

	public int getBraveSpeed() {
		return this._braveSpeed;
	}

	public void setBraveSpeed(final int v) {
		this._braveSpeed = v;
	}

	public int getTempCharGfx() {
		return this._tempCharGfx;
	}

	public void setTempCharGfx(final int v) {
		this._tempCharGfx = v;
	}

	public int getGfxId() {
		return this._gfxid;
	}

	public void setGfxId(final int v) {
		this._gfxid = v;
	}

	public int getChaLightSize() {
		return this._chaLightSize;
	}

	public void setChaLightSize(final int v) {
		this._chaLightSize = v;
	}

	public int getOwnLightSize() {
		return this._ownLightSize;
	}

	public void setOwnLightSize(final int v) {
		this._ownLightSize = v;
	}
}
