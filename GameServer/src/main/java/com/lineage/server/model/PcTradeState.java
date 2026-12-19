package com.lineage.server.model;

import java.io.Serializable;
import java.util.ArrayList;

import com.lineage.server.templates.L1TradeItem;

/**
 * 交易狀態零件（實體拆解第二十八輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_tradeID（交易對象 objid，初始 0）、
 * _tradeOk（交易確認，初始 false）、_trade_items（交易物品
 * 暫存清單）。怪癖原樣保留：add_trade_item 在 size==16 時
 * 直接 return 不加入（超過 16 後 size 不再等於 16 的路徑
 * 不存在，因加入只經此方法；但 get_trade_items 回傳清單
 * 本體，呼叫端可繞過上限直接增刪）；get_trade_clear 名 get
 * 實清理：_tradeID 歸 0＋清單 clear，但不動 _tradeOk。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈
 * （清單元素型別與抽取前相同，序列化行為不變）。
 */
public final class PcTradeState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _tradeID;

	public int getTradeID() {
		return this._tradeID;
	}

	public void setTradeID(final int tradeID) {
		this._tradeID = tradeID;
	}

	private boolean _tradeOk;

	public void setTradeOk(final boolean tradeOk) {
		this._tradeOk = tradeOk;
	}

	public boolean getTradeOk() {
		return this._tradeOk;
	}

	// 交易物品暫存
	private ArrayList<L1TradeItem> _trade_items = new ArrayList<L1TradeItem>();

	public void add_trade_item(L1TradeItem info) {
		if (_trade_items.size() == 16) {
			return;
		}
		_trade_items.add(info);
	}

	public ArrayList<L1TradeItem> get_trade_items() {
		return _trade_items;
	}

	public void get_trade_clear() {
		_tradeID = 0;
		_trade_items.clear();
	}
}
