package com.lineage.server.model;

import java.io.Serializable;

/**
 * 業力/拒絕清單零件（實體拆解第七十一輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_karma（final L1Karma）、_excludingList
 * （final L1ExcludingList，人物訊息拒絕清單），每 Pc 一份、
 * 建立時機不變。addKarma 的 synchronized 鎖物件仍為同一
 * L1Karma 實例（鎖在零件內以 _karma 為鎖，語意不變）。
 * 型別未 implements Serializable 與原欄位相同，原樣保留
 * 不加 transient。舊方法一對一同名轉呼叫，外部介面零改動；
 * 不進 DB。implements Serializable 以不破壞序列化鏈。
 */
public final class PcKarmaExcludingState implements Serializable {

	private static final long serialVersionUID = 1L;

	private final L1Karma _karma = new L1Karma();

	private final L1ExcludingList _excludingList = new L1ExcludingList();

	public int getKarma() {
		return this._karma.get();
	}

	public void setKarma(final int i) {
		this._karma.set(i);
	}

	public void addKarma(final int i) {
		synchronized (this._karma) {
			this._karma.add(i);
		}
	}

	public int getKarmaLevel() {
		return this._karma.getLevel();
	}

	public int getKarmaPercent() {
		return this._karma.getPercent();
	}

	public L1ExcludingList getExcludingList() {
		return this._excludingList;
	}
}
