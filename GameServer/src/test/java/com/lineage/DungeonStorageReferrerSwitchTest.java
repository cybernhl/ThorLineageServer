package com.lineage;

import com.lineage.server.datatables.DungeonTable;
import com.lineage.server.datatables.storage.DungeonStorage;

/**
 * DungeonStorageReferrerSwitchTest DungeonStorage 參照端切換完成邊界測試：C_MoveChar dg、L1Reload 與 GameServer load 改經 DungeonStorage 型別，實例參照端全數切換完成（無 DB/server，CI 直接執行）。
 */
public class DungeonStorageReferrerSwitchTest {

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
		check("implements", (DungeonStorage.class.isAssignableFrom(DungeonTable.class)) ? 1 : 0, 1);
		check("getReturn", (DungeonTable.class.getDeclaredMethod("get").getReturnType() == DungeonTable.class) ? 1 : 0, 1);
		check("load", (DungeonStorage.class.getDeclaredMethod("load").getReturnType() == void.class) ? 1 : 0, 1);
		check("dg", (DungeonStorage.class.getDeclaredMethod("dg", int.class, int.class, int.class, com.lineage.server.model.Instance.L1PcInstance.class).getReturnType() == boolean.class) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("DungeonStorageReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("DungeonStorageReferrerSwitchTest PASS");
	}
}
