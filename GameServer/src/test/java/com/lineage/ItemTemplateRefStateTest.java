package com.lineage;

import com.lineage.server.model.ItemTemplateRefState;
import com.lineage.server.templates.L1Item;
import com.lineage.server.templates.L1ItemsEtcItem;

/** ItemTemplateRefStateTest 物品模板參照邊界測試（無 DB/server，CI 直接執行）。 */
public class ItemTemplateRefStateTest {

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
		final ItemTemplateRefState state = new ItemTemplateRefState();
		check("initialNull", state.getItem() == null ? 1 : 0, 1);

		final L1Item item = new L1ItemsEtcItem();
		state.setItem(item);
		check("sameInstance", state.getItem() == item ? 1 : 0, 1);

		final L1Item other = new L1ItemsEtcItem();
		state.setItem(other);
		check("replaced", state.getItem() == other ? 1 : 0, 1);
		check("oldGone", state.getItem() == item ? 1 : 0, 0);

		state.setItem(null);
		check("backToNull", state.getItem() == null ? 1 : 0, 1);

		final ItemTemplateRefState second = new ItemTemplateRefState();
		second.setItem(item);
		check("independent", state.getItem() == null
				&& second.getItem() == item ? 1 : 0, 1);

		check("serializable", state instanceof java.io.Serializable ? 1 : 0, 1);

		if (failures > 0) {
			System.out.println("ItemTemplateRefStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ItemTemplateRefStateTest PASS");
	}
}
