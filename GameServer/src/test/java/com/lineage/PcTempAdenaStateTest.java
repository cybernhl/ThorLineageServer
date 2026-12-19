package com.lineage;

import com.lineage.server.model.PcTempAdenaState;

/** PcTempAdenaState 商店貨幣暫存邊界測試（無 DB/server，CI 直接執行）。 */
public class PcTempAdenaStateTest {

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
		final PcTempAdenaState s = new PcTempAdenaState();

		check("initTempAdena", s.get_temp_adena(), 0);
		check("initShopRecord", s.getShopAdenaRecord(), 0);

		s.set_temp_adena(40308);
		s.setShopAdenaRecord(1234567890123L);
		check("tempAdena", s.get_temp_adena(), 40308);
		check("shopRecord", s.getShopAdenaRecord(), 1234567890123L);

		// 原值存取無夾取、兩欄獨立
		s.set_temp_adena(-1);
		check("tempAdenaNegativeRaw", s.get_temp_adena(), -1);
		check("shopRecordIndependent", s.getShopAdenaRecord(), 1234567890123L);
		s.setShopAdenaRecord(-5L);
		check("shopRecordNegativeRaw", s.getShopAdenaRecord(), -5L);

		final PcTempAdenaState other = new PcTempAdenaState();
		check("instanceIndependent", other.get_temp_adena(), 0);
		check("instanceIndependentRecord", other.getShopAdenaRecord(), 0);

		if (failures > 0) {
			System.out.println("PcTempAdenaStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcTempAdenaStateTest PASS");
	}
}
