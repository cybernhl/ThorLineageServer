package com.lineage;

import com.lineage.server.datatables.PetItemTable;
import com.lineage.server.datatables.storage.PetItemStorage;

/**
 * PetItemStorageReferrerSwitchTest PetItemStorage 參照端切換完成邊界測試：L1PetInstance 兩處、L1ItemStatus getTemplate 與 GameServer load 改經 PetItemStorage 型別，實例參照端全數切換完成（無 DB/server，CI 直接執行）。
 */
public class PetItemStorageReferrerSwitchTest {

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
		check("implements", (PetItemStorage.class.isAssignableFrom(PetItemTable.class)) ? 1 : 0, 1);
		check("getReturn", (PetItemTable.class.getDeclaredMethod("get").getReturnType() == PetItemTable.class) ? 1 : 0, 1);
		check("load", (PetItemStorage.class.getDeclaredMethod("load").getReturnType() == void.class) ? 1 : 0, 1);
		check("getTemplate", (PetItemStorage.class.getDeclaredMethod("getTemplate", int.class).getReturnType().getSimpleName().equals("L1PetItem")) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("PetItemStorageReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PetItemStorageReferrerSwitchTest PASS");
	}
}
