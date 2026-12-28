package com.lineage;

import com.lineage.server.datatables.ItemMsgTable;
import com.lineage.server.datatables.storage.ItemMsgStorage;

/**
 * ItemMsgStorageInterfaceTest singleton 介面邊界測試：ItemMsgTable 實作 ItemMsgStorage、get 入口不變、DropShare 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class ItemMsgStorageInterfaceTest {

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
		check("implements", ItemMsgStorage.class.isAssignableFrom(ItemMsgTable.class) ? 1 : 0, 1);
		check("getReturn", ItemMsgTable.class.getDeclaredMethod("get").getReturnType() == ItemMsgTable.class ? 1 : 0, 1);
		check("load", ItemMsgStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("contains", ItemMsgStorage.class.getDeclaredMethod("contains", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("ItemMsgStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ItemMsgStorageInterfaceTest PASS");
	}
}
