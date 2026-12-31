package com.lineage.server.datatables.storage;

import java.util.HashMap;
import com.lineage.server.templates.L1Doll;
/**
 * DollPowerTable 的資料存取介面（實體拆解第二百三十三輪，
 * singleton 介面小步）：DollPowerTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface DollPowerStorage {

	void load();
	L1Doll get_type(int key);
	HashMap<Integer, L1Doll> map();
}
