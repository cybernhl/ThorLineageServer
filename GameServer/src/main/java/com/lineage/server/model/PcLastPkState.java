package com.lineage.server.model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * 最終 PK 時間零件（實體拆解第四十八輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_lastPk、_lastPkForElf，初始皆 null，
 * 參照原樣存取不複製。isWanted/isWantedForElf 逐字搬移
 * 到期判定：null 回 false；超過門檻（一般 > 1 小時、
 * 精靈 > 24 小時，嚴格大於、恰等於門檻仍算手配中）時
 * 清除為 null 並回 false；now 由呼叫端傳入。
 * 無參數 setLastPk()/setLastPkForElf() 設為現在時刻原樣保留。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcLastPkState implements Serializable {

	private static final long serialVersionUID = 1L;

	private Timestamp _lastPk;

	public Timestamp getLastPk() {
		return this._lastPk;
	}

	public void setLastPk(final Timestamp time) {
		this._lastPk = time;
	}

	public void setLastPk() {
		this._lastPk = new Timestamp(System.currentTimeMillis());
	}

	/** 手配中判定；超過 1 小時清除並回 false。 */
	public boolean isWanted(final long now) {
		if (this._lastPk == null) {
			return false;
		} else if (now - this._lastPk.getTime() > 1 * 3600 * 1000) {
			this.setLastPk(null);
			return false;
		}
		return true;
	}

	private Timestamp _lastPkForElf;

	public Timestamp getLastPkForElf() {
		return this._lastPkForElf;
	}

	public void setLastPkForElf(final Timestamp time) {
		this._lastPkForElf = time;
	}

	public void setLastPkForElf() {
		this._lastPkForElf = new Timestamp(System.currentTimeMillis());
	}

	/** 精靈手配中判定；超過 24 小時清除並回 false。 */
	public boolean isWantedForElf(final long now) {
		if (this._lastPkForElf == null) {
			return false;
		} else if (now - this._lastPkForElf.getTime() > 24 * 3600 * 1000) {
			this.setLastPkForElf(null);
			return false;
		}
		return true;
	}
}
