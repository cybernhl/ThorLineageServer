package com.lineage;

import com.lineage.server.datatables.QuestTable;
import com.lineage.server.datatables.storage.QuestStorage;

/**
 * QuestStorageInterfaceTest singleton 介面邊界測試：QuestTable 實作 QuestStorage、get 入口不變、QuestSet 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class QuestStorageInterfaceTest {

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
		check("implements", QuestStorage.class.isAssignableFrom(QuestTable.class) ? 1 : 0, 1);
		check("getReturn", QuestTable.class.getDeclaredMethod("get").getReturnType() == QuestTable.class ? 1 : 0, 1);
		check("load", QuestStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getTemplate", QuestStorage.class.getDeclaredMethod("getTemplate", int.class).getReturnType() == com.lineage.server.templates.L1Quest.class ? 1 : 0, 1);
		check("getList", QuestStorage.class.getDeclaredMethod("getList").getReturnType() == java.util.HashMap.class ? 1 : 0, 1);
		check("size", QuestStorage.class.getDeclaredMethod("size").getReturnType() == int.class ? 1 : 0, 1);
		check("levelQuest", QuestStorage.class.getDeclaredMethod("levelQuest", com.lineage.server.model.Instance.L1PcInstance.class, int.class).getReturnType() == int.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("QuestStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("QuestStorageInterfaceTest PASS");
	}
}
