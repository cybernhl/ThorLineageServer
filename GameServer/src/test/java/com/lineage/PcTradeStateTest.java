package com.lineage;

import com.lineage.server.model.PcTradeState;
import com.lineage.server.templates.L1TradeItem;

/** PcTradeState 交易狀態邊界測試（無 DB/server，CI 直接執行）。 */
public class PcTradeStateTest {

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
		final PcTradeState s = new PcTradeState();

		check("initTradeID", s.getTradeID(), 0);
		check("initTradeOk", s.getTradeOk(), false);
		check("initItemsSize", s.get_trade_items().size(), 0);

		s.setTradeID(12345);
		s.setTradeOk(true);
		check("tradeID", s.getTradeID(), 12345);
		check("tradeOk", s.getTradeOk(), true);

		// 上限 16：加滿 16 後第 17 個被擋（size==16 return）
		for (int i = 0; i < 16; i++) {
			s.add_trade_item(new L1TradeItem());
		}
		check("items16", s.get_trade_items().size(), 16);
		s.add_trade_item(new L1TradeItem());
		check("items17thBlocked", s.get_trade_items().size(), 16);

		// 清單回傳本體：可繞過上限直接加（既有行為鎖定）
		s.get_trade_items().add(new L1TradeItem());
		check("bypassLimit17", s.get_trade_items().size(), 17);
		// size 17 != 16：add_trade_item 不再擋（==16 判定怪癖鎖定）
		s.add_trade_item(new L1TradeItem());
		check("addAfterBypass18", s.get_trade_items().size(), 18);

		// get_trade_clear：tradeID 歸 0＋清單清空，不動 tradeOk
		s.get_trade_clear();
		check("clearTradeID", s.getTradeID(), 0);
		check("clearItems", s.get_trade_items().size(), 0);
		check("clearKeepsOk", s.getTradeOk(), true);

		s.setTradeOk(false);
		check("tradeOkOff", s.getTradeOk(), false);
		// 原值存取無夾取
		s.setTradeID(-1);
		check("tradeIDNegative", s.getTradeID(), -1);

		if (failures > 0) {
			System.out.println("PcTradeStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcTradeStateTest PASS");
	}
}
