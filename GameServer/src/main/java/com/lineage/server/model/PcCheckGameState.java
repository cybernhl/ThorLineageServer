package com.lineage.server.model;

import java.io.Serializable;

/**
 * 外掛檢測/BOSS 查詢零件（實體拆解第五十六輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：Chack_game（回答外掛檢測錯誤次數，初始 0，
 * 原值存取無夾取，Chack 拼字保留）、check_plugin_tick（初始 0；
 * setCheckPluginTick 無參數、寫入當下 currentTimeMillis）、
 * _BossSeachPage（BOSS 查詢頁碼，初始 0，Seach 拼字保留）。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcCheckGameState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int Chack_game = 0;

	public int getChack_game() {
		return Chack_game;
	}

	public void setChack_game(int chack_game) {
		Chack_game = chack_game;
	}

	private long check_plugin_tick = 0;

	public long getCheckPluginTick() {
		return this.check_plugin_tick;
	}

	public void setCheckPluginTick() {
		this.check_plugin_tick = System.currentTimeMillis();
	}

	private int _BossSeachPage = 0;

	public int getBossSeachPage() {
		return _BossSeachPage;
	}

	public void setBossSeachPage(int i) {
		_BossSeachPage = i;
	}
}
