package com.lineage.server.model;

import java.io.Serializable;

/**
 * 傳送目的地狀態零件（實體拆解第十九輪自 L1PcInstance 抽出）。
 * 四個欄位原樣搬移：_teleportX/Y/MapId/Heading，皆 get/set 原值存取，
 * 無夾取、無預設目的地邏輯。舊方法轉呼叫，外部讀寫者零改動；
 * 不進 DB、無同步。implements Serializable 以不破壞序列化鏈。
 */
public final class PcTeleportState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _teleportX = 0;// 傳送目的座標X

	public int getTeleportX() {
		return this._teleportX;
	}

	public void setTeleportX(final int i) {
		this._teleportX = i;
	}

	private int _teleportY = 0;// 傳送目的座標Y

	public int getTeleportY() {
		return this._teleportY;
	}

	public void setTeleportY(final int i) {
		this._teleportY = i;
	}

	private short _teleportMapId = 0;// 傳送目的座標MAP

	public short getTeleportMapId() {
		return this._teleportMapId;
	}

	public void setTeleportMapId(final short i) {
		this._teleportMapId = i;
	}

	private int _teleportHeading = 0;// 傳送後面向

	public int getTeleportHeading() {
		return this._teleportHeading;
	}

	public void setTeleportHeading(final int i) {
		this._teleportHeading = i;
	}
}
