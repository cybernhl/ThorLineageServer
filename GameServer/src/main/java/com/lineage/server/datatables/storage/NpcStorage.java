package com.lineage.server.datatables.storage;

import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.templates.L1Npc;
/**
 * NpcTable 的資料存取介面（實體拆解第二百三十五輪，
 * singleton 介面小步）：NpcTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface NpcStorage {

	void load();
	L1Npc getTemplate(final int id);
	String getNpcName(final int id);
	L1NpcInstance newNpcInstance(final int id);
	L1NpcInstance newNpcInstance(final L1Npc template);
	int findNpcIdByName(final String name);
	int findNpcIdByNameWithoutSpace(final String name);
}
