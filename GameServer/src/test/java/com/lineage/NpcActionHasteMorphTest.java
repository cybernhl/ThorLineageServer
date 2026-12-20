package com.lineage;

import com.lineage.server.clientpackets.NpcActionHasteMorph;

/**
 * NpcActionHasteMorphTest nbmorph 對照邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionHasteMorphTest {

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
		check("skeleton", NpcActionHasteMorph.morphPolyId("skeleton nbmorph"), 2374);
		check("lycanthrope", NpcActionHasteMorph.morphPolyId("lycanthrope nbmorph"), 3874);
		check("shelob", NpcActionHasteMorph.morphPolyId("shelob nbmorph"), 95);
		check("ghoul", NpcActionHasteMorph.morphPolyId("ghoul nbmorph"), 3873);
		check("ghast", NpcActionHasteMorph.morphPolyId("ghast nbmorph"), 3875);
		check("atubaOrc", NpcActionHasteMorph.morphPolyId("atuba orc nbmorph"), 3868);
		check("skeletonAxeman", NpcActionHasteMorph.morphPolyId("skeleton axeman nbmorph"), 2376);
		check("troll", NpcActionHasteMorph.morphPolyId("troll nbmorph"), 3878);
		check("case", NpcActionHasteMorph.morphPolyId("TROLL NBMORPH"), 3878);
		check("unknown", NpcActionHasteMorph.morphPolyId("haste"), -1);
		check("empty", NpcActionHasteMorph.morphPolyId(""), -1);
		boolean npe = false;
		try {
			NpcActionHasteMorph.morphPolyId(null);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("nullNpe", npe ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionHasteMorphTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionHasteMorphTest PASS");
	}
}
