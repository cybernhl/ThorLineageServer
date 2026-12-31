package com.lineage;

import com.lineage.server.datatables.ResolventTable;
import com.lineage.server.datatables.storage.ResolventStorage;

/**
 * ResolventStorageReferrerSwitchTest ResolventStorage 參照端切換完成邊界測試：GameServer load 改經 ResolventStorage 型別，實例參照端全數切換完成（無 DB/server，CI 直接執行）。
 */
public class ResolventStorageReferrerSwitchTest {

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
		check("implements", (ResolventStorage.class.isAssignableFrom(ResolventTable.class)) ? 1 : 0, 1);
		check("getReturn", (ResolventTable.class.getDeclaredMethod("get").getReturnType() == ResolventTable.class) ? 1 : 0, 1);
		check("load", (ResolventStorage.class.getDeclaredMethod("load").getReturnType() == void.class) ? 1 : 0, 1);
		check("getCrystalCount", (ResolventStorage.class.getDeclaredMethod("getCrystalCount", int.class).getReturnType() == int.class) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("ResolventStorageReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ResolventStorageReferrerSwitchTest PASS");
	}
}
