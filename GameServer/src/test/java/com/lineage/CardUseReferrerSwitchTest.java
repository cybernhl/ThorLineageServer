package com.lineage;

import com.lineage.server.datatables.CardUseTalble;
import com.lineage.server.datatables.storage.CardUseStorage;

/**
 * CardUseReferrerSwitchTest CardUseStorage 參照端續切邊界測試：CardSet 四處 getTemplate 改經 CardUseStorage 型別（無 DB/server，CI 直接執行）。
 */
public class CardUseReferrerSwitchTest {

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
			System.out.println("CardUseReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CardUseReferrerSwitchTest PASS");
	}
}
