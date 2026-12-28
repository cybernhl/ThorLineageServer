package com.lineage.server.datatables.storage;

import java.util.ArrayList;

import com.william.CardUse;

/**
 * CardUseTalble 的資料存取介面（實體拆解第二百零一輪，
 * singleton 介面小步）：CardUseTalble 實作之（類名拼字
 * Talble 為既有怪癖不改），getInstance() 入口與回傳
 * 型別不變；getTemplate 與既有公開方法簽名逐字一致。
 */
public interface CardUseStorage {

	ArrayList<CardUse> getTemplate();
}
