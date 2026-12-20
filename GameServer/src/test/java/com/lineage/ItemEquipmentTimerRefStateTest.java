package com.lineage;

import com.lineage.server.model.ItemEquipmentTimerRefState;
import com.lineage.server.model.L1EquipmentTimer;

/** ItemEquipmentTimerRefStateTest 裝備計時參照邊界測試（無 DB/server，CI 直接執行）。 */
public class ItemEquipmentTimerRefStateTest {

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
		final ItemEquipmentTimerRefState state = new ItemEquipmentTimerRefState();
		check("initialNull", state.getEquipmentTimer() == null ? 1 : 0, 1);

		final L1EquipmentTimer timer = new L1EquipmentTimer(null, null);
		state.setEquipmentTimer(timer);
		check("sameInstance", state.getEquipmentTimer() == timer ? 1 : 0, 1);

		final L1EquipmentTimer other = new L1EquipmentTimer(null, null);
		state.setEquipmentTimer(other);
		check("replaced", state.getEquipmentTimer() == other ? 1 : 0, 1);

		state.setEquipmentTimer(null);
		check("backToNull", state.getEquipmentTimer() == null ? 1 : 0, 1);

		final ItemEquipmentTimerRefState second = new ItemEquipmentTimerRefState();
		second.setEquipmentTimer(timer);
		check("independent", state.getEquipmentTimer() == null
				&& second.getEquipmentTimer() == timer ? 1 : 0, 1);
		check("serializable", state instanceof java.io.Serializable ? 1 : 0, 1);

		if (failures > 0) {
			System.out.println("ItemEquipmentTimerRefStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ItemEquipmentTimerRefStateTest PASS");
	}
}
