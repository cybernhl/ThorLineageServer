package com.lineage;

import com.lineage.server.model.PcPrivateShopState;
import com.lineage.server.templates.L1PrivateShopBuyList;
import com.lineage.server.templates.L1PrivateShopSellList;

/** PcPrivateShopState 個人商店狀態邊界測試（無 DB/server，CI 直接執行）。 */
public class PcPrivateShopStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	private static void check(final String name, final boolean actual, final boolean expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcPrivateShopState s = new PcPrivateShopState();

		check("initSellSize", s.getSellList().size(), 0);
		check("initBuySize", s.getBuyList().size(), 0);
		check("initShopChatNull", s.getShopChat() == null, true);
		check("initPrivateShop", s.isPrivateShop(), false);
		check("initTrading", s.isTradingInPrivateShop(), false);
		check("initPartnersCount", s.getPartnersPrivateShopItemCount(), 0);

		// 清單回傳本體：外部增刪直接生效（既有行為鎖定）
		s.getSellList().add(new L1PrivateShopSellList());
		s.getSellList().add(new L1PrivateShopSellList());
		s.getBuyList().add(new L1PrivateShopBuyList());
		check("sellSize2", s.getSellList().size(), 2);
		check("buySize1", s.getBuyList().size(), 1);
		check("sameSellList", s.getSellList() == s.getSellList(), true);
		s.getSellList().clear();
		check("sellCleared", s.getSellList().size(), 0);
		check("buyIndependent", s.getBuyList().size(), 1);

		// shopChat 換參照不複製、回傳本體
		final byte[] chat = new byte[] { 1, 2, 3 };
		s.setShopChat(chat);
		check("shopChatSameRef", s.getShopChat() == chat, true);
		check("shopChatLen", s.getShopChat().length, 3);
		s.setShopChat(null);
		check("shopChatNullAgain", s.getShopChat() == null, true);

		s.setPrivateShop(true);
		s.setTradingInPrivateShop(true);
		s.setPartnersPrivateShopItemCount(5);
		check("privateShopOn", s.isPrivateShop(), true);
		check("tradingOn", s.isTradingInPrivateShop(), true);
		check("partnersCount", s.getPartnersPrivateShopItemCount(), 5);
		s.setPrivateShop(false);
		check("privateShopOff", s.isPrivateShop(), false);
		check("tradingIndependent", s.isTradingInPrivateShop(), true);
		// 原值存取無夾取
		s.setPartnersPrivateShopItemCount(-1);
		check("partnersNegative", s.getPartnersPrivateShopItemCount(), -1);

		if (failures > 0) {
			System.out.println("PcPrivateShopStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcPrivateShopStateTest PASS");
	}
}
