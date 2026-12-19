package com.lineage.server.model;

import java.io.Serializable;
import java.util.Random;

/**
 * 法利昂治癒守護狀態零件（實體拆解第三十九輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_elitePlateMail_Fafurion（觸發率 1/1000）、
 * _fafurion_hpmin/_fafurion_hpmax（回復量區間），初始皆 0。
 * rollHeal 逐字搬移受擊回復判定：rate<=0 不擲骰回 0；
 * nextInt(1000) <= rate 才觸發（<= 含等號怪癖保留，實際機率
 * 比 rate/1000 多 1/1000），觸發先跑 onTrigger（封包副作用，
 * 時機與原碼相同：兩次擲骰之間）再擲 nextInt(max-min+1)+min。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcFafurionState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _elitePlateMail_Fafurion = 0;
	private int _fafurion_hpmin = 0;
	private int _fafurion_hpmax = 0;

	public void set_elitePlateMail_Fafurion(final int r, final int hpmin, final int hpmax) {
		_elitePlateMail_Fafurion = r;
		_fafurion_hpmin = hpmin;
		_fafurion_hpmax = hpmax;
	}

	public int get_elitePlateMail_Fafurion() {
		return _elitePlateMail_Fafurion;
	}

	public int get_fafurion_hpmin() {
		return _fafurion_hpmin;
	}

	public int get_fafurion_hpmax() {
		return _fafurion_hpmax;
	}

	/** 受擊回復擲骰（原 receiveDamage 內判定逐字搬移）。 */
	public int rollHeal(final Random random, final Runnable onTrigger) {
		int addhp = 0;
		if (_elitePlateMail_Fafurion > 0) {
			if (random.nextInt(1000) <= _elitePlateMail_Fafurion) {
				onTrigger.run();
				addhp = random.nextInt(_fafurion_hpmax - _fafurion_hpmin + 1) + _fafurion_hpmin;
			}
		}
		return addhp;
	}
}
