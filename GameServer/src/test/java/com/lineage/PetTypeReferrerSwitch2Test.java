package com.lineage;

import com.lineage.server.datatables.PetTypeTable;
import com.lineage.server.datatables.storage.PetTypeStorage;

/**
 * PetTypeReferrerSwitch2Test PetTypeStorage 參照端切換完成邊界測試：PetTable isNameDefault 改經 PetTypeStorage 型別，實例參照端全數切換（GameServer 靜態 load 入口不變）（無 DB/server，CI 直接執行）。
 */
public class PetTypeReferrerSwitch2Test {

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
		check("isNameDefault", PetTypeStorage.class.getDeclaredMethod("isNameDefault", String.class).getReturnType() == boolean.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("PetTypeReferrerSwitch2Test FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PetTypeReferrerSwitch2Test PASS");
	}
}
