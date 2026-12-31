package com.lineage;

import com.lineage.server.datatables.PetItemTable;
import com.lineage.server.datatables.storage.PetItemStorage;

/**
 * PetItemStorageInterfaceTest singleton 介面邊界測試：PetItemTable 實作 PetItemStorage、get 入口不變、C_UsePetItem 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class PetItemStorageInterfaceTest {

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
		check("implements", PetItemStorage.class.isAssignableFrom(PetItemTable.class) ? 1 : 0, 1);
		check("getReturn", PetItemTable.class.getDeclaredMethod("get").getReturnType() == PetItemTable.class ? 1 : 0, 1);
		check("load", PetItemStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getTemplate", PetItemStorage.class.getDeclaredMethod("getTemplate", int.class).getReturnType() == com.lineage.server.templates.L1PetItem.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("PetItemStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PetItemStorageInterfaceTest PASS");
	}
}
