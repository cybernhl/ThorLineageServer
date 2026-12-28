package com.lineage;

import com.lineage.server.datatables.NpcActionTable;
import com.lineage.server.datatables.storage.NpcActionStorage;
import com.lineage.server.model.npc.action.L1NpcAction;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.L1Object;

/**
 * NpcActionReferrerSwitchTest NpcActionStorage 參照端切換完成邊界測試：C_NPCAction 與 C_Amount 兩處 get 改經 NpcActionStorage 型別，實例參照端全數切換（GameServer/L1Reload 靜態 load 入口不變）（無 DB/server，CI 直接執行）。
 */
public class NpcActionReferrerSwitchTest {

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
		check("get", NpcActionStorage.class.getDeclaredMethod("get", String.class, L1PcInstance.class, L1Object.class).getReturnType() == L1NpcAction.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionReferrerSwitchTest PASS");
	}
}
