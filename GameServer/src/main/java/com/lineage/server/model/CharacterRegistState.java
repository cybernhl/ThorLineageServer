package com.lineage.server.model;

import java.io.Serializable;

/**
 * 狀態抗性零件（實體拆解第七十三輪自 L1Character 抽出）。
 * 欄位原樣搬移：暈眩/石化/睡眠/凍結/支撐/致盲六組真值/顯示值
 * 成對，add 時真值累加、顯示值夾 -128..127（>127 與 <-128 的
 * 既有寫法逐字保留，與元素抗性的 >=127/<=-128 寫法不同但結果
 * 相同，不擅自統一）；add_regist_freeze 命名不對稱原樣保留。
 * 每 Character 一份。舊方法一對一同名轉呼叫，外部介面零改動；
 * 不進 DB。implements Serializable 以不破壞序列化鏈。
 */
public final class CharacterRegistState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _registStun = 0;
	private int _trueRegistStun = 0;

	private int _registStone = 0;
	private int _trueRegistStone = 0;

	private int _registSleep = 0;
	private int _trueRegistSleep = 0;

	private int _registFreeze = 0;
	private int _trueRegistFreeze = 0;

	private int _registSustain = 0;
	private int _trueRegistSustain = 0;

	private int _registBlind = 0;
	private int _trueRegistBlind = 0;

	public int getRegistStun() {
		return this._registStun;
	}

	public void addRegistStun(final int i) {
		this._trueRegistStun += i;
		if (this._trueRegistStun > 127) {
			this._registStun = 127;
		} else if (this._trueRegistStun < -128) {
			this._registStun = -128;
		} else {
			this._registStun = this._trueRegistStun;
		}
	}

	public int getRegistStone() {
		return this._registStone;
	}

	public void addRegistStone(final int i) {
		this._trueRegistStone += i;
		if (this._trueRegistStone > 127) {
			this._registStone = 127;
		} else if (this._trueRegistStone < -128) {
			this._registStone = -128;
		} else {
			this._registStone = this._trueRegistStone;
		}
	}

	public int getRegistSleep() {
		return this._registSleep;
	}

	public void addRegistSleep(final int i) {
		this._trueRegistSleep += i;
		if (this._trueRegistSleep > 127) {
			this._registSleep = 127;
		} else if (this._trueRegistSleep < -128) {
			this._registSleep = -128;
		} else {
			this._registSleep = this._trueRegistSleep;
		}
	}

	public int getRegistFreeze() {
		return this._registFreeze;
	}

	public void add_regist_freeze(final int i) {
		this._trueRegistFreeze += i;
		if (this._trueRegistFreeze > 127) {
			this._registFreeze = 127;
		} else if (this._trueRegistFreeze < -128) {
			this._registFreeze = -128;
		} else {
			this._registFreeze = this._trueRegistFreeze;
		}
	}

	public int getRegistSustain() {
		return this._registSustain;
	}

	public void addRegistSustain(final int i) {
		this._trueRegistSustain += i;
		if (this._trueRegistSustain > 127) {
			this._registSustain = 127;
		} else if (this._trueRegistSustain < -128) {
			this._registSustain = -128;
		} else {
			this._registSustain = this._trueRegistSustain;
		}
	}

	public int getRegistBlind() {
		return this._registBlind;
	}

	public void addRegistBlind(final int i) {
		this._trueRegistBlind += i;
		if (this._trueRegistBlind > 127) {
			this._registBlind = 127;
		} else if (this._trueRegistBlind < -128) {
			this._registBlind = -128;
		} else {
			this._registBlind = this._trueRegistBlind;
		}
	}
}
