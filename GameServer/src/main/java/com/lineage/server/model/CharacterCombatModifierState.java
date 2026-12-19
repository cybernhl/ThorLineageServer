package com.lineage.server.model;

import java.io.Serializable;

/**
 * 戰鬥修正零件（實體拆解第七十四輪自 L1Character 抽出）。
 * 欄位原樣搬移：chit（double 累加無夾取）、_dmgup/_bowDmgup/
 * _hitup/_bowHitup 真值/顯示值成對夾 -128..127（>=127/<=-128
 * 寫法逐字）、_mr/_trueMr（真值 <=0 時顯示 0、無上限；setMr
 * 賦值版與 addMr 累加版並存）、_sp（魔功加值，getSp 的
 * getTrueSp() 計算留呼叫端；getMr 的 ERASE_MAGIC >>2 判定
 * 留呼叫端）。每 Character 一份。舊方法一對一轉呼叫，外部
 * 介面零改動；不進 DB。implements Serializable 不破壞序列化鏈。
 */
public final class CharacterCombatModifierState implements Serializable {

	private static final long serialVersionUID = 1L;

	private double chit = 0.0;

	private int _dmgup = 0;
	private int _trueDmgup = 0;

	private int _bowDmgup = 0;
	private int _trueBowDmgup = 0;

	private int _hitup = 0;
	private int _trueHitup = 0;

	private int _bowHitup = 0;
	private int _trueBowHitup = 0;
	private int _mr = 0;
	private int _trueMr = 0;

	private int _sp = 0;

	public double getChit() {
		return this.chit;
	}

	public void addChit(final double add) {
		this.chit += add;
	}

	public int getDmgup() {
		return this._dmgup;
	}

	public void addDmgup(final int i) {
		this._trueDmgup += i;
		if (this._trueDmgup >= 127) {
			this._dmgup = 127;
		} else if (this._trueDmgup <= -128) {
			this._dmgup = -128;
		} else {
			this._dmgup = this._trueDmgup;
		}
	}

	public int getBowDmgup() {
		return this._bowDmgup;
	}

	public void addBowDmgup(final int i) {
		this._trueBowDmgup += i;
		if (this._trueBowDmgup >= 127) {
			this._bowDmgup = 127;
		} else if (this._trueBowDmgup <= -128) {
			this._bowDmgup = -128;
		} else {
			this._bowDmgup = this._trueBowDmgup;
		}
	}

	public int getHitup() {
		return this._hitup;
	}

	public void addHitup(final int i) {
		this._trueHitup += i;
		if (this._trueHitup >= 127) {
			this._hitup = 127;
		} else if (this._trueHitup <= -128) {
			this._hitup = -128;
		} else {
			this._hitup = this._trueHitup;
		}
	}

	public int getBowHitup() {
		return this._bowHitup;
	}

	public void addBowHitup(final int i) {
		this._trueBowHitup += i;
		if (this._trueBowHitup >= 127) {
			this._bowHitup = 127;
		} else if (this._trueBowHitup <= -128) {
			this._bowHitup = -128;
		} else {
			this._bowHitup = this._trueBowHitup;
		}
	}

	public int getMr() {
		return this._mr;
	}

	public int getTrueMr() {
		return this._trueMr;
	}

	public void addMr(final int i) {
		this._trueMr += i;
		if (this._trueMr <= 0) {
			this._mr = 0;
		} else {
			this._mr = this._trueMr;
		}
	}

	public void setMr(final int i) {
		this._trueMr = i;
		if (this._trueMr <= 0) {
			this._mr = 0;
		} else {
			this._mr = this._trueMr;
		}
	}

	public int getSpAdd() {
		return this._sp;
	}

	public void addSp(final int i) {
		this._sp += i;
	}
}
