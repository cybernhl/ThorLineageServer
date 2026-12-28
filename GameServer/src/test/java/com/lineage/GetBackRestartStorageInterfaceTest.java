package com.lineage;

import com.lineage.server.datatables.GetBackRestartTable;
import com.lineage.server.datatables.storage.GetBackRestartStorage;
import com.lineage.server.templates.L1GetBackRestart;

/**
 * GetBackRestartStorageInterfaceTest singleton 介面邊界測試：GetBackRestartTable 實作 GetBackRestartStorage、get 入口不變、C_LoginToServer 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class GetBackRestartStorageInterfaceTest {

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
		check("implements", GetBackRestartStorage.class.isAssignableFrom(GetBackRestartTable.class) ? 1 : 0, 1);
		check("getReturn", GetBackRestartTable.class.getDeclaredMethod("get").getReturnType() == GetBackRestartTable.class ? 1 : 0, 1);
		check("load", GetBackRestartStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("add", GetBackRestartStorage.class.getDeclaredMethod("add", int.class, int.class, int.class, int.class).getReturnType() == void.class ? 1 : 0, 1);
		check("getGetBackRestart", GetBackRestartStorage.class.getDeclaredMethod("getGetBackRestart", int.class).getReturnType() == L1GetBackRestart.class ? 1 : 0, 1);
		check("getList", GetBackRestartStorage.class.getDeclaredMethod("getGetBackRestartTableList").getReturnType() == L1GetBackRestart[].class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("GetBackRestartStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("GetBackRestartStorageInterfaceTest PASS");
	}
}
