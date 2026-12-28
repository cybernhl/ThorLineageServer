package com.lineage.server.datatables.storage;

import java.util.Collection;

import com.lineage.server.model.L1UltimateBattle;

/**
 * UBTable 的資料存取介面（實體拆解第二百輪，singleton
 * 介面小步）：UBTable 實作之，getInstance() 入口與
 * 回傳型別不變；五個實例方法與既有公開方法簽名逐字
 * 一致（與 UBSpawnTable 的 UBSpawnStorage 為不同表）。
 */
public interface UBStorage {

	void load();

	L1UltimateBattle getUb(final int ubId);

	Collection<L1UltimateBattle> getAllUb();

	L1UltimateBattle getUbForNpcId(final int npcId);

	int getMaxPattern(final int ubId);
}
