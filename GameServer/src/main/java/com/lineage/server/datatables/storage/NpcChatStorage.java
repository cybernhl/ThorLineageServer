package com.lineage.server.datatables.storage;

import java.util.Collection;
import com.lineage.server.templates.L1NpcChat;
/**
 * NpcChatTable 的資料存取介面（實體拆解第二百二十七輪，
 * singleton 介面小步）：NpcChatTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface NpcChatStorage {

	void load();

	L1NpcChat getTemplateAppearance(final int i);

	L1NpcChat getTemplateDead(final int i);

	L1NpcChat getTemplateHide(final int i);

	L1NpcChat getTemplateGameTime(final int i);

	Collection<L1NpcChat> all();

	L1NpcChat[] getAllGameTime();
}
