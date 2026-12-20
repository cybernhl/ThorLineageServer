package com.lineage;

import com.lineage.server.model.ItemNameRefState;
import com.lineage.server.templates.L1ItemGem;
import com.lineage.server.templates.L1ItemPower_name;

/** ItemNameRefStateTest 凹槽/寶石參照邊界測試（無 DB/server，CI 直接執行）。 */
public class ItemNameRefStateTest {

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

	public static void main(final String[] args) {
		final ItemNameRefState state = new ItemNameRefState();
		check("powerInitialNull", state.getPowerName() == null ? 1 : 0, 1);
		check("gemInitialNull", state.getGemName() == null ? 1 : 0, 1);

		final L1ItemPower_name power = new L1ItemPower_name();
		final L1ItemGem gem = new L1ItemGem();
		state.setPowerName(power);
		state.setGemName(gem);
		check("powerSame", state.getPowerName() == power ? 1 : 0, 1);
		check("gemSame", state.getGemName() == gem ? 1 : 0, 1);

		state.setPowerName(null);
		check("powerBackNull", state.getPowerName() == null ? 1 : 0, 1);
		check("gemUnaffected", state.getGemName() == gem ? 1 : 0, 1);

		state.setGemName(null);
		check("gemBackNull", state.getGemName() == null ? 1 : 0, 1);

		final ItemNameRefState second = new ItemNameRefState();
		second.setPowerName(power);
		check("independent", state.getPowerName() == null
				&& second.getPowerName() == power ? 1 : 0, 1);
		check("serializable", state instanceof java.io.Serializable ? 1 : 0, 1);

		if (failures > 0) {
			System.out.println("ItemNameRefStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ItemNameRefStateTest PASS");
	}
}
