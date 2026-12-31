package com.lineage;

import com.lineage.server.datatables.QuestMapTable;
import com.lineage.server.datatables.storage.QuestMapStorage;

/**
 * QuestMapStorageInterfaceTest singleton 介面邊界測試：QuestMapTable 實作 QuestMapStorage、get 入口不變、Ring 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class QuestMapStorageInterfaceTest {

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
		check("implements", QuestMapStorage.class.isAssignableFrom(QuestMapTable.class) ? 1 : 0, 1);
		check("getReturn", QuestMapTable.class.getDeclaredMethod("get").getReturnType() == QuestMapTable.class ? 1 : 0, 1);
		check("load", QuestMapStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("isQuestMap", QuestMapStorage.class.getDeclaredMethod("isQuestMap", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("getTemplate", QuestMapStorage.class.getDeclaredMethod("getTemplate", int.class).getReturnType() == int.class ? 1 : 0, 1);
		check("getTime", QuestMapStorage.class.getDeclaredMethod("getTime", int.class).getReturnType() == Integer.class ? 1 : 0, 1);
		check("getList", QuestMapStorage.class.getDeclaredMethod("getList").getReturnType() == java.util.Map.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("QuestMapStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("QuestMapStorageInterfaceTest PASS");
	}
}
