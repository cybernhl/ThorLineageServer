package com.lineage;

import com.lineage.server.datatables.PolyTable;
import com.lineage.server.datatables.storage.PolyStorage;

/**
 * PolyStorageInterfaceTest singleton 介面邊界測試：PolyTable 實作 PolyStorage、get 入口不變、Sosc_PolyReel 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class PolyStorageInterfaceTest {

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
		check("implements", PolyStorage.class.isAssignableFrom(PolyTable.class) ? 1 : 0, 1);
		check("getReturn", PolyTable.class.getDeclaredMethod("get").getReturnType() == PolyTable.class ? 1 : 0, 1);
		check("load", PolyStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getTemplateS", PolyStorage.class.getDeclaredMethod("getTemplate", String.class).getReturnType() == com.lineage.server.model.L1PolyMorph.class ? 1 : 0, 1);
		check("getTemplateI", PolyStorage.class.getDeclaredMethod("getTemplate", int.class).getReturnType() == com.lineage.server.model.L1PolyMorph.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("PolyStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PolyStorageInterfaceTest PASS");
	}
}
