package com.lineage;

import com.lineage.server.clientpackets.NpcActionShop;

/**
 * NpcActionShopTest 商店 sell 分流邊界測試（無 DB/server，
 * CI 直接執行）：特殊 htmlid、房屋 NPC、一般商人 null。
 */
public class NpcActionShopTest {

	private static int failures = 0;

	private static void check(final String name, final String actual,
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
		check("ladar70523", NpcActionShop.sellRoute(70523), "ladar2");
		check("ladar70805", NpcActionShop.sellRoute(70805), "ladar2");
		check("farlin70537", NpcActionShop.sellRoute(70537), "farlin2");
		check("farlin70807", NpcActionShop.sellRoute(70807), "farlin2");
		check("lien600006", NpcActionShop.sellRoute(600006), "lien2");
		check("lien70804", NpcActionShop.sellRoute(70804), "lien2");
		check("houseFirst50527", NpcActionShop.sellRoute(50527), "house");
		check("houseLast50631", NpcActionShop.sellRoute(50631), "house");
		check("houseMid50620", NpcActionShop.sellRoute(50620), "house");
		check("general70000", NpcActionShop.sellRoute(70000), null);
		check("generalZero", NpcActionShop.sellRoute(0), null);
		check("nearHouse50500", NpcActionShop.sellRoute(50500), null);
		if (failures > 0) {
			System.out.println("NpcActionShopTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionShopTest PASS");
	}
}
