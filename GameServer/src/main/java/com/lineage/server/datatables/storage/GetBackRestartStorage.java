package com.lineage.server.datatables.storage;

import com.lineage.server.templates.L1GetBackRestart;

/**
 * GetBackRestartTable 的資料存取介面（實體拆解第二百一十三輪，
 * singleton 介面小步）：GetBackRestartTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface GetBackRestartStorage {

	void load();

	void add(int area, int locx, int locy, int map);

	L1GetBackRestart getGetBackRestart(int mapid);

	L1GetBackRestart[] getGetBackRestartTableList();
}
