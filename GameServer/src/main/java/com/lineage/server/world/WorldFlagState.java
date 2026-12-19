package com.lineage.server.world;

/**
 * 世界旗標零件（實體拆解第八十輪自 World 抽出）。欄位原樣
 * 搬移：_weather（初始 4，不驗範圍）、_worldChatEnabled
 * （初始 true；set_worldChatElabled/isWorldChatElabled 拼字
 * 原樣保留）、_processingContributionTotal（初始 false），
 * 皆原值存取。World 為 singleton，零件隨 World 一份。
 * 舊方法一對一同名轉呼叫，外部介面零改動；不進 DB。
 */
public final class WorldFlagState {

	private int _weather = 4;

	private boolean _worldChatEnabled = true;

	private boolean _processingContributionTotal = false;

	public void setWeather(final int weather) {
		this._weather = weather;
	}

	public int getWeather() {
		return this._weather;
	}

	public void set_worldChatElabled(final boolean flag) {
		this._worldChatEnabled = flag;
	}

	public boolean isWorldChatElabled() {
		return this._worldChatEnabled;
	}

	public void setProcessingContributionTotal(final boolean flag) {
		this._processingContributionTotal = flag;
	}

	public boolean isProcessingContributionTotal() {
		return this._processingContributionTotal;
	}
}
