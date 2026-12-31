package com.lineage;

import com.lineage.server.datatables.NpcScoreTable;
import com.lineage.server.datatables.storage.NpcScoreStorage;

/**
 * NpcScoreStorageInterfaceTest singleton 介面邊界測試：NpcScoreTable 實作 NpcScoreStorage、get 入口不變、L1MonsterInstance 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class NpcScoreStorageInterfaceTest {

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
		check("implements", NpcScoreStorage.class.isAssignableFrom(NpcScoreTable.class) ? 1 : 0, 1);
		check("getReturn", NpcScoreTable.class.getDeclaredMethod("get").getReturnType() == NpcScoreTable.class ? 1 : 0, 1);
		check("load", NpcScoreStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("get_scoreList", NpcScoreStorage.class.getDeclaredMethod("get_scoreList").getReturnType() == java.util.Map.class ? 1 : 0, 1);
		check("get_score", NpcScoreStorage.class.getDeclaredMethod("get_score", int.class).getReturnType() == int.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcScoreStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcScoreStorageInterfaceTest PASS");
	}
}
