package com.lineage;

import com.lineage.server.datatables.SprTable;
import com.lineage.server.datatables.storage.SprStorage;

/**
 * SprStorageInterfaceTest singleton 介面邊界測試：SprTable 實作 SprStorage、get 入口不變、Npc_Aanon 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class SprStorageInterfaceTest {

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
		check("implements", SprStorage.class.isAssignableFrom(SprTable.class) ? 1 : 0, 1);
		check("getReturn", SprTable.class.getDeclaredMethod("get").getReturnType() == SprTable.class ? 1 : 0, 1);
		check("load", SprStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getAttackSpeed", SprStorage.class.getDeclaredMethod("getAttackSpeed", int.class, int.class).getReturnType() == int.class ? 1 : 0, 1);
		check("getMoveSpeed", SprStorage.class.getDeclaredMethod("getMoveSpeed", int.class, int.class).getReturnType() == int.class ? 1 : 0, 1);
		check("getDirSpellSpeed", SprStorage.class.getDeclaredMethod("getDirSpellSpeed", int.class).getReturnType() == int.class ? 1 : 0, 1);
		check("getNodirSpellSpeed", SprStorage.class.getDeclaredMethod("getNodirSpellSpeed", int.class).getReturnType() == int.class ? 1 : 0, 1);
		check("getDirSpellSpeed30", SprStorage.class.getDeclaredMethod("getDirSpellSpeed30", int.class).getReturnType() == int.class ? 1 : 0, 1);
		check("getDmg", SprStorage.class.getDeclaredMethod("getDmg", int.class).getReturnType() == int.class ? 1 : 0, 1);
		check("spr_move_speed", SprStorage.class.getDeclaredMethod("spr_move_speed", int.class).getReturnType() == long.class ? 1 : 0, 1);
		check("spr_attack_speed", SprStorage.class.getDeclaredMethod("spr_attack_speed", int.class).getReturnType() == long.class ? 1 : 0, 1);
		check("spr_skill_speed", SprStorage.class.getDeclaredMethod("spr_skill_speed", int.class).getReturnType() == long.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("SprStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("SprStorageInterfaceTest PASS");
	}
}
