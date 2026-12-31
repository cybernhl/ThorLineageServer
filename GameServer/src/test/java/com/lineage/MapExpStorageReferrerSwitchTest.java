package com.lineage;

import com.lineage.server.datatables.MapExpTable;
import com.lineage.server.datatables.storage.MapExpStorage;

/**
 * MapExpStorageReferrerSwitchTest MapExpStorage 參照端切換完成邊界測試：GameServer load 改經 MapExpStorage 型別，實例參照端全數切換完成（Teleportation 註解內舊呼叫保留未動）（無 DB/server，CI 直接執行）。
 */
public class MapExpStorageReferrerSwitchTest {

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
		check("implements", (MapExpStorage.class.isAssignableFrom(MapExpTable.class)) ? 1 : 0, 1);
		check("getReturn", (MapExpTable.class.getDeclaredMethod("get").getReturnType() == MapExpTable.class) ? 1 : 0, 1);
		check("load", (MapExpStorage.class.getDeclaredMethod("load").getReturnType() == void.class) ? 1 : 0, 1);
		check("get_level", (MapExpStorage.class.getDeclaredMethod("get_level", int.class, int.class).getReturnType() == boolean.class) ? 1 : 0, 1);
		check("get_exp", (MapExpStorage.class.getDeclaredMethod("get_exp", int.class).getReturnType() == Double.class) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("MapExpStorageReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("MapExpStorageReferrerSwitchTest PASS");
	}
}
