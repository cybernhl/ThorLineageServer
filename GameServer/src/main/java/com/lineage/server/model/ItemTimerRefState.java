package com.lineage.server.model;

import java.io.Serializable;
import java.util.TimerTask;

import com.lineage.server.datatables.CustomAttachStatTable;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * 物品計時/鑲嵌參照零件（實體拆解第一百二十六輪自
 * L1ItemInstance 抽出）：強化時間軸旗標 _isRunning、
 * 計時器 _timer（原 EnchantTimer 內部類別以 TimerTask
 * 型別持有）、持有者 _pc、鑲嵌屬性 custom_attach_stat。
 * 初始 false/null、參照原值不複製；排程/cancel/到期
 * 副作用與 isRunning() 以 _timer!=null 判定的怪癖留
 * 呼叫端。非 Serializable 型別不加 transient、比照
 * 原欄位原樣保留。每物品一份，外部介面零改動。
 */
public final class ItemTimerRefState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean _isRunning = false;

	private TimerTask _timer;

	private L1PcInstance _pc;

	private CustomAttachStatTable.CustomAttachStat _attachStat;

	public boolean isRunning() {
		return this._isRunning;
	}

	public void setRunning(final boolean running) {
		this._isRunning = running;
	}

	public TimerTask getTimer() {
		return this._timer;
	}

	public void setTimer(final TimerTask timer) {
		this._timer = timer;
	}

	public L1PcInstance getPc() {
		return this._pc;
	}

	public void setPc(final L1PcInstance pc) {
		this._pc = pc;
	}

	public CustomAttachStatTable.CustomAttachStat getAttachStat() {
		return this._attachStat;
	}

	public void setAttachStat(
			final CustomAttachStatTable.CustomAttachStat attachStat) {
		this._attachStat = attachStat;
	}
}
