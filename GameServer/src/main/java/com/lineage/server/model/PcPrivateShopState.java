package com.lineage.server.model;

import java.io.Serializable;
import java.util.ArrayList;

import com.lineage.server.templates.L1PrivateShopBuyList;
import com.lineage.server.templates.L1PrivateShopSellList;

/**
 * 個人商店狀態零件（實體拆解第二十七輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_sellList（賣出物品清單）、_buyList（回收物品
 * 清單）、_shopChat（商店聊天 byte[]，初始 null）、
 * _isPrivateShop（商店模式）、_isTradingInPrivateShop（正在執行
 * 個人商店交易）、_partnersPrivateShopItemCount（出售物品種類
 * 數量）。怪癖原樣保留：getSellList/getBuyList/getShopChat
 * 回傳內部物件本體（呼叫端可直接增刪元素/改 byte 內容），
 * setShopChat 直接換參照不複製；登出清理仍由 L1PcInstance
 * 經 getSellList().clear() 等原路徑執行。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈
 * （清單元素型別與抽取前相同，序列化行為不變）。
 */
public final class PcPrivateShopState implements Serializable {

	private static final long serialVersionUID = 1L;

	// 賣出物品清單
	private ArrayList<L1PrivateShopSellList> _sellList = new ArrayList<L1PrivateShopSellList>();

	public ArrayList<L1PrivateShopSellList> getSellList() {
		return this._sellList;
	}

	// 回收物品清單
	private ArrayList<L1PrivateShopBuyList> _buyList = new ArrayList<L1PrivateShopBuyList>();

	public ArrayList<L1PrivateShopBuyList> getBuyList() {
		return this._buyList;
	}

	private byte[] _shopChat;

	public void setShopChat(final byte[] chat) {
		this._shopChat = chat;
	}

	public byte[] getShopChat() {
		return this._shopChat;
	}

	private boolean _isPrivateShop = false;

	public boolean isPrivateShop() {
		return this._isPrivateShop;
	}

	public void setPrivateShop(final boolean flag) {
		this._isPrivateShop = flag;
	}

	// 正在執行個人商店交易
	private boolean _isTradingInPrivateShop = false;

	public boolean isTradingInPrivateShop() {
		return this._isTradingInPrivateShop;
	}

	public void setTradingInPrivateShop(final boolean flag) {
		this._isTradingInPrivateShop = flag;
	}

	private int _partnersPrivateShopItemCount = 0; // 出售物品種類數量

	public int getPartnersPrivateShopItemCount() {
		return this._partnersPrivateShopItemCount;
	}

	public void setPartnersPrivateShopItemCount(final int i) {
		this._partnersPrivateShopItemCount = i;
	}
}
