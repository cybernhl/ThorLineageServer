package com.lineage;

import com.lineage.server.datatables.MapExpTable;
import com.lineage.server.datatables.storage.MapExpStorage;

/**
 * MapExpStorageInterfaceTest singleton 介面邊界測試：MapExpTable 實作 MapExpStorage、get 入口不變、CalcExp 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class MapExpStorageInterfaceTest {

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
		check("implements", MapExpStorage.class.isAssignableFrom(MapExpTable.class) ? 1 : 0, 1);
		check("getReturn", MapExpTable.class.getDeclaredMethod("get").getReturnType() == MapExpTable.class ? 1 : 0, 1);
		check("load", MapExpStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("get_level", MapExpStorage.class.getDeclaredMethod("get_level", int.class, int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("get_exp", MapExpStorage.class.getDeclaredMethod("get_exp", int.class).getReturnType() == Double.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("MapExpStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("MapExpStorageInterfaceTest PASS");
	}
}
