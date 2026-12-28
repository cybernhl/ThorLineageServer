package com.lineage;

import com.lineage.server.datatables.PetTypeTable;
import com.lineage.server.datatables.storage.PetTypeStorage;
import com.lineage.server.templates.L1PetType;

/**
 * PetTypeStorageInterfaceTest singleton 介面邊界測試（無 DB/server，CI 直接執行）：PetTypeTable 實作 PetTypeStorage、getInstance 入口回傳型別不變、介面兩方法簽名與實作一致；C_GiveItem 首個參照端切換。
 */
public class PetTypeStorageInterfaceTest {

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
		check("implements", PetTypeStorage.class.isAssignableFrom(PetTypeTable.class) ? 1 : 0, 1);
		check("getInstanceReturn", PetTypeTable.class.getDeclaredMethod("getInstance").getReturnType() == PetTypeTable.class ? 1 : 0, 1);
		check("get", PetTypeStorage.class.getDeclaredMethod("get", int.class).getReturnType() == L1PetType.class ? 1 : 0, 1);
		check("isNameDefault", PetTypeStorage.class.getDeclaredMethod("isNameDefault", String.class).getReturnType() == boolean.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("PetTypeStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PetTypeStorageInterfaceTest PASS");
	}
}
