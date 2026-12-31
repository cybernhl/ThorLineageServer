package com.lineage;

import com.lineage.server.datatables.CustomAttachStatTable;
import com.lineage.server.datatables.storage.CustomAttachStatStorage;

/**
 * CustomAttachStatStorageInterfaceTest singleton 介面邊界測試：CustomAttachStatTable 實作 CustomAttachStatStorage、get 入口不變、CustomArmorAttachStat 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class CustomAttachStatStorageInterfaceTest {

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
		check("implements", CustomAttachStatStorage.class.isAssignableFrom(CustomAttachStatTable.class) ? 1 : 0, 1);
		check("getReturn", CustomAttachStatTable.class.getDeclaredMethod("get").getReturnType() == CustomAttachStatTable.class ? 1 : 0, 1);
		check("load", CustomAttachStatStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getWeaponDatas", CustomAttachStatStorage.class.getDeclaredMethod("getWeaponDatas").getReturnType() == java.util.Map.class ? 1 : 0, 1);
		check("getArmorDatas", CustomAttachStatStorage.class.getDeclaredMethod("getArmorDatas").getReturnType() == java.util.Map.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("CustomAttachStatStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CustomAttachStatStorageInterfaceTest PASS");
	}
}
