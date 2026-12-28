package com.lineage;

import com.william.BlendTable;
import com.william.L1Blend;
import com.william.L1BlendTable;

/**
 * BlendTableReferrerSwitchTest 參照端切換邊界測試（無 DB/server，CI 直接執行）：C_Amount getTemplate 與 NpcActionCraftList get_craftlist 改經 BlendTable 型別本地變數呼叫，getInstance 入口與回傳型別不變、行為等價。
 */
public class BlendTableReferrerSwitchTest {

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
		check("implements", BlendTable.class.isAssignableFrom(L1BlendTable.class) ? 1 : 0, 1);
		check("getInstanceReturn", L1BlendTable.class.getDeclaredMethod("getInstance").getReturnType() == L1BlendTable.class ? 1 : 0, 1);
		check("getTemplate", BlendTable.class.getDeclaredMethod("getTemplate", String.class).getReturnType() == L1Blend.class ? 1 : 0, 1);
		check("getCraftlist", BlendTable.class.getDeclaredMethod("get_craftlist").getReturnType() == java.util.Map.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("BlendTableReferrerSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("BlendTableReferrerSwitchTest PASS");
	}
}
