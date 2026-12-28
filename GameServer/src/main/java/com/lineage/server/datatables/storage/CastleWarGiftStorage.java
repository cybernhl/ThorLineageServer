package com.lineage.server.datatables.storage;

/**
 * CastleWarGiftTable 的資料存取介面（實體拆解第二百一十輪，
 * singleton 介面小步）：CastleWarGiftTable 實作之，get()
 * 入口與回傳型別不變；三個實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface CastleWarGiftStorage {

	void load();

	boolean isGift(final int key);

	void get_gift(final int key);
}
