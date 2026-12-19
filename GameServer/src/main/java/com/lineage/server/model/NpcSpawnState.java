package com.lineage.server.model;

import java.io.Serializable;

/**
 * NPC 出生零件（實體拆解第八十五輪自 L1NpcInstance 抽出）。
 * 欄位原樣搬移：_spawn（L1Spawn 參照，初始 null）、
 * _spawnNumber、_reSpawn、_spawnTime（初始 0）、
 * _isspawnTime（初始 false）。setSpawnTime 設定存在時間
 * 同時把 _isspawnTime 設 true 的既有寫法逐字保留（含
 * 傳 0/負值也設 true、之後無清除路徑的怪癖）；
 * executeSpawnTask 與 boss 出生時間更新等副作用留呼叫端。
 * 每 Npc 一份。舊方法一對一轉呼叫（setreSpawn/set_spawnTime
 * 等舊命名留呼叫端），外部介面零改動；不進 DB。
 * implements Serializable 以不破壞序列化鏈。
 */
public final class NpcSpawnState implements Serializable {

	private static final long serialVersionUID = 1L;

	private L1Spawn _spawn;

	private int _spawnNumber;

	private boolean _reSpawn;

	private int _spawnTime = 0;

	private boolean _isspawnTime = false;

	public void setSpawn(final L1Spawn spawn) {
		this._spawn = spawn;
	}

	public L1Spawn getSpawn() {
		return this._spawn;
	}

	public void setSpawnNumber(final int number) {
		this._spawnNumber = number;
	}

	public int getSpawnNumber() {
		return this._spawnNumber;
	}

	public boolean isReSpawn() {
		return this._reSpawn;
	}

	public void setReSpawn(final boolean flag) {
		this._reSpawn = flag;
	}

	public void setSpawnTime(final int spawnTime) {
		this._spawnTime = spawnTime;
		this._isspawnTime = true;
	}

	public int getSpawnTime() {
		return this._spawnTime;
	}

	public boolean isSpawnTime() {
		return this._isspawnTime;
	}
}
