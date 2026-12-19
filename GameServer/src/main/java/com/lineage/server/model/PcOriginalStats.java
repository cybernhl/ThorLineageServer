package com.lineage.server.model;

import java.io.Serializable;

/**
 * original 能力/補正狀態零件（實體拆解第十五輪自 L1PcInstance 抽出）。
 * 19 個欄位原樣搬移：出生六圍（get/set）、Ac/Er 與 11 個補正值
 * （只有 getter，值由 L1PcInstance 的 resetOriginal* 依 L1PcOriginal
 * 計算後 set 回本零件；resetOriginalMr/Ac 的 addMr/addAc 副作用留原處）。
 * 怪癖原樣保留：getOriginalBowHitup 回傳 Hitup+BowHitup 兩欄之和。
 * public 欄位 _originalHpr/_originalMpr 不在本輪（改了會動外部介面）。
 * 舊方法轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcOriginalStats implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _originalStr = 0; // 原始力量(人物出生)

	public int getOriginalStr() {
		return this._originalStr;
	}

	public void setOriginalStr(final int i) {
		this._originalStr = i;
	}

	private int _originalCon = 0; // 原始體質(人物出生)

	public int getOriginalCon() {
		return this._originalCon;
	}

	public void setOriginalCon(final int i) {
		this._originalCon = i;
	}

	private int _originalDex = 0; // 原始敏捷(人物出生)

	public int getOriginalDex() {
		return this._originalDex;
	}

	public void setOriginalDex(final int i) {
		this._originalDex = i;
	}

	private int _originalCha = 0; // 原始魅力(人物出生)

	public int getOriginalCha() {
		return this._originalCha;
	}

	public void setOriginalCha(final int i) {
		this._originalCha = i;
	}

	private int _originalInt = 0; // 原始智力(人物出生)

	public int getOriginalInt() {
		return this._originalInt;
	}

	public void setOriginalInt(final int i) {
		this._originalInt = i;
	}

	private int _originalWis = 0; // 原始精神(人物出生)

	public int getOriginalWis() {
		return this._originalWis;
	}

	public void setOriginalWis(final int i) {
		this._originalWis = i;
	}

	private int _originalAc = 0; // original DEX AC補正

	public int getOriginalAc() {
		return this._originalAc;
	}

	public void setOriginalAc(final int i) {
		this._originalAc = i;
	}

	private int _originalEr = 0; // original DEX ER補正

	public int getOriginalEr() {
		return this._originalEr;
	}

	public void setOriginalEr(final int i) {
		this._originalEr = i;
	}

	private int _originalDmgup = 0; // original STR 傷害補正

	public int getOriginalDmgup() {
		return this._originalDmgup;
	}

	public void setOriginalDmgup(final int i) {
		this._originalDmgup = i;
	}

	private int _originalBowDmgup = 0; // original DEX 弓傷害補正

	public int getOriginalBowDmgup() {
		return this._originalBowDmgup;
	}

	public void setOriginalBowDmgup(final int i) {
		this._originalBowDmgup = i;
	}

	private int _originalHitup = 0; // original STR 命中補正

	public int getOriginalHitup() {
		return this._originalHitup;
	}

	public void setOriginalHitup(final int i) {
		this._originalHitup = i;
	}

	private int _originalBowHitup = 0; // original DEX 弓命中補正

	public int getOriginalBowHitup() {
		return this._originalHitup + this._originalBowHitup;
	}

	public void setOriginalBowHitup(final int i) {
		this._originalBowHitup = i;
	}

	private int _originalMr = 0; // original WIS 魔法防禦

	public int getOriginalMr() {
		return this._originalMr;
	}

	public void setOriginalMr(final int i) {
		this._originalMr = i;
	}

	private int _originalMagicHit = 0; // original INT 魔法命中

	public int getOriginalMagicHit() {
		return this._originalMagicHit;
	}

	public void setOriginalMagicHit(final int i) {
		this._originalMagicHit = i;
	}

	private int _originalMagicCritical = 0; // original INT 魔法暴擊

	public int getOriginalMagicCritical() {
		return this._originalMagicCritical;
	}

	public void setOriginalMagicCritical(final int i) {
		this._originalMagicCritical = i;
	}

	private int _originalMagicConsumeReduction = 0; // original INT 消費MP輕減

	public int getOriginalMagicConsumeReduction() {
		return this._originalMagicConsumeReduction;
	}

	public void setOriginalMagicConsumeReduction(final int i) {
		this._originalMagicConsumeReduction = i;
	}

	private int _originalMagicDamage = 0; // original INT 魔法傷害

	public int getOriginalMagicDamage() {
		return this._originalMagicDamage;
	}

	public void setOriginalMagicDamage(final int i) {
		this._originalMagicDamage = i;
	}

	private int _originalHpup = 0; // original CON HP上升值補正

	public int getOriginalHpup() {
		return this._originalHpup;
	}

	public void setOriginalHpup(final int i) {
		this._originalHpup = i;
	}

	private int _originalMpup = 0; // original WIS MP上升值補正

	public int getOriginalMpup() {
		return this._originalMpup;
	}

	public void setOriginalMpup(final int i) {
		this._originalMpup = i;
	}
}
