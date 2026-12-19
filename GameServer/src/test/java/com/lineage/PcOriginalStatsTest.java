package com.lineage;

import com.lineage.server.model.PcOriginalStats;

/** PcOriginalStats original 能力/補正邊界測試（無 DB/server，CI 直接執行）。 */
public class PcOriginalStatsTest {

	private static int failures = 0;

	private static void check(final String name, final int actual, final int expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcOriginalStats s = new PcOriginalStats();
		check("initOriginalStr", s.getOriginalStr(), 0);
		check("initOriginalCon", s.getOriginalCon(), 0);
		check("initOriginalDex", s.getOriginalDex(), 0);
		check("initOriginalCha", s.getOriginalCha(), 0);
		check("initOriginalInt", s.getOriginalInt(), 0);
		check("initOriginalWis", s.getOriginalWis(), 0);
		check("initOriginalAc", s.getOriginalAc(), 0);
		check("initOriginalEr", s.getOriginalEr(), 0);
		check("initOriginalDmgup", s.getOriginalDmgup(), 0);
		check("initOriginalBowDmgup", s.getOriginalBowDmgup(), 0);
		check("initOriginalHitup", s.getOriginalHitup(), 0);
		check("initOriginalBowHitup", s.getOriginalBowHitup(), 0);
		check("initOriginalMr", s.getOriginalMr(), 0);
		check("initOriginalMagicHit", s.getOriginalMagicHit(), 0);
		check("initOriginalMagicCritical", s.getOriginalMagicCritical(), 0);
		check("initOriginalMagicConsumeReduction", s.getOriginalMagicConsumeReduction(), 0);
		check("initOriginalMagicDamage", s.getOriginalMagicDamage(), 0);
		check("initOriginalHpup", s.getOriginalHpup(), 0);
		check("initOriginalMpup", s.getOriginalMpup(), 0);
		s.setOriginalStr(-7);
		s.setOriginalCon(-4);
		s.setOriginalDex(-1);
		s.setOriginalCha(2);
		s.setOriginalInt(5);
		s.setOriginalWis(8);
		s.setOriginalAc(11);
		s.setOriginalEr(14);
		s.setOriginalDmgup(17);
		s.setOriginalBowDmgup(20);
		s.setOriginalHitup(23);
		s.setOriginalBowHitup(26);
		s.setOriginalMr(29);
		s.setOriginalMagicHit(32);
		s.setOriginalMagicCritical(35);
		s.setOriginalMagicConsumeReduction(38);
		s.setOriginalMagicDamage(41);
		s.setOriginalHpup(44);
		s.setOriginalMpup(47);
		check("setOriginalStr", s.getOriginalStr(), -7);
		check("setOriginalCon", s.getOriginalCon(), -4);
		check("setOriginalDex", s.getOriginalDex(), -1);
		check("setOriginalCha", s.getOriginalCha(), 2);
		check("setOriginalInt", s.getOriginalInt(), 5);
		check("setOriginalWis", s.getOriginalWis(), 8);
		check("setOriginalAc", s.getOriginalAc(), 11);
		check("setOriginalEr", s.getOriginalEr(), 14);
		check("setOriginalDmgup", s.getOriginalDmgup(), 17);
		check("setOriginalBowDmgup", s.getOriginalBowDmgup(), 20);
		check("setOriginalHitup", s.getOriginalHitup(), 23);
		check("setOriginalBowHitup", s.getOriginalBowHitup(), 49);
		check("setOriginalMr", s.getOriginalMr(), 29);
		check("setOriginalMagicHit", s.getOriginalMagicHit(), 32);
		check("setOriginalMagicCritical", s.getOriginalMagicCritical(), 35);
		check("setOriginalMagicConsumeReduction", s.getOriginalMagicConsumeReduction(), 38);
		check("setOriginalMagicDamage", s.getOriginalMagicDamage(), 41);
		check("setOriginalHpup", s.getOriginalHpup(), 44);
		check("setOriginalMpup", s.getOriginalMpup(), 47);
		// BowHitup 疊加怪癖：改 Hitup 後 BowHitup getter 跟著變
		s.setOriginalHitup(100);
		check("bowHitupSumsHitup", s.getOriginalBowHitup(), 100 + 26);
		check("hitupAlone", s.getOriginalHitup(), 100);

		if (failures > 0) {
			System.out.println("PcOriginalStatsTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcOriginalStatsTest PASS");
	}
}
