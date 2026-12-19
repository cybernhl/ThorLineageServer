package com.lineage.server.model;

import java.io.Serializable;

import com.lineage.server.utils.RangeInt;

/**
 * 基礎能力零件（實體拆解第七十五輪自 L1Character 抽出）。
 * 欄位原樣搬移：_maxHp/_trueMaxHp（夾 1..500000）、
 * _maxMp/_trueMaxMp（夾 0..32767）、_ac/_trueAc（初始顯示
 * 10/真值 0，夾 -211..44，getAc 再夾一次的既有寫法保留）、
 * 六圍 _str/_con/_dex/_cha/_int/_wis 與真值（short 截斷真值、
 * 顯示夾 1..254）。setMaxHp/setMaxMp 回傳夾後值供呼叫端
 * 同步 _currentHp/_currentMp 上限（該副作用留呼叫端）。
 * 每 Character 一份。舊方法一對一轉呼叫，外部介面零改動；
 * 不進 DB。implements Serializable 以不破壞序列化鏈。
 */
public final class CharacterBaseStatState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _maxHp = 0;
	private int _trueMaxHp = 0;

	private short _maxMp = 0;
	private int _trueMaxMp = 0;

	private int _ac = 10;
	private int _trueAc = 0;

	private short _str = 0;
	private short _trueStr = 0;

	private short _con = 0;
	private short _trueCon = 0;

	private short _dex = 0;
	private short _trueDex = 0;

	private short _cha = 0;
	private short _trueCha = 0;

	private short _int = 0;
	private short _trueInt = 0;

	private short _wis = 0;
	private short _trueWis = 0;

	public int getMaxHp() {
		return this._maxHp;
	}

	public int setMaxHp(final int hp) {
		this._trueMaxHp = hp;
		this._maxHp = RangeInt.ensure(this._trueMaxHp, 1, 500000);
		return this._maxHp;
	}

	public int addMaxHp(final int i) {
		return this.setMaxHp(this._trueMaxHp + i);
	}

	public short getMaxMp() {
		return this._maxMp;
	}

	public short setMaxMp(final int mp) {
		this._trueMaxMp = mp;
		this._maxMp = (short) RangeInt.ensure(this._trueMaxMp, 0, 32767);
		return this._maxMp;
	}

	public short addMaxMp(final int i) {
		return this.setMaxMp(this._trueMaxMp + i);
	}

	public int getAc() {
		int ac = this._ac;
		return RangeInt.ensure(ac, -211, 44);
	}

	public void setAc(final int i) {
		this._trueAc = i;
		this._ac = RangeInt.ensure(i, -211, 44);
	}

	public void addAc(final int i) {
		this.setAc(this._trueAc + i);
	}

	public short getStr() {
		return this._str;
	}

	public void setStr(final int i) {
		this._trueStr = (short) i;
		this._str = (short) RangeInt.ensure(i, 1, 254);
	}

	public void addStr(final int i) {
		this.setStr(this._trueStr + i);
	}

	public short getCon() {
		return this._con;
	}

	public void setCon(final int i) {
		this._trueCon = (short) i;
		this._con = (short) RangeInt.ensure(i, 1, 254);
	}

	public void addCon(final int i) {
		this.setCon(this._trueCon + i);
	}

	public short getDex() {
		return this._dex;
	}

	public void setDex(final int i) {
		this._trueDex = (short) i;
		this._dex = (short) RangeInt.ensure(i, 1, 254);
	}

	public void addDex(final int i) {
		this.setDex(this._trueDex + i);
	}

	public short getCha() {
		return this._cha;
	}

	public void setCha(final int i) {
		this._trueCha = (short) i;
		this._cha = (short) RangeInt.ensure(i, 1, 254);
	}

	public void addCha(final int i) {
		this.setCha(this._trueCha + i);
	}

	public short getInt() {
		return this._int;
	}

	public void setInt(final int i) {
		this._trueInt = (short) i;
		this._int = (short) RangeInt.ensure(i, 1, 254);
	}

	public void addInt(final int i) {
		this.setInt(this._trueInt + i);
	}

	public short getWis() {
		return this._wis;
	}

	public void setWis(final int i) {
		this._trueWis = (short) i;
		this._wis = (short) RangeInt.ensure(i, 1, 254);
	}

	public void addWis(final int i) {
		this.setWis(this._trueWis + i);
	}
}
