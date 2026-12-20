package com.lineage;

import com.lineage.server.clientpackets.NpcActionAdvisorHealer;

/**
 * NpcActionAdvisorHealerTest 村莊顧問治療師參數邊界測試
 * （無 DB/server，CI 直接執行）。
 */
public class NpcActionAdvisorHealerTest {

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
		check("advisor70534", NpcActionAdvisorHealer.isAdvisorNpc(70534) ? 1 : 0, 1);
		check("advisor70876", NpcActionAdvisorHealer.isAdvisorNpc(70876) ? 1 : 0, 1);
		check("advisor70512No", NpcActionAdvisorHealer.isAdvisorNpc(70512) ? 1 : 0, 0);
		check("healer70512", NpcActionAdvisorHealer.isHealerNpc(70512) ? 1 : 0, 1);
		check("healer71037", NpcActionAdvisorHealer.isHealerNpc(71037) ? 1 : 0, 1);
		check("healer71030", NpcActionAdvisorHealer.isHealerNpc(71030) ? 1 : 0, 1);
		check("group71002No", NpcActionAdvisorHealer.isAdvisorHealerNpc(71002) ? 1 : 0, 0);
		check("routeR", NpcActionAdvisorHealer.advisorRoute("r"), 1);
		check("routeT", NpcActionAdvisorHealer.advisorRoute("T"), 2);
		check("routeC", NpcActionAdvisorHealer.advisorRoute("c"), 3);
		check("routeUnknown", NpcActionAdvisorHealer.advisorRoute("0"), 0);
		check("healMin", NpcActionAdvisorHealer.healHp(0), 70);
		check("healMax", NpcActionAdvisorHealer.healHp(20), 90);
		check("westCost", NpcActionAdvisorHealer.westHealCost(), 5);
		if (failures > 0) {
			System.out.println("NpcActionAdvisorHealerTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionAdvisorHealerTest PASS");
	}
}
