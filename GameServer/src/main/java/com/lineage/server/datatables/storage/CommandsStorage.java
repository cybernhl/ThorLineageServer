package com.lineage.server.datatables.storage;

import java.util.Collection;
import com.lineage.server.templates.L1Command;

/**
 * CommandsTable 的資料存取介面（實體拆解第二百二十一輪，
 * singleton 介面小步）：CommandsTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface CommandsStorage {

	void load();

	L1Command get(final String name);

	Collection<L1Command> getList();
}
