package com.lineage.server.datatables.storage;

import com.lineage.server.templates.L1SkillItem;
/**
 * SkillsItemTable 的資料存取介面（實體拆解第二百三十七輪，
 * singleton 介面小步）：SkillsItemTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface SkillsItemStorage {

	void load();
	L1SkillItem getTemplate(final int i);
}
