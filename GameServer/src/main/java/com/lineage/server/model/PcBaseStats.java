package com.lineage.server.model;

import java.io.Serializable;

/**
 * base 能力狀態零件（實體拆解第十六輪自 L1PcInstance 抽出）。
 * 14 個欄位原樣搬移：base MaxHp/MaxMp/Ac、base 六圍、
 * base Dmgup/BowDmgup/Hitup/BowHitup/Mr。
 * addBase* 的夾取公式逐字搬為 clamp* 靜態方法，addX 差額副作用
 * （addStr/addMaxHp 等）與 resetBase* 計算留 L1PcInstance，
 * 順序不變（先 addX 差額、後存 base 值）。
 * 夾取怪癖原樣保留：六圍上限 254（註解寫 1~127）、下限 1；
 * MaxHp 1..65535、MaxMp 1..32767，且 MaxMp 先以 short 相加
 * 溢位繞回後才夾取（32767+100 繞成負值再夾成 1）。
 * 舊方法轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcBaseStats implements Serializable {

	private static final long serialVersionUID = 1L;

	/** 原 addBaseMaxHp 夾取：>=65535 取 65535、<1 取 1。 */
	public static int clampBaseMaxHp(int i) {
		if (i >= 65535) {
			i = 65535;
		} else if (i < 1) {
			i = 1;
		}
		return i;
	}

	/** 原 addBaseMaxMp 夾取：>=32767 取 32767、<1 取 1（入參已 short 繞回）。 */
	public static short clampBaseMaxMp(short i) {
		if (i >= 32767) {
			i = 32767;
		} else if (i < 1) {
			i = 1;
		}
		return i;
	}

	/** 原 addBaseStr/Con/Dex/Cha/Int/Wis 夾取：>=254 取 254、<1 取 1。 */
	public static int clampBaseAbility(int i) {
		if (i >= 254) {
			i = 254;
		} else if (i < 1) {
			i = 1;
		}
		return i;
	}

	private int _baseMaxHp = 0;

	public int getBaseMaxHp() {
		return this._baseMaxHp;
	}

	public void setBaseMaxHp(final int i) {
		this._baseMaxHp = i;
	}

	private short _baseMaxMp = 0;

	public short getBaseMaxMp() {
		return this._baseMaxMp;
	}

	public void setBaseMaxMp(final short i) {
		this._baseMaxMp = i;
	}

	private int _baseAc = 0;

	public int getBaseAc() {
		return this._baseAc;
	}

	public void setBaseAc(final int i) {
		this._baseAc = i;
	}

	private int _baseStr = 0;

	public int getBaseStr() {
		return this._baseStr;
	}

	public void setBaseStr(final int i) {
		this._baseStr = i;
	}

	private int _baseCon = 0;

	public int getBaseCon() {
		return this._baseCon;
	}

	public void setBaseCon(final int i) {
		this._baseCon = i;
	}

	private int _baseDex = 0;

	public int getBaseDex() {
		return this._baseDex;
	}

	public void setBaseDex(final int i) {
		this._baseDex = i;
	}

	private int _baseCha = 0;

	public int getBaseCha() {
		return this._baseCha;
	}

	public void setBaseCha(final int i) {
		this._baseCha = i;
	}

	private int _baseInt = 0;

	public int getBaseInt() {
		return this._baseInt;
	}

	public void setBaseInt(final int i) {
		this._baseInt = i;
	}

	private int _baseWis = 0;

	public int getBaseWis() {
		return this._baseWis;
	}

	public void setBaseWis(final int i) {
		this._baseWis = i;
	}

	private int _baseDmgup = 0;

	public int getBaseDmgup() {
		return this._baseDmgup;
	}

	public void setBaseDmgup(final int i) {
		this._baseDmgup = i;
	}

	private int _baseBowDmgup = 0;

	public int getBaseBowDmgup() {
		return this._baseBowDmgup;
	}

	public void setBaseBowDmgup(final int i) {
		this._baseBowDmgup = i;
	}

	private int _baseHitup = 0;

	public int getBaseHitup() {
		return this._baseHitup;
	}

	public void setBaseHitup(final int i) {
		this._baseHitup = i;
	}

	private int _baseBowHitup = 0;

	public int getBaseBowHitup() {
		return this._baseBowHitup;
	}

	public void setBaseBowHitup(final int i) {
		this._baseBowHitup = i;
	}

	private int _baseMr = 0;

	public int getBaseMr() {
		return this._baseMr;
	}

	public void setBaseMr(final int i) {
		this._baseMr = i;
	}
}
