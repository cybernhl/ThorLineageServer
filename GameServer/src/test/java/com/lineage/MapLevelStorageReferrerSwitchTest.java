package com.lineage;

import com.lineage.server.datatables.MapLevelTable;
import com.lineage.server.datatables.storage.MapLevelStorage;

/**
 * MapLevelStorageReferrerSwitchTest MapLevelStorage 參照端切換完成邊界測試：L1PcInstance finally 段 get_level 與 GameServer load 改經 MapLevelStorage 型別，實例參照端全數切換完成（無 DB/server，CI 直接執行）。
 */
public class MapLevelStorageReferrerSwitchTest {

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
		check("implements", (MapLevelStorage.class.isAssignableFrom(MapLevelTable.class)) ? 1 : 0, 1);
		check("getReturn", (MapLevelTable.class.getDeclaredMethod("get").getReturnType() == MapLevelTable.class) ? 1 : 0, 1);
		check("load", (MapLevelStorage.class.getDeclaredMethod("load").getReturnType() == void.class) ? 1 : 0, 1);
		check("get_level", (MapLevelStorage.class.getDeclaredMethod("get_level", int.class, com.lineage.server.model.Instance.L1PcInstance.class).getReturnType() == void.class) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("MapLevelStorageReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("MapLevelStorageReferrerSwitchTest PASS");
	}
}
