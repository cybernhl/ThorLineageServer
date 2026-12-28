package com.lineage.server.datatables.storage;

import com.lineage.server.templates.L1MobGroup;

/**
 * MobGroupTable 的資料存取介面（實體拆解第二百一十六輪，
 * singleton 介面小步）：MobGroupTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface MobGroupStorage {

	void load();

	L1MobGroup getTemplate(final int mobGroupId);
}
