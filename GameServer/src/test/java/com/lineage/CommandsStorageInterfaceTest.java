package com.lineage;

import com.lineage.server.datatables.CommandsTable;
import com.lineage.server.datatables.storage.CommandsStorage;
import com.lineage.server.templates.L1Command;

/**
 * CommandsStorageInterfaceTest singleton 介面邊界測試：CommandsTable 實作 CommandsStorage、get 入口不變、L1CommandHelp 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class CommandsStorageInterfaceTest {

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
		check("implements", CommandsStorage.class.isAssignableFrom(CommandsTable.class) ? 1 : 0, 1);
		check("getReturn", CommandsTable.class.getDeclaredMethod("get").getReturnType() == CommandsTable.class ? 1 : 0, 1);
		check("load", CommandsStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("get", CommandsStorage.class.getDeclaredMethod("get", String.class).getReturnType() == L1Command.class ? 1 : 0, 1);
		check("getList", CommandsStorage.class.getDeclaredMethod("getList").getReturnType() == java.util.Collection.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("CommandsStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CommandsStorageInterfaceTest PASS");
	}
}
