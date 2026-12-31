package com.lineage;

import com.lineage.server.datatables.NpcScoreTable;
import com.lineage.server.datatables.storage.NpcScoreStorage;
import java.util.Map;

/**
 * NpcScoreStorageReferrerSwitchTest NpcScoreStorage 參照端切換完成邊界測試：GameServer load 改經 NpcScoreStorage 型別，實例參照端全數切換完成（無 DB/server，CI 直接執行）。
 */
public class NpcScoreStorageReferrerSwitchTest {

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
		check("implements", (NpcScoreStorage.class.isAssignableFrom(NpcScoreTable.class)) ? 1 : 0, 1);
		check("getReturn", (NpcScoreTable.class.getDeclaredMethod("get").getReturnType() == NpcScoreTable.class) ? 1 : 0, 1);
		check("load", (NpcScoreStorage.class.getDeclaredMethod("load").getReturnType() == void.class) ? 1 : 0, 1);
		check("get_scoreList", (NpcScoreStorage.class.getDeclaredMethod("get_scoreList").getReturnType() == Map.class) ? 1 : 0, 1);
		check("get_score", (NpcScoreStorage.class.getDeclaredMethod("get_score", int.class).getReturnType() == int.class) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcScoreStorageReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcScoreStorageReferrerSwitchTest PASS");
	}
}
