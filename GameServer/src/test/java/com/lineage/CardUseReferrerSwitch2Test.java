package com.lineage;

import com.lineage.server.datatables.CardUseTalble;
import com.lineage.server.datatables.storage.CardUseStorage;

/**
 * CardUseReferrerSwitch2Test CardUseStorage 參照端切換完成邊界測試：L1ItemStatus getTemplate 改經 CardUseStorage 型別，實例參照端全數切換（guili 未用 import 保留未動）（無 DB/server，CI 直接執行）。
 */
public class CardUseReferrerSwitch2Test {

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
			System.out.println("CardUseReferrerSwitch2Test FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CardUseReferrerSwitch2Test PASS");
	}
}
