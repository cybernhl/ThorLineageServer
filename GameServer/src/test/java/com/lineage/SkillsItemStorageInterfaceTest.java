package com.lineage;

import com.lineage.server.datatables.SkillsItemTable;
import com.lineage.server.datatables.storage.SkillsItemStorage;

/**
 * SkillsItemStorageInterfaceTest singleton 介面邊界測試：SkillsItemTable 實作 SkillsItemStorage、get 入口不變、C_SkillBuyItemOK 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class SkillsItemStorageInterfaceTest {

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
		check("implements", SkillsItemStorage.class.isAssignableFrom(SkillsItemTable.class) ? 1 : 0, 1);
		check("getReturn", SkillsItemTable.class.getDeclaredMethod("get").getReturnType() == SkillsItemTable.class ? 1 : 0, 1);
		check("load", SkillsItemStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getTemplate", SkillsItemStorage.class.getDeclaredMethod("getTemplate", int.class).getReturnType() == com.lineage.server.templates.L1SkillItem.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("SkillsItemStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("SkillsItemStorageInterfaceTest PASS");
	}
}
