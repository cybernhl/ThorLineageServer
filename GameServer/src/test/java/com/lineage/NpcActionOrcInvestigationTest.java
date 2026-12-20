package com.lineage;

import com.lineage.server.clientpackets.NpcActionOrcInvestigation;

/**
 * NpcActionOrcInvestigationTest 調查團參數表邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionOrcInvestigationTest {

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

	private static void checkStr(final String name, final String actual,
			final String expected) {
		if ((actual == null) ? (expected != null)
				: !actual.equals(expected)) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected
					+ " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		check("rangeLow", NpcActionOrcInvestigation.isInvestigationNpc(71038) ? 1 : 0, 1);
		check("rangeHigh", NpcActionOrcInvestigation.isInvestigationNpc(71044) ? 1 : 0, 1);
		check("rangeBelow", NpcActionOrcInvestigation.isInvestigationNpc(71037) ? 1 : 0, 0);
		check("rangeAbove", NpcActionOrcInvestigation.isInvestigationNpc(71045) ? 1 : 0, 0);
		check("item71038", NpcActionOrcInvestigation.itemIdFor(71038), 41060);
		check("item71039None", NpcActionOrcInvestigation.itemIdFor(71039), 0);
		check("item71040", NpcActionOrcInvestigation.itemIdFor(71040), 41065);
		check("item71044", NpcActionOrcInvestigation.itemIdFor(71044), 41061);
		check("itemUnknown", NpcActionOrcInvestigation.itemIdFor(71078), 0);
		checkStr("htmlA71038", NpcActionOrcInvestigation.htmlFor(71038, "A"), "orcfnoname9");
		checkStr("htmlZ71040", NpcActionOrcInvestigation.htmlFor(71040, "Z"), "orcfnoa7");
		checkStr("htmlTeleport71039", NpcActionOrcInvestigation.htmlFor(71039, "teleportURL"), "orcfbuwoo2");
		checkStr("htmlA71039Null", NpcActionOrcInvestigation.htmlFor(71039, "A"), null);
		checkStr("htmlUnknownNull", NpcActionOrcInvestigation.htmlFor(71038, "B"), null);
		if (failures > 0) {
			System.out.println("NpcActionOrcInvestigationTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionOrcInvestigationTest PASS");
	}
}
