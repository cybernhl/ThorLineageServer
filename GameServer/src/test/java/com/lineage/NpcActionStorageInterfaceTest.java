package com.lineage;

import com.lineage.server.datatables.NpcActionTable;
import com.lineage.server.datatables.storage.NpcActionStorage;
import com.lineage.server.model.L1Object;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.npc.action.L1NpcAction;

/**
 * NpcActionStorageInterfaceTest singleton 介面邊界測試（無 DB/server，CI 直接執行）：NpcActionTable 實作 NpcActionStorage、getInstance 入口回傳型別不變、兩 get overload 簽名一致；C_NPCTalk 首個參照端切換。
 */
public class NpcActionStorageInterfaceTest {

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
		check("implements", NpcActionStorage.class.isAssignableFrom(NpcActionTable.class) ? 1 : 0, 1);
		check("getInstanceReturn", NpcActionTable.class.getDeclaredMethod("getInstance").getReturnType() == NpcActionTable.class ? 1 : 0, 1);
		check("getByName", NpcActionStorage.class.getDeclaredMethod("get", String.class, L1PcInstance.class, L1Object.class).getReturnType() == L1NpcAction.class ? 1 : 0, 1);
		check("getTalk", NpcActionStorage.class.getDeclaredMethod("get", L1PcInstance.class, L1Object.class).getReturnType() == L1NpcAction.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionStorageInterfaceTest PASS");
	}
}
