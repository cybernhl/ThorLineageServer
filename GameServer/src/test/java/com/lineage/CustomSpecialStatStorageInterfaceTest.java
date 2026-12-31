package com.lineage;

import com.lineage.server.datatables.CustomSpecialStatTable;
import com.lineage.server.datatables.storage.CustomSpecialStatStorage;

/**
 * CustomSpecialStatStorageInterfaceTest singleton 介面邊界測試：CustomSpecialStatTable 實作 CustomSpecialStatStorage、get 入口不變、CustomSpecialStat 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class CustomSpecialStatStorageInterfaceTest {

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
		check("implements", CustomSpecialStatStorage.class.isAssignableFrom(CustomSpecialStatTable.class) ? 1 : 0, 1);
		check("getReturn", CustomSpecialStatTable.class.getDeclaredMethod("get").getReturnType() == CustomSpecialStatTable.class ? 1 : 0, 1);
		check("load", CustomSpecialStatStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getSpecialDatas", CustomSpecialStatStorage.class.getDeclaredMethod("getSpecialDatas").getReturnType() == java.util.Map.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("CustomSpecialStatStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CustomSpecialStatStorageInterfaceTest PASS");
	}
}
