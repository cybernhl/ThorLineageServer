package com.lineage;

import com.lineage.server.datatables.NpcTeleportActionTable;
import com.lineage.server.datatables.storage.NpcTeleportActionStorage;
import com.lineage.server.templates.L1TeleportAction;

/**
 * NpcTeleportActionStorageInterfaceTest singleton 介面邊界測試：NpcTeleportActionTable 實作 NpcTeleportActionStorage、get 入口不變、Npc_Teleport 唯一參照端切換（無 DB/server，CI 直接執行）。
 */
public class NpcTeleportActionStorageInterfaceTest {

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
		check("implements", NpcTeleportActionStorage.class.isAssignableFrom(NpcTeleportActionTable.class) ? 1 : 0, 1);
		check("getReturn", NpcTeleportActionTable.class.getDeclaredMethod("get").getReturnType() == NpcTeleportActionTable.class ? 1 : 0, 1);
		check("load", NpcTeleportActionStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getLoc", NpcTeleportActionStorage.class.getDeclaredMethod("get_loc", int.class, String.class).getReturnType() == L1TeleportAction.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcTeleportActionStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcTeleportActionStorageInterfaceTest PASS");
	}
}
