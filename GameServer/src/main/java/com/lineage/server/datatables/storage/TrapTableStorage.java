package com.lineage.server.datatables.storage;

import com.lineage.server.templates.L1Trap;

/**
 * TrapTable 的資料存取介面（實體拆解第二百一十七輪，
 * singleton 介面小步）：TrapTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。名稱用 TrapTableStorage 以避開既有
 * 同 package 的 TrapStorage（欄位存取介面，未動）。
 */
public interface TrapTableStorage {

	void load();

	L1Trap getTemplate(final int id);
}
