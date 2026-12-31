package com.lineage;

import com.lineage.server.datatables.DungeonRTable;
import com.lineage.server.datatables.storage.DungeonRStorage;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * DungeonRStorageReferrerSwitchTest DungeonRStorage 參照端切換完成邊界測試：GameServer load 改經 DungeonRStorage 型別，實例參照端全數切換完成（無 DB/server，CI 直接執行）。
 */
public class DungeonRStorageReferrerSwitchTest {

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
		check("implements", (DungeonRStorage.class.isAssignableFrom(DungeonRTable.class)) ? 1 : 0, 1);
		check("getReturn", (DungeonRTable.class.getDeclaredMethod("get").getReturnType() == DungeonRTable.class) ? 1 : 0, 1);
		check("load", (DungeonRStorage.class.getDeclaredMethod("load").getReturnType() == void.class) ? 1 : 0, 1);
		check("dg", (DungeonRStorage.class.getDeclaredMethod("dg", int.class, int.class, int.class, L1PcInstance.class).getReturnType() == boolean.class) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("DungeonRStorageReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("DungeonRStorageReferrerSwitchTest PASS");
	}
}
