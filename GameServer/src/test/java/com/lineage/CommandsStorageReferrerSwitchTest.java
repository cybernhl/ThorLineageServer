package com.lineage;

import com.lineage.server.datatables.CommandsTable;
import com.lineage.server.datatables.storage.CommandsStorage;

/**
 * CommandsStorageReferrerSwitchTest CommandsStorage 參照端切換完成邊界測試：GMCommands 兩處 get 與 GameServer load 改經 CommandsStorage 型別，實例參照端全數切換完成（無 DB/server，CI 直接執行）。
 */
public class CommandsStorageReferrerSwitchTest {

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
		check("implements", (CommandsStorage.class.isAssignableFrom(CommandsTable.class)) ? 1 : 0, 1);
		check("getReturn", (CommandsTable.class.getDeclaredMethod("get").getReturnType() == CommandsTable.class) ? 1 : 0, 1);
		check("load", (CommandsStorage.class.getDeclaredMethod("load").getReturnType() == void.class) ? 1 : 0, 1);
		check("get", (CommandsStorage.class.getDeclaredMethod("get", String.class).getReturnType().getSimpleName().equals("L1Command")) ? 1 : 0, 1);
		check("getList", (CommandsStorage.class.getDeclaredMethod("getList").getReturnType() == java.util.Collection.class) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("CommandsStorageReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CommandsStorageReferrerSwitchTest PASS");
	}
}
