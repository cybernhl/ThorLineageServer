package com.lineage.server.datatables.storage;

import com.lineage.server.templates.L1MobSkill;

/**
 * MobSkillTable 的資料存取介面（實體拆解第一百九十八輪，
 * singleton 介面小步）：MobSkillTable 實作之，
 * getInstance() 入口與回傳型別不變；兩個實例方法與
 * 既有公開方法簽名逐字一致。
 */
public interface MobSkillStorage {

	boolean isInitialized();

	L1MobSkill getTemplate(final int id);
}
