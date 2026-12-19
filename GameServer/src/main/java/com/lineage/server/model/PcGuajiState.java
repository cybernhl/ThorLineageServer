package com.lineage.server.model;

import java.io.Serializable;

/**
 * 掛機狀態零件（實體拆解第三十二輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_gongji（掛機打怪臨時標記）、_gjsy（掛機瞬移）、
 * _DmgMessage1（掛機自動技能開關）、_isAutoHpType（自動補血開關）、
 * _HpPercent（自動喝水血量百分比）、_lslocx/_lslocy（範圍掛機中心點）、
 * _guajikg（掛機瞬移開關）、_sanchong（三重開關）、_lieyang（掛機烈炎）、
 * _guanj（掛機光標）、_limao（掛機禮貌模式）、_gjslz（掛機三連斬），
 * 初始皆 0/false，原值存取無夾取；判定與副作用留呼叫端。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcGuajiState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _gongji = 0;

	public int getgongji() {
		return this._gongji;
	}

	public void setgongji(final int i) {
		this._gongji = i;
	}

	private boolean _gjsy = false;

	public void setgjsy(boolean m) {
		_gjsy = m;
	}

	public boolean isgjsy() {
		return this._gjsy;
	}

	private int _DmgMessage1 = 0;

	public int getDmgMessage1() {
		return _DmgMessage1;
	}

	public void setDmgMessage1(int i) {
		_DmgMessage1 = i;
	}

	private int _isAutoHpType;

	public void set_AutoHpType(final int i) {
		_isAutoHpType = i;
	}

	public int get_AutoHpType() {
		return _isAutoHpType;
	}

	private int _HpPercent;

	public void set_HpPercent(final int text2) {
		_HpPercent = text2;
	}

	public int get_HpPercent() {
		return _HpPercent;
	}

	private int _lslocx = 0;

	public int getlslocx() {
		return this._lslocx;
	}

	public void setlslocx(final int i) {
		this._lslocx = i;
	}

	private int _lslocy = 0;

	public int getlslocy() {
		return this._lslocy;
	}

	public void setlslocy(final int i) {
		this._lslocy = i;
	}

	private int _guajikg = 0;

	public int getguajikg() {
		return _guajikg;
	}

	public void setguajikg(int i) {
		_guajikg = i;
	}

	private int _sanchong = 0;

	public int getsanchong() {
		return _sanchong;
	}

	public void setsanchong(int i) {
		_sanchong = i;
	}

	private int _lieyang = 0;

	public int getlieyang() {
		return _lieyang;
	}

	public void setlieyang(int i) {
		_lieyang = i;
	}

	private int _guanj = 0;

	public int getguanj() {
		return _guanj;
	}

	public void setguanj(int i) {
		_guanj = i;
	}

	private int _limao = 0;

	public int getlimao() {
		return _limao;
	}

	public void setlimao(int i) {
		_limao = i;
	}

	private int _gjslz = 0;

	public int getgjslz() {
		return _gjslz;
	}

	public void setgjslz(int i) {
		_gjslz = i;
	}
}
