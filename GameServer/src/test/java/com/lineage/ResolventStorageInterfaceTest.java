package com.lineage;

import com.lineage.server.datatables.ResolventTable;
import com.lineage.server.datatables.storage.ResolventStorage;

/**
 * ResolventStorageInterfaceTest singleton 介面邊界測試：ResolventTable 實作 ResolventStorage、get 入口不變、Dissolution 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class ResolventStorageInterfaceTest {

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
		check("implements", ResolventStorage.class.isAssignableFrom(ResolventTable.class) ? 1 : 0, 1);
		check("getReturn", ResolventTable.class.getDeclaredMethod("get").getReturnType() == ResolventTable.class ? 1 : 0, 1);
		check("load", ResolventStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getCrystalCount", ResolventStorage.class.getDeclaredMethod("getCrystalCount", int.class).getReturnType() == int.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("ResolventStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ResolventStorageInterfaceTest PASS");
	}
}
