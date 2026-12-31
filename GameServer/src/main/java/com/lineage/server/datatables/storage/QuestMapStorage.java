package com.lineage.server.datatables.storage;

import java.util.Map;
/**
 * QuestMapTable 的資料存取介面（實體拆解第二百二十六輪，
 * singleton 介面小步）：QuestMapTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface QuestMapStorage {

	void load();

	boolean isQuestMap(final int mapid);

	int getTemplate(final int mapid);

	Integer getTime(final int mapid);

	Map<Integer, Integer> getList();
}
