package com.lineage;

import com.lineage.server.datatables.DoorSpawnTable;
import com.lineage.server.datatables.storage.DoorSpawnStorage;

/**
 * DoorSpawnStorageInterfaceTest singleton 介面邊界測試：DoorSpawnTable 實作 DoorSpawnStorage、get 入口不變、L1CrownInstance 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class DoorSpawnStorageInterfaceTest {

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
		check("implements", DoorSpawnStorage.class.isAssignableFrom(DoorSpawnTable.class) ? 1 : 0, 1);
		check("getReturn", DoorSpawnTable.class.getDeclaredMethod("get").getReturnType() == DoorSpawnTable.class ? 1 : 0, 1);
		check("load", DoorSpawnStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getDoorList", DoorSpawnStorage.class.getDeclaredMethod("getDoorList").getReturnType() == com.lineage.server.model.Instance.L1DoorInstance[].class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("DoorSpawnStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("DoorSpawnStorageInterfaceTest PASS");
	}
}
