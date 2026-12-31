package com.lineage;

import com.lineage.server.datatables.ArmorSetTable;
import com.lineage.server.datatables.storage.ArmorSetStorage;

/**
 * ArmorSetStorageInterfaceTest singleton 介面邊界測試：ArmorSetTable 實作 ArmorSetStorage、get 入口不變、ArmorSet 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class ArmorSetStorageInterfaceTest {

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
		check("implements", ArmorSetStorage.class.isAssignableFrom(ArmorSetTable.class) ? 1 : 0, 1);
		check("getReturn", ArmorSetTable.class.getDeclaredMethod("get").getReturnType() == ArmorSetTable.class ? 1 : 0, 1);
		check("load", ArmorSetStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getAllList", ArmorSetStorage.class.getDeclaredMethod("getAllList").getReturnType() == com.lineage.server.templates.L1ArmorSets[].class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("ArmorSetStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ArmorSetStorageInterfaceTest PASS");
	}
}
