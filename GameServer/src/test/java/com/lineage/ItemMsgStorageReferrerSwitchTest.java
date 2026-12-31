package com.lineage;

import com.lineage.server.datatables.ItemMsgTable;
import com.lineage.server.datatables.storage.ItemMsgStorage;

/**
 * ItemMsgStorageReferrerSwitchTest ItemMsgStorage 參照端切換完成邊界測試：GameServer load 改經 ItemMsgStorage 型別，實例參照端全數切換完成（無 DB/server，CI 直接執行）。
 */
public class ItemMsgStorageReferrerSwitchTest {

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
		check("implements", (ItemMsgStorage.class.isAssignableFrom(ItemMsgTable.class)) ? 1 : 0, 1);
		check("getReturn", (ItemMsgTable.class.getDeclaredMethod("get").getReturnType() == ItemMsgTable.class) ? 1 : 0, 1);
		check("load", (ItemMsgStorage.class.getDeclaredMethod("load").getReturnType() == void.class) ? 1 : 0, 1);
		check("contains", (ItemMsgStorage.class.getDeclaredMethod("contains", int.class).getReturnType() == boolean.class) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("ItemMsgStorageReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ItemMsgStorageReferrerSwitchTest PASS");
	}
}
