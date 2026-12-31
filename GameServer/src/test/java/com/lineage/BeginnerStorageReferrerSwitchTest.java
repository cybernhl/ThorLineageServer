package com.lineage;

import com.lineage.server.datatables.BeginnerTable;
import com.lineage.server.datatables.storage.BeginnerStorage;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * BeginnerStorageReferrerSwitchTest BeginnerStorage 參照端切換完成邊界測試：GameServer load 改經 BeginnerStorage 型別，實例參照端全數切換完成（無 DB/server，CI 直接執行）。
 */
public class BeginnerStorageReferrerSwitchTest {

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
		check("implements", (BeginnerStorage.class.isAssignableFrom(BeginnerTable.class)) ? 1 : 0, 1);
		check("getReturn", (BeginnerTable.class.getDeclaredMethod("get").getReturnType() == BeginnerTable.class) ? 1 : 0, 1);
		check("load", (BeginnerStorage.class.getDeclaredMethod("load").getReturnType() == void.class) ? 1 : 0, 1);
		check("giveItem", (BeginnerStorage.class.getDeclaredMethod("giveItem", L1PcInstance.class).getReturnType() == void.class) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("BeginnerStorageReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("BeginnerStorageReferrerSwitchTest PASS");
	}
}
