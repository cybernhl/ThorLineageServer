package com.lineage;

import com.lineage.server.model.CharacterRegistState;

/** CharacterRegistStateTest 狀態抗性邊界測試（無 DB/server，CI 直接執行）。 */
public class CharacterRegistStateTest {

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
		final CharacterRegistState s = new CharacterRegistState();

		check("initStun", s.getRegistStun(), 0);
		check("initStone", s.getRegistStone(), 0);
		check("initSleep", s.getRegistSleep(), 0);
		check("initFreeze", s.getRegistFreeze(), 0);
		check("initSustain", s.getRegistSustain(), 0);
		check("initBlind", s.getRegistBlind(), 0);
		s.addRegistStun(127);
		check("stun127Edge", s.getRegistStun(), 127);
		s.addRegistStun(50);
		check("stunClampHigh", s.getRegistStun(), 127);
		s.addRegistStun(-50);
		check("stunTrueKept127", s.getRegistStun(), 127);
		s.addRegistStun(-1);
		check("stunBack126", s.getRegistStun(), 126);
		s.addRegistStone(-128);
		check("stoneMinus128Edge", s.getRegistStone(), -128);
		s.addRegistStone(-10);
		check("stoneClampLow", s.getRegistStone(), -128);
		s.addRegistSleep(30);
		check("sleep30", s.getRegistSleep(), 30);
		s.add_regist_freeze(-30);
		check("freezeMinus30", s.getRegistFreeze(), -30);
		s.addRegistSustain(200);
		check("sustainClamp", s.getRegistSustain(), 127);
		s.addRegistBlind(-200);
		check("blindClamp", s.getRegistBlind(), -128);
		final CharacterRegistState other = new CharacterRegistState();
		check("independence", other.getRegistStun(), 0);

		if (failures > 0) {
			System.out.println("CharacterRegistStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CharacterRegistStateTest PASS");
	}
}
