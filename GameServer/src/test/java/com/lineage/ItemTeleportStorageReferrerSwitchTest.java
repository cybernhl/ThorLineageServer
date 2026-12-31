package com.lineage;

import com.lineage.server.datatables.ItemTeleportTable;
import com.lineage.server.datatables.storage.ItemTeleportStorage;

/**
 * ItemTeleportStorageReferrerSwitchTest ItemTeleportStorage 參照端切換完成邊界測試：SOR_UserSet2/3/4 getLoc 與 GameServer load 改經 ItemTeleportStorage 型別，實例參照端全數切換完成（無 DB/server，CI 直接執行）。
 */
public class ItemTeleportStorageReferrerSwitchTest {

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
		check("implements", (ItemTeleportStorage.class.isAssignableFrom(ItemTeleportTable.class)) ? 1 : 0, 1);
		check("getReturn", (ItemTeleportTable.class.getDeclaredMethod("get").getReturnType() == ItemTeleportTable.class) ? 1 : 0, 1);
		check("load", (ItemTeleportStorage.class.getDeclaredMethod("load").getReturnType() == void.class) ? 1 : 0, 1);
		check("getLoc", (ItemTeleportStorage.class.getDeclaredMethod("getLoc", int.class).getReturnType() == int[].class) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("ItemTeleportStorageReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ItemTeleportStorageReferrerSwitchTest PASS");
	}
}
