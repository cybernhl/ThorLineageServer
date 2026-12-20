package com.lineage;

import com.lineage.server.clientpackets.NpcActionElfAttr;

/**
 * NpcActionElfAttrTest 精靈屬性/訊息對照邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionElfAttrTest {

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
		check("fireAttr", NpcActionElfAttr.attrFor("fire"), 2);
		check("waterAttr", NpcActionElfAttr.attrFor("water"), 4);
		check("airAttr", NpcActionElfAttr.attrFor("air"), 8);
		check("earthAttr", NpcActionElfAttr.attrFor("earth"), 1);
		check("fireMsg", NpcActionElfAttr.msgFor("fire"), 1);
		check("waterMsg", NpcActionElfAttr.msgFor("water"), 2);
		check("airMsg", NpcActionElfAttr.msgFor("air"), 3);
		check("earthMsg", NpcActionElfAttr.msgFor("earth"), 4);
		check("caseAttr", NpcActionElfAttr.attrFor("FIRE"), 2);
		check("initUnknownAttr", NpcActionElfAttr.attrFor("init"), 0);
		check("emptyUnknownMsg", NpcActionElfAttr.msgFor(""), 0);
		boolean npe = false;
		try {
			NpcActionElfAttr.attrFor(null);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("nullNpe", npe ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionElfAttrTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionElfAttrTest PASS");
	}
}
