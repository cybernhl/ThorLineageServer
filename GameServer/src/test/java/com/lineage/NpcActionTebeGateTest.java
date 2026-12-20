package com.lineage;

import com.lineage.server.clientpackets.NpcActionTebeGate;

/**
 * NpcActionTebeGateTest Tebe 參數邊界測試（無 DB/server，CI 直接執行）。
 */
public class NpcActionTebeGateTest {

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
		check("npc71253", NpcActionTebeGate.isTebeGateNpc(71253) ? 1 : 0, 1);
		check("npc71255", NpcActionTebeGate.isTebeGateNpc(71255) ? 1 : 0, 1);
		check("npc71252No", NpcActionTebeGate.isTebeGateNpc(71252) ? 1 : 0, 0);
		check("npc80099No", NpcActionTebeGate.isTebeGateNpc(80099) ? 1 : 0, 0);
		check("coreCount", NpcActionTebeGate.coreMaterialCount(), 100);
		check("coreItem", NpcActionTebeGate.distortedCoreItem(), 49092);
		check("altarKey", NpcActionTebeGate.altarKeyItem(), 49242);
		if (failures > 0) {
			System.out.println("NpcActionTebeGateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionTebeGateTest PASS");
	}
}
