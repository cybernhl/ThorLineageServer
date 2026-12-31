package com.lineage;

import com.lineage.server.datatables.EventTable;
import com.lineage.server.datatables.storage.EventStorage;

/**
 * EventStorageInterfaceTest singleton 介面邊界測試：EventTable 實作 EventStorage、get 入口不變、EventSpawnTable 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class EventStorageInterfaceTest {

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
		check("implements", EventStorage.class.isAssignableFrom(EventTable.class) ? 1 : 0, 1);
		check("getReturn", EventTable.class.getDeclaredMethod("get").getReturnType() == EventTable.class ? 1 : 0, 1);
		check("load", EventStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getTemplate", EventStorage.class.getDeclaredMethod("getTemplate", int.class).getReturnType() == com.lineage.server.templates.L1Event.class ? 1 : 0, 1);
		check("getList", EventStorage.class.getDeclaredMethod("getList").getReturnType() == java.util.Map.class ? 1 : 0, 1);
		check("size", EventStorage.class.getDeclaredMethod("size").getReturnType() == int.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("EventStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("EventStorageInterfaceTest PASS");
	}
}
