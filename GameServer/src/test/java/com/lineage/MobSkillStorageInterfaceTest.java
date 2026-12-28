package com.lineage;

import com.lineage.server.datatables.MobSkillTable;
import com.lineage.server.datatables.storage.MobSkillStorage;
import com.lineage.server.templates.L1MobSkill;

/**
 * MobSkillStorageInterfaceTest singleton 介面邊界測試（無 DB/server，CI 直接執行）：MobSkillTable 實作 MobSkillStorage、getInstance 入口回傳型別不變、介面兩方法簽名一致；L1MobSkillUse 首個參照端切換（唯一參照端）。
 */
public class MobSkillStorageInterfaceTest {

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
		check("implements", MobSkillStorage.class.isAssignableFrom(MobSkillTable.class) ? 1 : 0, 1);
		check("getInstanceReturn", MobSkillTable.class.getDeclaredMethod("getInstance").getReturnType() == MobSkillTable.class ? 1 : 0, 1);
		check("isInitialized", MobSkillStorage.class.getDeclaredMethod("isInitialized").getReturnType() == boolean.class ? 1 : 0, 1);
		check("getTemplate", MobSkillStorage.class.getDeclaredMethod("getTemplate", int.class).getReturnType() == L1MobSkill.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("MobSkillStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("MobSkillStorageInterfaceTest PASS");
	}
}
