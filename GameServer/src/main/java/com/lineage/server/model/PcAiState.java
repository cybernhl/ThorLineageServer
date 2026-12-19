package com.lineage.server.model;

import java.io.Serializable;

/**
 * PC AI 狀態零件（實體拆解第六十五輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：move（移動計數，>=50 隨機瞬移判定留呼叫端）、
 * _aiRunning、_actived（掛機激活）、_Pathfinding（尋路中）、
 * _randomMoveDirection（隨機移動方向，>7 歸 0 判定留呼叫端），
 * 原值存取、不夾取。AI 執行緒/_pcMove/_hateList 留原處。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步
 * （setAiRunning/isAiRunning 原為 protected，舊方法保留 protected）。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcAiState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int move = 0;

	public int getMove() {
		return move;
	}

	public void setMove(final int move) {
		this.move = move;
	}

	public void incMove() {
		move++;
	}

	private boolean _aiRunning = false; //PC AI時間軸 正在運行

	public void setAiRunning(final boolean aiRunning) {
		this._aiRunning = aiRunning;
	}

	public boolean isAiRunning() {
		return this._aiRunning;
	}

	private boolean _actived = false; // 掛機激活

	private boolean _Pathfinding = false; //尋路中.. QQ:759347094

	public void setActived(final boolean actived) {
		this._actived = actived;
	}

	public boolean isActived() {
		return this._actived;
	}

	public boolean isPathfinding() {
		return this._Pathfinding;
	}

	public void setPathfinding(final boolean fla) {
		this._Pathfinding = fla;
	}

	private int _randomMoveDirection = 0;

	public int getrandomMoveDirection() {
		return _randomMoveDirection;
	}

	public void setrandomMoveDirection(int randomMoveDirection) {
		this._randomMoveDirection = randomMoveDirection;
	}
}
