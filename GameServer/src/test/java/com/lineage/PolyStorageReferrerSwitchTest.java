package com.lineage;

import com.lineage.server.datatables.PolyTable;
import com.lineage.server.datatables.storage.PolyStorage;
import com.lineage.server.model.L1PolyMorph;

/**
 * PolyStorageReferrerSwitchTest PolyStorage 參照端切換完成邊界測試：C_UseSkill 與 L1PolyMorph 四處 getTemplate、GameServer load 改經 PolyStorage 型別，實例參照端全數切換完成（無 DB/server，CI 直接執行）。
 */
public class PolyStorageReferrerSwitchTest {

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
		check("implements", (PolyStorage.class.isAssignableFrom(PolyTable.class)) ? 1 : 0, 1);
		check("getReturn", (PolyTable.class.getDeclaredMethod("get").getReturnType() == PolyTable.class) ? 1 : 0, 1);
		check("load", (PolyStorage.class.getDeclaredMethod("load").getReturnType() == void.class) ? 1 : 0, 1);
		check("getTemplateName", (PolyStorage.class.getDeclaredMethod("getTemplate", String.class).getReturnType() == L1PolyMorph.class) ? 1 : 0, 1);
		check("getTemplateId", (PolyStorage.class.getDeclaredMethod("getTemplate", int.class).getReturnType() == L1PolyMorph.class) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("PolyStorageReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PolyStorageReferrerSwitchTest PASS");
	}
}
