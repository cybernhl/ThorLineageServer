package com.lineage.server.datatables.storage;

import com.lineage.server.templates.L1PetType;

/**
 * PetTypeTable 的資料存取介面（實體拆解第一百九十七輪，
 * singleton 介面小步）：PetTypeTable 實作之，load()／
 * getInstance() 靜態入口與回傳型別不變；兩個實例方法
 * 與既有公開方法簽名逐字一致。
 */
public interface PetTypeStorage {

	L1PetType get(final int baseNpcId);

	boolean isNameDefault(final String name);
}
