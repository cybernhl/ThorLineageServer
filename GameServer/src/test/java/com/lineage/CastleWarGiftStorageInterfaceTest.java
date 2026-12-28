package com.lineage;

import com.lineage.server.datatables.CastleWarGiftTable;
import com.lineage.server.datatables.storage.CastleWarGiftStorage;

/**
 * CastleWarGiftStorageInterfaceTest singleton 介面邊界測試：CastleWarGiftTable 實作 CastleWarGiftStorage、get 入口不變、ServerWarExecutor 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class CastleWarGiftStorageInterfaceTest {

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
		check("implements", CastleWarGiftStorage.class.isAssignableFrom(CastleWarGiftTable.class) ? 1 : 0, 1);
		check("getReturn", CastleWarGiftTable.class.getDeclaredMethod("get").getReturnType() == CastleWarGiftTable.class ? 1 : 0, 1);
		check("load", CastleWarGiftStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("isGift", CastleWarGiftStorage.class.getDeclaredMethod("isGift", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("getGift", CastleWarGiftStorage.class.getDeclaredMethod("get_gift", int.class).getReturnType() == void.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("CastleWarGiftStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CastleWarGiftStorageInterfaceTest PASS");
	}
}
