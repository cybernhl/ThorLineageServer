package com.lineage.server.model;

import java.io.Serializable;

/**
 * 暫時能力/成長計數零件（實體拆解第三十輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_advenHp（暫時增加的HP）、_advenMp（暫時增加
 * 的MP）、_highLevel（過去最高等級）、_bonusStats（升級點數
 * 使用次數）、_elixirStats（萬能藥使用次數），皆初始 0、
 * 原值存取無夾取（highLevel 只升不降的邏輯在呼叫端
 * levelUp 比較後 set，零件不強制）。舊方法一對一同名轉呼叫，
 * 外部讀寫者零改動；存檔讀寫仍經舊方法、不進零件；
 * 無同步。implements Serializable 以不破壞 L1Object 的
 * 序列化鏈。
 */
public final class PcAdvenStatsState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _advenHp; // 暫時增加的HP

	public int getAdvenHp() {
		return this._advenHp;
	}

	public void setAdvenHp(final int i) {
		this._advenHp = i;
	}

	private int _advenMp; // 暫時增加的MP

	public int getAdvenMp() {
		return this._advenMp;
	}

	public void setAdvenMp(final int i) {
		this._advenMp = i;
	}

	private int _highLevel; // 過去最高等級

	public int getHighLevel() {
		return this._highLevel;
	}

	public void setHighLevel(final int i) {
		this._highLevel = i;
	}

	private int _bonusStats; // 升級點數使用次數

	public int getBonusStats() {
		return this._bonusStats;
	}

	public void setBonusStats(final int i) {
		this._bonusStats = i;
	}

	private int _elixirStats; // 萬能藥使用次數

	public int getElixirStats() {
		return this._elixirStats;
	}

	public void setElixirStats(final int i) {
		this._elixirStats = i;
	}
}
