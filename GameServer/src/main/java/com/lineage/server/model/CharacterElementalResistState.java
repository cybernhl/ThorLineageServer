package com.lineage.server.model;

import java.io.Serializable;

/**
 * 元素抗性零件（實體拆解第七十二輪自 L1Character 抽出，轉其他大類別首輪）。
 * 欄位原樣搬移：_wind/_trueWind、_water/_trueWater、_fire/_trueFire、
 * _earth/_trueEarth（顯示值/真值成對，add 時真值累加、顯示值夾
 * -128..127，>=127 與 <=-128 的既有寫法逐字保留）與 _addAttrKind
 * （原值存取）。每 Character 一份、建立時機不變。舊方法一對一
 * 同名轉呼叫，外部介面零改動；不進 DB。implements Serializable
 * 以不破壞序列化鏈（L1Character 經 L1Object 為 Serializable）。
 */
public final class CharacterElementalResistState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _wind = 0;
	private int _trueWind = 0;

	private int _water = 0;
	private int _trueWater = 0;

	private int _fire = 0;
	private int _trueFire = 0;

	private int _earth = 0;
	private int _trueEarth = 0;

	private int _addAttrKind;

	public int getWind() {
		return this._wind;
	}

	public void addWind(final int i) {
		this._trueWind += i;
		if (this._trueWind >= 127) {
			this._wind = 127;
		} else if (this._trueWind <= -128) {
			this._wind = -128;
		} else {
			this._wind = this._trueWind;
		}
	}

	public int getWater() {
		return this._water;
	}

	public void addWater(final int i) {
		this._trueWater += i;
		if (this._trueWater >= 127) {
			this._water = 127;
		} else if (this._trueWater <= -128) {
			this._water = -128;
		} else {
			this._water = this._trueWater;
		}
	}

	public int getFire() {
		return this._fire;
	}

	public void addFire(final int i) {
		this._trueFire += i;
		if (this._trueFire >= 127) {
			this._fire = 127;
		} else if (this._trueFire <= -128) {
			this._fire = -128;
		} else {
			this._fire = this._trueFire;
		}
	}

	public int getEarth() {
		return this._earth;
	}

	public void addEarth(final int i) {
		this._trueEarth += i;
		if (this._trueEarth >= 127) {
			this._earth = 127;
		} else if (this._trueEarth <= -128) {
			this._earth = -128;
		} else {
			this._earth = this._trueEarth;
		}
	}

	public int getAddAttrKind() {
		return this._addAttrKind;
	}

	public void setAddAttrKind(final int i) {
		this._addAttrKind = i;
	}
}
