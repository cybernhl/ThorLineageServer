package com.lineage;

import com.lineage.server.datatables.BeginnerTable;
import com.lineage.server.datatables.storage.BeginnerStorage;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * BeginnerStorageInterfaceTest singleton 介面邊界測試：BeginnerTable 實作 BeginnerStorage、get 入口不變、C_CreateChar 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class BeginnerStorageInterfaceTest {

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
		check("implements", BeginnerStorage.class.isAssignableFrom(BeginnerTable.class) ? 1 : 0, 1);
		check("getReturn", BeginnerTable.class.getDeclaredMethod("get").getReturnType() == BeginnerTable.class ? 1 : 0, 1);
		check("load", BeginnerStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("giveItem", BeginnerStorage.class.getDeclaredMethod("giveItem", L1PcInstance.class).getReturnType() == void.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("BeginnerStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("BeginnerStorageInterfaceTest PASS");
	}
}
