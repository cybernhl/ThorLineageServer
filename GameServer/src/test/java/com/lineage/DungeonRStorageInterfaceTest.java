package com.lineage;

import com.lineage.server.datatables.DungeonRTable;
import com.lineage.server.datatables.storage.DungeonRStorage;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * DungeonRStorageInterfaceTest singleton 介面邊界測試：DungeonRTable 實作 DungeonRStorage、get 入口不變、C_MoveChar 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class DungeonRStorageInterfaceTest {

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
		check("implements", DungeonRStorage.class.isAssignableFrom(DungeonRTable.class) ? 1 : 0, 1);
		check("getReturn", DungeonRTable.class.getDeclaredMethod("get").getReturnType() == DungeonRTable.class ? 1 : 0, 1);
		check("load", DungeonRStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("dg", DungeonRStorage.class.getDeclaredMethod("dg", int.class, int.class, int.class, L1PcInstance.class).getReturnType() == boolean.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("DungeonRStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("DungeonRStorageInterfaceTest PASS");
	}
}
