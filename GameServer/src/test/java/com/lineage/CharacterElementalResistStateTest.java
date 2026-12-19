package com.lineage;

import com.lineage.server.model.CharacterElementalResistState;

/** CharacterElementalResistStateTest 元素抗性邊界測試（無 DB/server，CI 直接執行）。 */
public class CharacterElementalResistStateTest {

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
		final CharacterElementalResistState s = new CharacterElementalResistState();

		check("initWind", s.getWind(), 0);
		check("initWater", s.getWater(), 0);
		check("initFire", s.getFire(), 0);
		check("initEarth", s.getEarth(), 0);
		check("initAddAttrKind", s.getAddAttrKind(), 0);

		s.addWind(50);
		check("wind50", s.getWind(), 50);
		s.addWind(77);
		check("wind127Edge", s.getWind(), 127);
		s.addWind(100);
		check("windClampHigh", s.getWind(), 127);
		s.addWind(-100);
		check("windTrueKept127", s.getWind(), 127);
		s.addWind(-10);
		check("windBack117", s.getWind(), 117);

		s.addWater(-128);
		check("waterMinus128Edge", s.getWater(), -128);
		s.addWater(-50);
		check("waterClampLow", s.getWater(), -128);
		s.addWater(50);
		check("waterTrueKeptMinus128", s.getWater(), -128);
		s.addWater(10);
		check("waterBackMinus118", s.getWater(), -118);

		s.addFire(126);
		check("fire126", s.getFire(), 126);
		s.addFire(1);
		check("fire127", s.getFire(), 127);
		s.addEarth(-127);
		check("earthMinus127", s.getEarth(), -127);
		s.addEarth(-1);
		check("earthMinus128", s.getEarth(), -128);

		s.setAddAttrKind(3);
		check("addAttrKind3", s.getAddAttrKind(), 3);
		s.setAddAttrKind(-1);
		check("addAttrKindNegNoClamp", s.getAddAttrKind(), -1);

		final CharacterElementalResistState other = new CharacterElementalResistState();
		check("independenceWind", other.getWind(), 0);
		check("independenceKind", other.getAddAttrKind(), 0);

		if (failures > 0) {
			System.out.println("CharacterElementalResistStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CharacterElementalResistStateTest PASS");
	}
}
