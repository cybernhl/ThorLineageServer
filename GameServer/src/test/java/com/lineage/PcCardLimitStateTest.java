package com.lineage;

import com.lineage.server.model.PcCardLimitState;

/** PcCardLimitState 卡片/死亡不掉落限制邊界測試（無 DB/server，CI 直接執行）。 */
public class PcCardLimitStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcCardLimitState s = new PcCardLimitState();

		check("initCardUseCount", s.getCardUseCount(), 0);
		check("initExpNotLose", s.getExpNotLose(), 0);
		check("initItemNotLose", s.getItemNotLose(), 0);

		s.setCardUseCount(3);
		s.setExpNotLose(1);
		s.setItemNotLose(1);
		check("cardUseCount", s.getCardUseCount(), 3);
		check("expNotLose", s.getExpNotLose(), 1);
		check("itemNotLose", s.getItemNotLose(), 1);

		// 原值存取無夾取、各欄獨立
		s.setCardUseCount(-1);
		check("cardUseCountNegativeRaw", s.getCardUseCount(), -1);
		check("expIndependent", s.getExpNotLose(), 1);

		final PcCardLimitState other = new PcCardLimitState();
		check("instanceIndependent", other.getCardUseCount(), 0);
		check("instanceIndependentItem", other.getItemNotLose(), 0);

		if (failures > 0) {
			System.out.println("PcCardLimitStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcCardLimitStateTest PASS");
	}
}
