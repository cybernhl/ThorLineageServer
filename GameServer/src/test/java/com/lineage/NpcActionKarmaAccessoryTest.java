package com.lineage;

import com.lineage.server.clientpackets.NpcActionKarmaAccessory;

/** NpcActionKarmaAccessoryTest karma 飾品選項邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcActionKarmaAccessoryTest {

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
		for (int i = 1; i <= 8; i++) {
			check("amuletChoice" + i, NpcActionKarmaAccessory
					.amuletIdForChoice(String.valueOf(i)), 20357 + i);
			check("earringChoice" + i, NpcActionKarmaAccessory
					.earringIdForChoice(String.valueOf(i)), 21019 + i);
		}
		check("amuletChoice0", NpcActionKarmaAccessory.amuletIdForChoice("0"),
				0);
		check("amuletChoice9", NpcActionKarmaAccessory.amuletIdForChoice("9"),
				0);
		check("amuletChoiceEmpty",
				NpcActionKarmaAccessory.amuletIdForChoice(""), 0);
		check("earringChoice0",
				NpcActionKarmaAccessory.earringIdForChoice("0"), 0);
		check("earringChoice9",
				NpcActionKarmaAccessory.earringIdForChoice("9"), 0);
		check("earringChoiceWord",
				NpcActionKarmaAccessory.earringIdForChoice("one"), 0);
		check("amuletChoiceSpace",
				NpcActionKarmaAccessory.amuletIdForChoice(" 1"), 0);

		boolean npe = false;
		try {
			NpcActionKarmaAccessory.amuletIdForChoice(null);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("nullNpe", npe ? 1 : 0, 1);

		if (failures > 0) {
			System.out.println("NpcActionKarmaAccessoryTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionKarmaAccessoryTest PASS");
	}
}
