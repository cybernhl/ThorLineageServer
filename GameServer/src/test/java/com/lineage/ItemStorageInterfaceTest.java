package com.lineage;

import com.lineage.server.datatables.ItemTable;
import com.lineage.server.datatables.storage.ItemStorage;

/**
 * ItemStorageInterfaceTest singleton 介面邊界測試：ItemTable 實作 ItemStorage、get 入口不變、OnlineGiftSet 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class ItemStorageInterfaceTest {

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
		check("implements", ItemStorage.class.isAssignableFrom(ItemTable.class) ? 1 : 0, 1);
		check("getReturn", ItemTable.class.getDeclaredMethod("get").getReturnType() == ItemTable.class ? 1 : 0, 1);
		check("load", ItemStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("se_mode", ItemStorage.class.getDeclaredMethod("se_mode").getReturnType() == void.class ? 1 : 0, 1);
		check("getTemplate", ItemStorage.class.getDeclaredMethod("getTemplate", int.class).getReturnType() == com.lineage.server.templates.L1Item.class ? 1 : 0, 1);
		check("getTemplate", ItemStorage.class.getDeclaredMethod("getTemplate", String.class).getReturnType() == com.lineage.server.templates.L1Item.class ? 1 : 0, 1);
		check("createItem", ItemStorage.class.getDeclaredMethod("createItem", int.class).getReturnType() == com.lineage.server.model.Instance.L1ItemInstance.class ? 1 : 0, 1);
		check("findItemIdByName", ItemStorage.class.getDeclaredMethod("findItemIdByName", String.class).getReturnType() == int.class ? 1 : 0, 1);
		check("findItemIdByNameWithoutSpace", ItemStorage.class.getDeclaredMethod("findItemIdByNameWithoutSpace", String.class).getReturnType() == int.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("ItemStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ItemStorageInterfaceTest PASS");
	}
}
