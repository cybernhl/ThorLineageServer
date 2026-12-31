package com.lineage;

import com.lineage.server.datatables.WeaponSkillTable;
import com.lineage.server.datatables.storage.WeaponSkillStorage;
import com.lineage.server.model.L1WeaponSkill;

/**
 * WeaponSkillStorageInterfaceTest singleton 介面邊界測試：WeaponSkillTable 實作 WeaponSkillStorage、get 入口不變、L1WeaponSkill 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class WeaponSkillStorageInterfaceTest {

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
		check("implements", WeaponSkillStorage.class.isAssignableFrom(WeaponSkillTable.class) ? 1 : 0, 1);
		check("getReturn", WeaponSkillTable.class.getDeclaredMethod("get").getReturnType() == WeaponSkillTable.class ? 1 : 0, 1);
		check("load", WeaponSkillStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getTemplate", WeaponSkillStorage.class.getDeclaredMethod("getTemplate", int.class).getReturnType() == L1WeaponSkill.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("WeaponSkillStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("WeaponSkillStorageInterfaceTest PASS");
	}
}
