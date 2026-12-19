package com.lineage.server.model;

import java.io.Serializable;

/**
 * Lawful/EXP 變更追蹤狀態零件（實體拆解第四十一輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_old_lawful（原始 Lawful）、_old_exp（原始 EXP），
 * 初始皆 0。markLawfulChanged/markExpChanged 逐字搬移
 * onChangeLawful/onChangeExp 的比對＋更新：與舊值不同才更新
 * 並回 true，相同回 false 且不動；封包與後續判定留呼叫端。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcChangeTrackState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _old_lawful;

	public int getLawfulo() {
		return _old_lawful;
	}

	/** Lawful 是否變更；變更時更新舊值並回 true。 */
	public boolean markLawfulChanged(final int lawful) {
		if (_old_lawful != lawful) {
			_old_lawful = lawful;
			return true;
		}
		return false;
	}

	private long _old_exp;

	public long getExpo() {
		return _old_exp;
	}

	/** EXP 是否變更；變更時更新舊值並回 true。 */
	public boolean markExpChanged(final long exp) {
		if (_old_exp != exp) {
			_old_exp = exp;
			return true;
		}
		return false;
	}
}
