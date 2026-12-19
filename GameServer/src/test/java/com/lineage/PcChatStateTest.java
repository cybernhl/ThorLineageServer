package com.lineage;

import com.lineage.server.model.PcChatState;

/** PcChatState 聊天接收/洗畫面檢查邊界測試（無 DB/server，CI 直接執行）。 */
public class PcChatStateTest {

	private static int failures = 0;

	private static void check(final String name, final boolean actual, final boolean expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcChatState c = new PcChatState();

		check("initWhisper", c.isCanWhisper(), true);
		check("initTrade", c.isShowTradeChat(), true);
		check("initWorld", c.isShowWorldChat(), true);
		c.setCanWhisper(false);
		c.setShowTradeChat(false);
		c.setShowWorldChat(false);
		check("whisperOff", c.isCanWhisper(), false);
		check("tradeOff", c.isShowTradeChat(), false);
		check("worldOff", c.isShowWorldChat(), false);
		c.setCanWhisper(true);
		check("whisperOn", c.isCanWhisper(), true);
		check("tradeStillOff", c.isShowTradeChat(), false);

		// 洗畫面：2 秒內連續第 4 次（count>=3）觸發禁言
		final PcChatState g = new PcChatState();
		check("chat1", g.checkInterval(10000), false);
		check("chat2", g.checkInterval(10100), false);
		check("chat3", g.checkInterval(10200), false);
		check("chat4Prohibit", g.checkInterval(10300), true);
		// 禁言後 count=1、time=0：下一次間隔巨大走重置，不觸發
		check("afterProhibitReset", g.checkInterval(10400), false);
		check("afterResetFirst", g.checkInterval(10500), false);

		// 間隔恰 2000 不重置（>2000 才重置）、2001 重置且本次不計數
		final PcChatState h = new PcChatState();
		check("h1", h.checkInterval(0), false);
		check("hInterval2000Counts", h.checkInterval(2000), false);
		check("h3", h.checkInterval(2100), false);
		check("h4Prohibit", h.checkInterval(2200), true);

		final PcChatState k = new PcChatState();
		check("k1", k.checkInterval(1000), false);
		check("kInterval2001Reset", k.checkInterval(3001), false);
		// 重置後 count=0：接下來要再 4 次才觸發
		check("k2", k.checkInterval(3100), false);
		check("k3", k.checkInterval(3200), false);
		check("k4", k.checkInterval(3300), false);
		check("k5Prohibit", k.checkInterval(3400), true);

		if (failures > 0) {
			System.out.println("PcChatStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcChatStateTest PASS");
	}
}
