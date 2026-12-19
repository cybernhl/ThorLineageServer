package com.lineage;

import com.lineage.server.model.CharacterBaseStatState;

/** CharacterBaseStatStateTest 基礎能力邊界測試（無 DB/server，CI 直接執行）。 */
public class CharacterBaseStatStateTest {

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
		final CharacterBaseStatState s = new CharacterBaseStatState();

		check("initMaxHp", s.getMaxHp(), 0);
		check("initMaxMp", s.getMaxMp(), 0);
		check("initAc10", s.getAc(), 10);
		check("initStr", s.getStr(), 0);
		check("initWis", s.getWis(), 0);

		check("setMaxHpRet", s.setMaxHp(1000), 1000);
		check("setMaxHp0Clamp1", s.setMaxHp(0), 1);
		check("setMaxHpOver", s.setMaxHp(600000), 500000);
		check("addMaxHpTrueKept", s.addMaxHp(-50000), 500000);
		check("addMaxHpBack", s.addMaxHp(-100000), 450000);

		check("setMaxMpRet", s.setMaxMp(500), 500);
		check("setMaxMpNegClamp0", s.setMaxMp(-1), 0);
		check("setMaxMpOver", s.setMaxMp(40000), 32767);
		check("addMaxMpTrueKept", s.addMaxMp(-1000), 32767);

		s.setAc(100);
		check("acClamp44", s.getAc(), 44);
		s.addAc(-200);
		check("acBackMinus100", s.getAc(), -100);
		s.setAc(-300);
		check("acClampMinus211", s.getAc(), -211);

		s.setStr(0);
		check("strClamp1", s.getStr(), 1);
		s.setStr(300);
		check("strClamp254", s.getStr(), 254);
		s.addStr(-100);
		check("strTrue200", s.getStr(), 200);
		s.setCon(50);
		check("con50", s.getCon(), 50);
		s.setDex(51);
		check("dex51", s.getDex(), 51);
		s.setCha(52);
		check("cha52", s.getCha(), 52);
		s.setInt(53);
		check("int53", s.getInt(), 53);
		s.setWis(54);
		check("wis54", s.getWis(), 54);
		s.setStr(70000);
		check("strShortTruncDisplay254", s.getStr(), 254);
		s.addStr(0);
		check("strTrueTruncated4464Clamp254", s.getStr(), 254);

		final CharacterBaseStatState other = new CharacterBaseStatState();
		check("independenceAc", other.getAc(), 10);

		if (failures > 0) {
			System.out.println("CharacterBaseStatStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CharacterBaseStatStateTest PASS");
	}
}
