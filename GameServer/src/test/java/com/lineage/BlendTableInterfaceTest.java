package com.lineage;

import java.lang.reflect.Method;

import com.william.BlendTable;
import com.william.L1Blend;
import com.william.L1BlendTable;

/**
 * BlendTableInterfaceTest singleton 介面邊界測試
 * （無 DB/server，CI 直接執行）：L1BlendTable 實作
 * BlendTable、getInstance 入口回傳型別不變、
 * 介面四方法簽名與實作一致。getInstance 本身
 * 不呼叫（避免建構副作用），只查反射簽名。
 */
public class BlendTableInterfaceTest {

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
		check("implements",
				BlendTable.class.isAssignableFrom(L1BlendTable.class) ? 1 : 0,
				1);
		final Method getInstance = L1BlendTable.class
				.getDeclaredMethod("getInstance");
		check("getInstanceReturn",
				getInstance.getReturnType() == L1BlendTable.class ? 1 : 0, 1);
		check("getTemplate",
				BlendTable.class.getDeclaredMethod("getTemplate",
						String.class).getReturnType() == L1Blend.class ? 1 : 0,
				1);
		check("containsKey",
				BlendTable.class.getDeclaredMethod("containsKey",
						int.class).getReturnType() == boolean.class ? 1 : 0,
				1);
		check("loadBlendTable",
				BlendTable.class.getDeclaredMethod("loadBlendTable")
						.getReturnType() == void.class ? 1 : 0, 1);
		check("getCraftlist",
				BlendTable.class.getDeclaredMethod("get_craftlist")
						.getReturnType() == java.util.Map.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("BlendTableInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("BlendTableInterfaceTest PASS");
	}
}
