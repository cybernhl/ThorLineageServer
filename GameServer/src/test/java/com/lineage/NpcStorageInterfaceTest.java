package com.lineage;

import com.lineage.server.datatables.NpcTable;
import com.lineage.server.datatables.storage.NpcStorage;

/**
 * NpcStorageInterfaceTest singleton 介面邊界測試：NpcTable 實作 NpcStorage、get 入口不變、Pet_Collar 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class NpcStorageInterfaceTest {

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
		check("implements", NpcStorage.class.isAssignableFrom(NpcTable.class) ? 1 : 0, 1);
		check("getReturn", NpcTable.class.getDeclaredMethod("get").getReturnType() == NpcTable.class ? 1 : 0, 1);
		check("load", NpcStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getTemplate", NpcStorage.class.getDeclaredMethod("getTemplate", int.class).getReturnType() == com.lineage.server.templates.L1Npc.class ? 1 : 0, 1);
		check("getNpcName", NpcStorage.class.getDeclaredMethod("getNpcName", int.class).getReturnType() == String.class ? 1 : 0, 1);
		check("newNpcInstance", NpcStorage.class.getDeclaredMethod("newNpcInstance", int.class).getReturnType() == com.lineage.server.model.Instance.L1NpcInstance.class ? 1 : 0, 1);
		check("newNpcInstance", NpcStorage.class.getDeclaredMethod("newNpcInstance", com.lineage.server.templates.L1Npc.class).getReturnType() == com.lineage.server.model.Instance.L1NpcInstance.class ? 1 : 0, 1);
		check("findNpcIdByName", NpcStorage.class.getDeclaredMethod("findNpcIdByName", String.class).getReturnType() == int.class ? 1 : 0, 1);
		check("findNpcIdByNameWithoutSpace", NpcStorage.class.getDeclaredMethod("findNpcIdByNameWithoutSpace", String.class).getReturnType() == int.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcStorageInterfaceTest PASS");
	}
}
