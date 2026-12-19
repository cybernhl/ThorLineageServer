package com.lineage;

import com.lineage.server.model.CharacterLawfulHeadingState;

/** CharacterLawfulHeadingStateTest 正義值/面向邊界測試（無 DB/server，CI 直接執行）。 */
public class CharacterLawfulHeadingStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	private static void checkBool(final String name, final boolean actual, final boolean expected) {
		check(name, actual ? 1 : 0, expected ? 1 : 0);
	}

	public static void main(final String[] args) {
		final CharacterLawfulHeadingState s = new CharacterLawfulHeadingState();

		check("initLawful", s.getLawful(), 0);
		check("initHeading", s.getHeading(), 0);
		s.setLawful(1000);
		check("lawful1000", s.getLawful(), 1000);
		s.setLawful(99999);
		check("setLawfulNoClamp", s.getLawful(), 99999);
		s.setLawful(32760);
		s.addLawful(100);
		check("addLawfulClampHigh", s.getLawful(), 32767);
		s.setLawful(-32760);
		s.addLawful(-100);
		check("addLawfulClampLow", s.getLawful(), -32768);
		s.setLawful(0);
		s.addLawful(32767);
		check("addLawfulExactHigh", s.getLawful(), 32767);
		s.addLawful(-65535);
		check("addLawfulExactLow", s.getLawful(), -32768);
		s.setHeading(7);
		check("heading7", s.getHeading(), 7);
		s.setHeading(99);
		check("headingNoRangeCheck", s.getHeading(), 99);
		s.setHeading(-1);
		check("headingNegative", s.getHeading(), -1);

		final CharacterLawfulHeadingState other = new CharacterLawfulHeadingState();
		check("independenceLawful", other.getLawful(), 0);
		check("independenceHeading", other.getHeading(), 0);


		if (failures > 0) {
			System.out.println("CharacterLawfulHeadingStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CharacterLawfulHeadingStateTest PASS");
	}
}
