package com.lineage.server.model;

import java.io.Serializable;

/**
 * 鬼魂模式狀態零件（實體拆解第十八輪自 L1PcInstance 抽出）。
 * 八個欄位原樣搬移：_ghost、_ghostTime（初始 -1）、_ghostCanTalk
 * （初始 true）、_isReserveGhost、傳送前保存座標
 * _ghostSaveLocX/Y/MapId/Heading。
 * beginGhost/makeReadyEndGhost/endGhost 的傳送副作用留 L1PcInstance，
 * 只改經本零件存取狀態；舊方法轉呼叫，外部讀寫者零改動
 * （setGhost/setGhostCanTalk/setReserveGhost 在 L1PcInstance 仍 private）。
 * 不進 DB、無同步。implements Serializable 以不破壞序列化鏈。
 */
public final class PcGhostState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean _ghost = false; // 鬼魂狀態

	public boolean isGhost() {
		return this._ghost;
	}

	public void setGhost(final boolean flag) {
		this._ghost = flag;
	}

	private int _ghostTime = -1; // 鬼魂狀態時間

	public int get_ghostTime() {
		return this._ghostTime;
	}

	public void set_ghostTime(final int ghostTime) {
		this._ghostTime = ghostTime;
	}

	private boolean _ghostCanTalk = true; // 鬼魂狀態NPC對話允許

	public boolean isGhostCanTalk() {
		return this._ghostCanTalk;
	}

	public void setGhostCanTalk(final boolean flag) {
		this._ghostCanTalk = flag;
	}

	private boolean _isReserveGhost = false; // 準備鬼魂狀態解除

	public boolean isReserveGhost() {
		return this._isReserveGhost;
	}

	public void setReserveGhost(final boolean flag) {
		this._isReserveGhost = flag;
	}

	private int _ghostSaveLocX = 0;

	private int _ghostSaveLocY = 0;

	private short _ghostSaveMapId = 0;

	private int _ghostSaveHeading = 0;

	/** 保存進入鬼魂模式前的座標（原 beginGhost 四欄賦值）。 */
	public void saveLocation(final int locX, final int locY, final short mapId, final int heading) {
		this._ghostSaveLocX = locX;
		this._ghostSaveLocY = locY;
		this._ghostSaveMapId = mapId;
		this._ghostSaveHeading = heading;
	}

	public int getGhostSaveLocX() {
		return this._ghostSaveLocX;
	}

	public int getGhostSaveLocY() {
		return this._ghostSaveLocY;
	}

	public short getGhostSaveMapId() {
		return this._ghostSaveMapId;
	}

	public int getGhostSaveHeading() {
		return this._ghostSaveHeading;
	}
}
