package com.lineage.server.model;

import java.io.Serializable;

/**
 * 隱身延遲計數零件（實體拆解第五十八輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：invisDelayCounter（初始 0，累加原值無夾取，
 * 可累加成負值）；isInvisDelay 沿用 PcSkillCooldownRules
 * .invisDelayActive 判定（counter > 0，恰 0 為 false）。
 * 同步 monitor（_invisTimerMonitor）與排程留在 L1PcInstance，
 * addInvisDelayCounter 舊方法仍在 synchronized 內轉呼叫，
 * 讀取 isInvisDelay 原本即無同步，一併保留。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcInvisDelayState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int invisDelayCounter = 0;

	public boolean isInvisDelay() {
		return PcSkillCooldownRules.invisDelayActive(this.invisDelayCounter);
	}

	public void addInvisDelayCounter(final int counter) {
		this.invisDelayCounter += counter;
	}
}
