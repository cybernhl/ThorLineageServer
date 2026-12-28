package com.lineage;

import com.lineage.server.datatables.UBTable;
import com.lineage.server.datatables.storage.UBStorage;
import com.lineage.server.model.L1UltimateBattle;

/**
 * UBStorageInterfaceTest singleton 介面邊界測試（無 DB/server，CI 直接執行）：UBTable 實作 UBStorage、getInstance 入口回傳型別不變、五方法簽名一致；NpcActionUbHandler 首個參照端切換。
 */
public class UBStorageInterfaceTest {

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
		check("load", UBStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getUb", UBStorage.class.getDeclaredMethod("getUb", int.class).getReturnType() == L1UltimateBattle.class ? 1 : 0, 1);
		check("getAllUb", UBStorage.class.getDeclaredMethod("getAllUb").getReturnType() == java.util.Collection.class ? 1 : 0, 1);
		check("getUbForNpcId", UBStorage.class.getDeclaredMethod("getUbForNpcId", int.class).getReturnType() == L1UltimateBattle.class ? 1 : 0, 1);
		check("getMaxPattern", UBStorage.class.getDeclaredMethod("getMaxPattern", int.class).getReturnType() == int.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("UBStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("UBStorageInterfaceTest PASS");
	}
}
