package com.lineage.server.model;

import java.io.Serializable;

/**
 * NPC 隨機移動零件（實體拆解第九十四輪自 L1NpcInstance 抽出）。
 * 欄位原樣搬移：_randomMoveDistance/_randomMoveDirection
 * （初始 0/0，原值存取無夾取；direction 可為 >=8 表示暫停、
 * -1 表示無路徑，判定留呼叫端）。距離歸 0 時重擲、每步
 * decrement 的既有流程不變，亂數與回家點判定留呼叫端。
 * 每 Npc 一份。內部存取轉呼叫，外部介面零改動；不進 DB。
 * implements Serializable 以不破壞序列化鏈。
 */
public final class NpcRandomMoveState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _randomMoveDistance = 0;

	private int _randomMoveDirection = 0;

	public int getRandomMoveDistance() {
		return this._randomMoveDistance;
	}

	public void setRandomMoveDistance(final int distance) {
		this._randomMoveDistance = distance;
	}

	public void decrementRandomMoveDistance() {
		this._randomMoveDistance--;
	}

	public int getRandomMoveDirection() {
		return this._randomMoveDirection;
	}

	public void setRandomMoveDirection(final int direction) {
		this._randomMoveDirection = direction;
	}
}
