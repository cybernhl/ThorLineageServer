package com.lineage.server.datatables.storage;

/**
 * CharObjidTable 的資料存取介面（實體拆解第二百三十二輪，
 * singleton 介面小步）：CharObjidTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface CharObjidStorage {

	void load();
	void reChar(int objid, String char_name);
	void addChar(int objid, String char_name);
	String isChar(int objid);
	int charObjid(String char_name);
	void charRemove(String char_name);
	void addClan(int clan_id, String clan_name);
	boolean isClan(int clan_id);
	int clanObjid(String clan_name);
}
