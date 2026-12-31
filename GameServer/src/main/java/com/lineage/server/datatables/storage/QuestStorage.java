package com.lineage.server.datatables.storage;

import java.util.HashMap;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.templates.L1Quest;
/**
 * QuestTable 的資料存取介面（實體拆解第二百三十六輪，
 * singleton 介面小步）：QuestTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface QuestStorage {

	void load();
	L1Quest getTemplate(final int id);
	HashMap<Integer, L1Quest> getList();
	int size();
	int levelQuest(final L1PcInstance pc, final int level);
}
