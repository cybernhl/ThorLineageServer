package com.lineage.server.datatables.storage;

import java.util.Map;

/**
 * NpcScoreTable 的資料存取介面（實體拆解第二百一十八輪，
 * singleton 介面小步）：NpcScoreTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface NpcScoreStorage {

	void load();

	Map<Integer, Integer> get_scoreList();

	int get_score(final int npcid);
}
