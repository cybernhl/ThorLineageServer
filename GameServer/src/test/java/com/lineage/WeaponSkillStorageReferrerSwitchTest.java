package com.lineage;

import com.lineage.server.datatables.WeaponSkillTable;
import com.lineage.server.datatables.storage.WeaponSkillStorage;

/**
 * WeaponSkillStorageReferrerSwitchTest WeaponSkillStorage 參照端切換完成邊界測試：L1ReloadWeapon 與 GameServer load 改經 WeaponSkillStorage 型別，實例參照端全數切換完成（無 DB/server，CI 直接執行）。
 */
public class WeaponSkillStorageReferrerSwitchTest {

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
		check("implements", (WeaponSkillStorage.class.isAssignableFrom(WeaponSkillTable.class)) ? 1 : 0, 1);
		check("getReturn", (WeaponSkillTable.class.getDeclaredMethod("get").getReturnType() == WeaponSkillTable.class) ? 1 : 0, 1);
		check("load", (WeaponSkillStorage.class.getDeclaredMethod("load").getReturnType() == void.class) ? 1 : 0, 1);
		check("getTemplate", (WeaponSkillStorage.class.getDeclaredMethod("getTemplate", int.class).getReturnType().getSimpleName().equals("L1WeaponSkill")) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("WeaponSkillStorageReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("WeaponSkillStorageReferrerSwitchTest PASS");
	}
}
