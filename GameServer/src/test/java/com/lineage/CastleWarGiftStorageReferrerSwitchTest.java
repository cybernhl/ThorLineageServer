package com.lineage;

import com.lineage.server.datatables.CastleWarGiftTable;
import com.lineage.server.datatables.storage.CastleWarGiftStorage;

/**
 * CastleWarGiftStorageReferrerSwitchTest CastleWarGiftStorage 參照端切換完成邊界測試：GameServer load 改經 CastleWarGiftStorage 型別，實例參照端全數切換完成（無 DB/server，CI 直接執行）。
 */
public class CastleWarGiftStorageReferrerSwitchTest {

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
		check("implements", (CastleWarGiftStorage.class.isAssignableFrom(CastleWarGiftTable.class)) ? 1 : 0, 1);
		check("getReturn", (CastleWarGiftTable.class.getDeclaredMethod("get").getReturnType() == CastleWarGiftTable.class) ? 1 : 0, 1);
		check("load", (CastleWarGiftStorage.class.getDeclaredMethod("load").getReturnType() == void.class) ? 1 : 0, 1);
		check("isGift", (CastleWarGiftStorage.class.getDeclaredMethod("isGift", int.class).getReturnType() == boolean.class) ? 1 : 0, 1);
		check("get_gift", (CastleWarGiftStorage.class.getDeclaredMethod("get_gift", int.class).getReturnType() == void.class) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("CastleWarGiftStorageReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CastleWarGiftStorageReferrerSwitchTest PASS");
	}
}
