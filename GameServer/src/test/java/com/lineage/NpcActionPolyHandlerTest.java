package com.lineage;

import com.lineage.server.clientpackets.NpcActionPolyHandler;
import com.lineage.server.model.L1PolyMorph;

/** NpcActionPolyHandlerTest 變身參數邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcActionPolyHandlerTest {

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
		final int[] npc = NpcActionPolyHandler.morphParams(false);
		check("npcCost", npc[0], 100);
		check("npcDuration", npc[1], 1800);
		check("npcMorphType", npc[2], L1PolyMorph.MORPH_BY_NPC);
		check("npcMorphTypeValue", npc[2], 4);

		final int[] kep = NpcActionPolyHandler.morphParams(true);
		check("keplishaCost", kep[0], 100);
		check("keplishaDuration", kep[1], 1800);
		check("keplishaMorphType", kep[2], L1PolyMorph.MORPH_BY_KEPLISHA);
		check("keplishaMorphTypeValue", kep[2], 8);

		check("paramsLength", npc.length, 3);
		check("costSameBoth", npc[0] == kep[0] ? 1 : 0, 1);
		check("durationSameBoth", npc[1] == kep[1] ? 1 : 0, 1);
		check("morphTypeDiffers", npc[2] != kep[2] ? 1 : 0, 1);

		npc[0] = 999;
		check("paramsFreshArray",
				NpcActionPolyHandler.morphParams(false)[0], 100);

		if (failures > 0) {
			System.out.println("NpcActionPolyHandlerTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionPolyHandlerTest PASS");
	}
}
