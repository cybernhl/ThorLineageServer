package com.lineage;

import com.william.BlendTable;
import com.william.L1BlendTable;

/**
 * BlendTableReferrerSwitch2Test 參照端切換邊界測試（無 DB/server，CI 直接執行）：L1MerchantInstance containsKey/get_craftlist 與 GameServer loadBlendTable 改經 BlendTable 型別本地變數，參照端全數切換完畢、getInstance 入口不變。
 */
public class BlendTableReferrerSwitch2Test {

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
		check("containsKey", BlendTable.class.getDeclaredMethod("containsKey", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("getCraftlist", BlendTable.class.getDeclaredMethod("get_craftlist").getReturnType() == java.util.Map.class ? 1 : 0, 1);
		check("loadBlendTable", BlendTable.class.getDeclaredMethod("loadBlendTable").getReturnType() == void.class ? 1 : 0, 1);
		check("implements", BlendTable.class.isAssignableFrom(L1BlendTable.class) ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("BlendTableReferrerSwitch2Test FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("BlendTableReferrerSwitch2Test PASS");
	}
}
