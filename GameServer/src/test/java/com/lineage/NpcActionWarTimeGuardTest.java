package com.lineage;

import com.lineage.server.clientpackets.NpcActionWarTime;
import com.lineage.server.model.L1CastleLocation;

/**
 * NpcActionWarTimeGuardTest 近衛兵對照邊界測試（無 DB/server，
 * CI 直接執行）：八城近衛兵與未知 npcId。
 */
public class NpcActionWarTimeGuardTest {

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

	private static void checkHtml(final String name, final String actual,
			final String expected) {
		if (expected == null ? actual != null : !expected.equals(actual)) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected
					+ " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		check("kent", NpcActionWarTime.guardCastleId(60514), L1CastleLocation.KENT_CASTLE_ID);
		check("ot", NpcActionWarTime.guardCastleId(60560), L1CastleLocation.OT_CASTLE_ID);
		check("ww", NpcActionWarTime.guardCastleId(60552), L1CastleLocation.WW_CASTLE_ID);
		check("giran60524", NpcActionWarTime.guardCastleId(60524), L1CastleLocation.GIRAN_CASTLE_ID);
		check("giran60529", NpcActionWarTime.guardCastleId(60529), L1CastleLocation.GIRAN_CASTLE_ID);
		check("heine", NpcActionWarTime.guardCastleId(70857), L1CastleLocation.HEINE_CASTLE_ID);
		check("dowa60531", NpcActionWarTime.guardCastleId(60531), L1CastleLocation.DOWA_CASTLE_ID);
		check("aden60534", NpcActionWarTime.guardCastleId(60534), L1CastleLocation.ADEN_CASTLE_ID);
		check("diad", NpcActionWarTime.guardCastleId(81156), L1CastleLocation.DIAD_CASTLE_ID);
		check("unknownCastle", NpcActionWarTime.guardCastleId(60515), 0);
		checkHtml("ktHtml", NpcActionWarTime.guardHtmlId(60514), "ktguard7");
		checkHtml("dfHtml", NpcActionWarTime.guardHtmlId(81156), "dfguard3");
		checkHtml("unknownHtml", NpcActionWarTime.guardHtmlId(0), null);
		if (failures > 0) {
			System.out.println("NpcActionWarTimeGuardTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionWarTimeGuardTest PASS");
	}
}
