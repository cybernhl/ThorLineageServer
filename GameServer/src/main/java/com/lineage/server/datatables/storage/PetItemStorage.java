package com.lineage.server.datatables.storage;

import com.lineage.server.templates.L1PetItem;

/**
 * PetItemTable 的資料存取介面（實體拆解第二百三十一輪，
 * singleton 介面小步）：PetItemTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface PetItemStorage {

	void load();

	L1PetItem getTemplate(final int itemId);
}
