package com.lineage;

import com.lineage.server.model.CharacterProfileState;

/** CharacterProfileStateTest 角色基本資料邊界測試（無 DB/server，CI 直接執行）。 */
public class CharacterProfileStateTest {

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

	private static void checkStr(final String name, final String actual,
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
		final CharacterProfileState s = new CharacterProfileState();
		check("initExp", s.getExp(), 0);
		checkStr("initNameNull", s.getName(), null);
		check("initLevel1", s.getLevel(), 1);
		checkStr("initTitleNull", s.getTitle(), null);
		check("initKarma", s.getKarma(), 0);
		s.setExp(123456789012L);
		check("expLong", s.getExp(), 123456789012L);
		s.setExp(-1);
		check("expNegativeKept", s.getExp(), -1);
		s.setName("abc");
		checkStr("name", s.getName(), "abc");
		s.setName(null);
		checkStr("nameNullKept", s.getName(), null);
		s.setLevel(80);
		check("level80", s.getLevel(), 80);
		s.setLevel(0);
		check("levelZeroKept", s.getLevel(), 0);
		s.setTitle("t");
		checkStr("title", s.getTitle(), "t");
		s.setKarma(-100);
		check("karmaNegative", s.getKarma(), -100);
		final CharacterProfileState other = new CharacterProfileState();
		check("independenceLevel", other.getLevel(), 1);
		check("independenceKarma", other.getKarma(), 0);
		if (failures > 0) {
			System.out.println("CharacterProfileStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CharacterProfileStateTest PASS");
	}
}
