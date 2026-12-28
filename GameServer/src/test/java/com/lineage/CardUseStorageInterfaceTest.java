package com.lineage;

import com.lineage.server.datatables.CardUseTalble;
import com.lineage.server.datatables.storage.CardUseStorage;

/**
 * CardUseStorageInterfaceTest singleton 介面邊界測試（無 DB/server，CI 直接執行）：CardUseTalble 實作 CardUseStorage、getInstance 入口回傳型別不變、getTemplate 簽名一致；Appraisal_Reel 首個參照端切換。
 */
public class CardUseStorageInterfaceTest {

	private static int failures = 0;

	private static void check(final String name, final long actual,
			final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected
					+ " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) throws Exception {
		check("implements", CardUseStorage.class.isAssignableFrom(CardUseTalble.class) ? 1 : 0, 1);
		check("getInstanceReturn", CardUseTalble.class.getDeclaredMethod("getInstance").getReturnType() == CardUseTalble.class ? 1 : 0, 1);
		check("getTemplate", CardUseStorage.class.getDeclaredMethod("getTemplate").getReturnType() == java.util.ArrayList.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("CardUseStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CardUseStorageInterfaceTest PASS");
	}
}
