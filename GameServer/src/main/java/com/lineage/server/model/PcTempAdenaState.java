package com.lineage.server.model;

import java.io.Serializable;

/**
 * 商店貨幣暫存狀態零件（實體拆解第三十四輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_temp_adena（本次使用貨幣類型，初始 0）、
 * _shopAdenaRecord（商店金幣紀錄，初始 0），原值存取無夾取；
 * 商店交易流程留呼叫端。舊方法一對一同名轉呼叫，
 * 外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcTempAdenaState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _temp_adena = 0;// 本次使用貨幣類型

	public void set_temp_adena(int itemid) {
		_temp_adena = itemid;
	}

	public int get_temp_adena() {
		return _temp_adena;
	}

	private long _shopAdenaRecord;

	public final long getShopAdenaRecord() {
		return _shopAdenaRecord;
	}

	public final void setShopAdenaRecord(final long i) {
		_shopAdenaRecord = i;
	}
}
