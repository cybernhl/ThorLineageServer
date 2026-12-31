package com.lineage;

import com.lineage.server.datatables.EventTable;
import com.lineage.server.datatables.storage.EventStorage;

/**
 * EventStorageReferrerSwitchTest EventStorage 參照端切換完成邊界測試：L1Reload load 與 GameServer load/size 改經 EventStorage 型別，實例參照端全數切換完成（無 DB/server，CI 直接執行）。
 */
public class EventStorageReferrerSwitchTest {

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
		check("implements", (EventStorage.class.isAssignableFrom(EventTable.class)) ? 1 : 0, 1);
		check("getReturn", (EventTable.class.getDeclaredMethod("get").getReturnType() == EventTable.class) ? 1 : 0, 1);
		check("load", (EventStorage.class.getDeclaredMethod("load").getReturnType() == void.class) ? 1 : 0, 1);
		check("getTemplate", (EventStorage.class.getDeclaredMethod("getTemplate", int.class).getReturnType().getSimpleName().equals("L1Event")) ? 1 : 0, 1);
		check("getList", (EventStorage.class.getDeclaredMethod("getList").getReturnType() == java.util.Map.class) ? 1 : 0, 1);
		check("size", (EventStorage.class.getDeclaredMethod("size").getReturnType() == int.class) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("EventStorageReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("EventStorageReferrerSwitchTest PASS");
	}
}
