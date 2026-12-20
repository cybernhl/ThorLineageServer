package com.lineage;

import com.lineage.server.clientpackets.NpcActionClanGate;

/** NpcActionClanGateTest 驅逐/修理判定邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcActionClanGateTest {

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
		check("inOtherClan", NpcActionClanGate.shouldExpel(true, 5, 9) ? 1 : 0, 1);
		check("inSameClan", NpcActionClanGate.shouldExpel(true, 5, 5) ? 1 : 0, 0);
		check("outOtherClan", NpcActionClanGate.shouldExpel(false, 5, 9) ? 1 : 0, 0);
		check("outSameClan", NpcActionClanGate.shouldExpel(false, 5, 5) ? 1 : 0, 0);
		check("inNoClanTarget", NpcActionClanGate.shouldExpel(true, 5, 0) ? 1 : 0, 1);
		check("inBothNoClan", NpcActionClanGate.shouldExpel(true, 0, 0) ? 1 : 0, 0);
		check("inOperatorNoClan", NpcActionClanGate.shouldExpel(true, 0, 5) ? 1 : 0, 1);
		check("repairPeace", NpcActionClanGate.repairMessageId(false), 990);
		check("repairWar", NpcActionClanGate.repairMessageId(true), 991);
		check("repairDiffers", NpcActionClanGate.repairMessageId(true)
				- NpcActionClanGate.repairMessageId(false), 1);

		if (failures > 0) {
			System.out.println("NpcActionClanGateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionClanGateTest PASS");
	}
}
