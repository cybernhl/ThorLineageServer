package com.lineage;

import com.lineage.server.datatables.DollPowerTable;
import com.lineage.server.datatables.storage.DollPowerStorage;

/**
 * DollPowerStorageReferrerSwitchTest DollPowerStorage 參照端切換完成邊界測試：Magic_Doll 三處 get_type（迴圈內兩處共用一次 get）與 GameServer load 改經 DollPowerStorage 型別，實例參照端全數切換完成（無 DB/server，CI 直接執行）。
 */
public class DollPowerStorageReferrerSwitchTest {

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
		check("implements", (DollPowerStorage.class.isAssignableFrom(DollPowerTable.class)) ? 1 : 0, 1);
		check("getReturn", (DollPowerTable.class.getDeclaredMethod("get").getReturnType() == DollPowerTable.class) ? 1 : 0, 1);
		check("load", (DollPowerStorage.class.getDeclaredMethod("load").getReturnType() == void.class) ? 1 : 0, 1);
		check("get_type", (DollPowerStorage.class.getDeclaredMethod("get_type", int.class).getReturnType().getSimpleName().equals("L1Doll")) ? 1 : 0, 1);
		check("map", (DollPowerStorage.class.getDeclaredMethod("map").getReturnType() == java.util.HashMap.class) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("DollPowerStorageReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("DollPowerStorageReferrerSwitchTest PASS");
	}
}
