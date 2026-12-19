package com.lineage.server.model;

import java.io.Serializable;

/**
 * Boss/PVP 傷害紀錄狀態零件（實體拆解第三十七輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：bossDmg、pvpDmg（初始 0）。怪癖保留：
 * addBossDmg 名 add 實賦值（覆蓋不累加）、addPVPDmg 才累加，
 * 兩者不對稱不擅自統一；統計/結算判定留呼叫端。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcDamageRecordState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int bossDmg = 0;

	public void addBossDmg(final int i) {
		this.bossDmg = i;
	}

	public final int getBossDmg() {
		return this.bossDmg;
	}

	private int pvpDmg = 0;

	public void addPVPDmg(final int i) {
		this.pvpDmg += i;
	}

	public final int getPVPDmg() {
		return this.pvpDmg;
	}
}
