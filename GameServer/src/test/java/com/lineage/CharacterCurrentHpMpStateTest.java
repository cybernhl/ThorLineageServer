package com.lineage;

import com.lineage.server.model.CharacterCurrentHpMpState;

/** CharacterCurrentHpMpStateTest 目前 HP/MP 邊界測試（無 DB/server，CI 直接執行）。 */
public class CharacterCurrentHpMpStateTest {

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
		final CharacterCurrentHpMpState s = new CharacterCurrentHpMpState();

		check("initHp", s.getCurrentHp(), 0);
		check("initMp", s.getCurrentMp(), 0);
		check("initSecHp", s.getSecHp(), -1);
		s.setCurrentHp(50, 100);
		check("hp50", s.getCurrentHp(), 50);
		s.setCurrentHp(100, 100);
		check("hpExactMax", s.getCurrentHp(), 100);
		s.setCurrentHp(150, 100);
		check("hpClampMax", s.getCurrentHp(), 100);
		s.setCurrentHp(-5, 100);
		check("hpNegativeNoLowerClamp", s.getCurrentHp(), -5);
		s.setCurrentHp(10, 0);
		check("hpMaxZeroClampsToZero", s.getCurrentHp(), 0);
		s.setCurrentHpDirect(999);
		check("hpDirectNoClamp", s.getCurrentHp(), 999);
		s.clampToMaxHp(300);
		check("hpClampToMax300", s.getCurrentHp(), 300);
		s.clampToMaxHp(500);
		check("hpClampToHigherKeeps", s.getCurrentHp(), 300);
		s.setCurrentMp(30, 80);
		check("mp30", s.getCurrentMp(), 30);
		s.setCurrentMp(999, 80);
		check("mpClampMax", s.getCurrentMp(), 80);
		s.setCurrentMp(-1, 80);
		check("mpNegativeNoLowerClamp", s.getCurrentMp(), -1);
		s.setCurrentMpDirect(12345);
		check("mpDirectNoClamp", s.getCurrentMp(), 12345);
		s.clampToMaxMp(100);
		check("mpClampToMax100", s.getCurrentMp(), 100);
		s.setSecHp(42);
		check("secHp42", s.getSecHp(), 42);

		final CharacterCurrentHpMpState other = new CharacterCurrentHpMpState();
		check("independenceHp", other.getCurrentHp(), 0);
		check("independenceSecHp", other.getSecHp(), -1);

		if (failures > 0) {
			System.out.println("CharacterCurrentHpMpStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CharacterCurrentHpMpStateTest PASS");
	}
}
