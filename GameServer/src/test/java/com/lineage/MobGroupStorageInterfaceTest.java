package com.lineage;

import com.lineage.server.datatables.MobGroupTable;
import com.lineage.server.datatables.storage.MobGroupStorage;
import com.lineage.server.templates.L1MobGroup;

/**
 * MobGroupStorageInterfaceTest singleton 介面邊界測試：MobGroupTable 實作 MobGroupStorage、get 入口不變、L1MobGroupSpawn 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class MobGroupStorageInterfaceTest {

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
		check("implements", MobGroupStorage.class.isAssignableFrom(MobGroupTable.class) ? 1 : 0, 1);
		check("getReturn", MobGroupTable.class.getDeclaredMethod("get").getReturnType() == MobGroupTable.class ? 1 : 0, 1);
		check("load", MobGroupStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getTemplate", MobGroupStorage.class.getDeclaredMethod("getTemplate", int.class).getReturnType() == L1MobGroup.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("MobGroupStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("MobGroupStorageInterfaceTest PASS");
	}
}
