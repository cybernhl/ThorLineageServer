package com.lineage.server.model;

import java.io.Serializable;

/**
 * 怪物掉落查詢狀態零件（實體拆解第三十六輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：mobdrop_list（掉落清單，初始 null）、
 * mobdropIndex（頁碼，初始 0）、drop_monster_name/hp（初始 null）、
 * drop_monster_max_index（初始 0）。怪癖保留：setMobDropList
 * 先把頁碼歸 0 再換清單參照（不複製）；getMobDropPageSize 為
 * length/10 整除（清單 null 時 NPE 照舊）；mobDropPage 組
 * 12 格陣列（名稱＋10 筆＋HP），越界照舊拋例外；封包留呼叫端。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcMobDropState implements Serializable {

	private static final long serialVersionUID = 1L;

	private String[] mobdrop_list;
	private int mobdropIndex = 0;
	private String drop_monster_name;
	private String drop_monster_hp;
	private int drop_monster_max_index;

	public void setDropMonsterMaxIndex(final int index) {
		this.drop_monster_max_index = index;
	}

	public int getDropMonsterMaxIndex() {
		return this.drop_monster_max_index;
	}

	public void setMonsterDropData(final String name, final String hp) {
		this.drop_monster_name = name;
		this.drop_monster_hp = hp;
	}

	public void setMobDropList(final String[] mobdrop_list) {
		mobdropIndex = 0;
		this.mobdrop_list = mobdrop_list;
	}

	public final int getMobDropPageSize() {
		return this.mobdrop_list.length / 10;
	}

	public void setMobdropIndex(final int index) {
		this.mobdropIndex = index;
	}

	public int getMobdropIndex() {
		return mobdropIndex;
	}

	/** 組一頁掉落陣列（原 showMobDropPage 的純邏輯部分）。 */
	public String[] mobDropPage() {
		final String[] mobDrop = new String[] {drop_monster_name, "", "", "", "", "", "", "", "", "", "", drop_monster_hp};
		for (int i = 0; i < 10; i++) {
			mobDrop[i + 1] = this.mobdrop_list[(getMobdropIndex() * 10) + i];
		}
		return mobDrop;
	}
}
