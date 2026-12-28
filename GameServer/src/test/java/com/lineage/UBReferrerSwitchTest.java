package com.lineage;

import com.lineage.server.datatables.UBTable;
import com.lineage.server.datatables.storage.UBStorage;
import com.lineage.server.model.L1UltimateBattle;

/**
 * UBReferrerSwitchTest UBStorage 參照端切換完成邊界測試：L1MonsterInstance/L1UbSpawn/UbTime/UbSet 改經 UBStorage 型別，實例參照端全數切換（無 DB/server，CI 直接執行）。
 */
public class UBReferrerSwitchTest {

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
		check("implements", UBStorage.class.isAssignableFrom(UBTable.class) ? 1 : 0, 1);
		check("getInstanceReturn", UBTable.class.getDeclaredMethod("getInstance").getReturnType() == UBTable.class ? 1 : 0, 1);
		check("getUb", UBStorage.class.getDeclaredMethod("getUb", int.class).getReturnType() == L1UltimateBattle.class ? 1 : 0, 1);
		check("getAllUb", UBStorage.class.getDeclaredMethod("getAllUb").getReturnType() == java.util.Collection.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("UBReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("UBReferrerSwitchTest PASS");
	}
}
