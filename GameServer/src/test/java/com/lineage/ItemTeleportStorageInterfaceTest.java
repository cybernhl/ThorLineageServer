package com.lineage;

import com.lineage.server.datatables.ItemTeleportTable;
import com.lineage.server.datatables.storage.ItemTeleportStorage;

/**
 * ItemTeleportStorageInterfaceTest singleton 介面邊界測試：ItemTeleportTable 實作 ItemTeleportStorage、get 入口不變、SOR_UserSet 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class ItemTeleportStorageInterfaceTest {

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
		check("implements", ItemTeleportStorage.class.isAssignableFrom(ItemTeleportTable.class) ? 1 : 0, 1);
		check("getReturn", ItemTeleportTable.class.getDeclaredMethod("get").getReturnType() == ItemTeleportTable.class ? 1 : 0, 1);
		check("load", ItemTeleportStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getLoc", ItemTeleportStorage.class.getDeclaredMethod("getLoc", int.class).getReturnType() == int[].class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("ItemTeleportStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ItemTeleportStorageInterfaceTest PASS");
	}
}
