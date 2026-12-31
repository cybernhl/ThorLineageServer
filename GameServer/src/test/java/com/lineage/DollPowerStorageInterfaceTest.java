package com.lineage;

import com.lineage.server.datatables.DollPowerTable;
import com.lineage.server.datatables.storage.DollPowerStorage;

/**
 * DollPowerStorageInterfaceTest singleton 介面邊界測試：DollPowerTable 實作 DollPowerStorage、get 入口不變、DollSolution 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class DollPowerStorageInterfaceTest {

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
		check("implements", DollPowerStorage.class.isAssignableFrom(DollPowerTable.class) ? 1 : 0, 1);
		check("getReturn", DollPowerTable.class.getDeclaredMethod("get").getReturnType() == DollPowerTable.class ? 1 : 0, 1);
		check("load", DollPowerStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("get_type", DollPowerStorage.class.getDeclaredMethod("get_type", int.class).getReturnType() == com.lineage.server.templates.L1Doll.class ? 1 : 0, 1);
		check("map", DollPowerStorage.class.getDeclaredMethod("map").getReturnType() == java.util.HashMap.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("DollPowerStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("DollPowerStorageInterfaceTest PASS");
	}
}
