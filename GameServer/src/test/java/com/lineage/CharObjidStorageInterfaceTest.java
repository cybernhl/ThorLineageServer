package com.lineage;

import com.lineage.server.datatables.CharObjidTable;
import com.lineage.server.datatables.storage.CharObjidStorage;

/**
 * CharObjidStorageInterfaceTest singleton 介面邊界測試：CharObjidTable 實作 CharObjidStorage、get 入口不變、C_AddBuddy 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class CharObjidStorageInterfaceTest {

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
		check("implements", CharObjidStorage.class.isAssignableFrom(CharObjidTable.class) ? 1 : 0, 1);
		check("getReturn", CharObjidTable.class.getDeclaredMethod("get").getReturnType() == CharObjidTable.class ? 1 : 0, 1);
		check("load", CharObjidStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("reChar", CharObjidStorage.class.getDeclaredMethod("reChar", int.class, String.class).getReturnType() == void.class ? 1 : 0, 1);
		check("addChar", CharObjidStorage.class.getDeclaredMethod("addChar", int.class, String.class).getReturnType() == void.class ? 1 : 0, 1);
		check("isChar", CharObjidStorage.class.getDeclaredMethod("isChar", int.class).getReturnType() == String.class ? 1 : 0, 1);
		check("charObjid", CharObjidStorage.class.getDeclaredMethod("charObjid", String.class).getReturnType() == int.class ? 1 : 0, 1);
		check("charRemove", CharObjidStorage.class.getDeclaredMethod("charRemove", String.class).getReturnType() == void.class ? 1 : 0, 1);
		check("addClan", CharObjidStorage.class.getDeclaredMethod("addClan", int.class, String.class).getReturnType() == void.class ? 1 : 0, 1);
		check("isClan", CharObjidStorage.class.getDeclaredMethod("isClan", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("clanObjid", CharObjidStorage.class.getDeclaredMethod("clanObjid", String.class).getReturnType() == int.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("CharObjidStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CharObjidStorageInterfaceTest PASS");
	}
}
