package com.lineage;

import com.lineage.server.clientpackets.NpcActionRarsonKuen;

/**
 * NpcActionRarsonKuenTest Rarson/Kuen 參數邊界測試（無 DB/server，CI 直接執行）。
 */
public class NpcActionRarsonKuenTest {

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
		check("npc80099", NpcActionRarsonKuen.isRarsonKuenNpc(80099) ? 1 : 0, 1);
		check("npc80101", NpcActionRarsonKuen.isRarsonKuenNpc(80101) ? 1 : 0, 1);
		check("npc71255No", NpcActionRarsonKuen.isRarsonKuenNpc(71255) ? 1 : 0, 0);
		check("fee", NpcActionRarsonKuen.rarsonFee(), 300);
		check("dust", NpcActionRarsonKuen.mithrilDustCount(), 30);
		if (failures > 0) {
			System.out.println("NpcActionRarsonKuenTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionRarsonKuenTest PASS");
	}
}
