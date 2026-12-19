package com.lineage;

import com.lineage.server.model.CharacterCombatModifierState;

/** CharacterCombatModifierStateTest 戰鬥修正邊界測試（無 DB/server，CI 直接執行）。 */
public class CharacterCombatModifierStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final CharacterCombatModifierState s = new CharacterCombatModifierState();

		check("initChit", (long) (s.getChit() * 10), 0);
		check("initDmgup", s.getDmgup(), 0);
		check("initBowDmgup", s.getBowDmgup(), 0);
		check("initHitup", s.getHitup(), 0);
		check("initBowHitup", s.getBowHitup(), 0);
		check("initMr", s.getMr(), 0);
		check("initTrueMr", s.getTrueMr(), 0);
		check("initSpAdd", s.getSpAdd(), 0);

		s.addChit(1.5);
		s.addChit(-0.5);
		check("chitAccum", (long) (s.getChit() * 10), 10);

		s.addDmgup(200);
		check("dmgupClampHigh", s.getDmgup(), 127);
		s.addDmgup(-50);
		check("dmgupTrueKept", s.getDmgup(), 127);
		s.addDmgup(-30);
		check("dmgupBack120", s.getDmgup(), 120);
		s.addBowDmgup(-200);
		check("bowDmgupClampLow", s.getBowDmgup(), -128);
		s.addHitup(127);
		check("hitup127Edge", s.getHitup(), 127);
		s.addBowHitup(-128);
		check("bowHitupMinus128Edge", s.getBowHitup(), -128);

		s.addMr(50);
		check("mr50", s.getMr(), 50);
		check("trueMr50", s.getTrueMr(), 50);
		s.addMr(-60);
		check("mrFloor0", s.getMr(), 0);
		check("trueMrNegKept", s.getTrueMr(), -10);
		s.addMr(15);
		check("mrBack5", s.getMr(), 5);
		s.setMr(0);
		check("setMr0", s.getMr(), 0);
		s.setMr(-5);
		check("setMrNegFloor", s.getMr(), 0);
		check("setMrNegTrue", s.getTrueMr(), -5);
		s.setMr(1000);
		check("mrNoUpperClamp", s.getMr(), 1000);

		s.addSp(3);
		s.addSp(-5);
		check("spAddNegNoClamp", s.getSpAdd(), -2);

		final CharacterCombatModifierState other = new CharacterCombatModifierState();
		check("independence", other.getMr(), 0);

		if (failures > 0) {
			System.out.println("CharacterCombatModifierStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CharacterCombatModifierStateTest PASS");
	}
}
