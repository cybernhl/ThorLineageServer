package com.lineage;

import com.lineage.server.clientpackets.NpcActionCastleGate;
import com.lineage.server.model.L1CastleLocation;

/** NpcActionCastleGateTest keeper 對照表邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcActionCastleGateTest {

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
		check("kent1", NpcActionCastleGate.keeperCastleId(70656), L1CastleLocation.KENT_CASTLE_ID);
		check("kent2", NpcActionCastleGate.keeperCastleId(70549), 1);
		check("kent3", NpcActionCastleGate.keeperCastleId(70985), 1);
		check("ot", NpcActionCastleGate.keeperCastleId(70600), L1CastleLocation.OT_CASTLE_ID);
		check("ww1", NpcActionCastleGate.keeperCastleId(70778), 3);
		check("ww2", NpcActionCastleGate.keeperCastleId(70987), 3);
		check("ww3", NpcActionCastleGate.keeperCastleId(70687), 3);
		check("giran1", NpcActionCastleGate.keeperCastleId(70817), 4);
		check("giran2", NpcActionCastleGate.keeperCastleId(70800), 4);
		check("giran3", NpcActionCastleGate.keeperCastleId(70991), 4);
		check("heine1", NpcActionCastleGate.keeperCastleId(70863), 5);
		check("heine2", NpcActionCastleGate.keeperCastleId(70862), 5);
		check("dowa1", NpcActionCastleGate.keeperCastleId(70995), 6);
		check("dowa2", NpcActionCastleGate.keeperCastleId(70993), 6);
		check("aden", NpcActionCastleGate.keeperCastleId(70996), L1CastleLocation.ADEN_CASTLE_ID);
		check("unknown", NpcActionCastleGate.keeperCastleId(70000), 0);
		check("zero", NpcActionCastleGate.keeperCastleId(0), 0);
		check("negative", NpcActionCastleGate.keeperCastleId(-1), 0);
		check("nearKent", NpcActionCastleGate.keeperCastleId(70657), 0);
		check("diadNoKeeper", NpcActionCastleGate.keeperCastleId(L1CastleLocation.DIAD_CASTLE_ID), 0);

		if (failures > 0) {
			System.out.println("NpcActionCastleGateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionCastleGateTest PASS");
	}
}
