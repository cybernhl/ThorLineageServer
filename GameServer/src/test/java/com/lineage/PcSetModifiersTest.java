package com.lineage;

import com.lineage.server.model.PcSetModifiers;

/** PcSetModifiers 套裝/鄰近 modifier 邊界測試（無 DB/server，CI 直接執行）。 */
public class PcSetModifiersTest {

	private static int failures = 0;

	private static void check(final String name, final double actual, final double expected) {
		if (Math.abs(actual - expected) > 0.000001) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcSetModifiers m = new PcSetModifiers();

		check("initMagicDmg", m.get_magic_modifier_dmg(), 0);
		check("initDmgDown", m.get_dmgDown(), 0);
		check("initEvasion", m.get_evasion(), 0);
		check("initExpAdd", m.getExpAdd(), 0.0);

		// 套裝魔傷 add/卸下對稱、負值無夾取
		m.add_magic_modifier_dmg(5);
		m.add_magic_modifier_dmg(3);
		check("magicDmgSum", m.get_magic_modifier_dmg(), 8);
		m.add_magic_modifier_dmg(-8);
		check("magicDmgZero", m.get_magic_modifier_dmg(), 0);
		m.add_magic_modifier_dmg(-2);
		check("magicDmgNegative", m.get_magic_modifier_dmg(), -2);

		// set_dmgDown 是賦值不是累加（既有不一致鎖定）
		m.set_dmgDown(10);
		check("dmgDownSet", m.get_dmgDown(), 10);
		m.set_dmgDown(4);
		check("dmgDownOverwriteNotAdd", m.get_dmgDown(), 4);
		m.set_dmgDown(-1);
		check("dmgDownNegative", m.get_dmgDown(), -1);

		// set_evasion 名 set 實累加
		m.set_evasion(30);
		m.set_evasion(20);
		check("evasionAccumulates", m.get_evasion(), 50);
		m.set_evasion(-50);
		check("evasionZero", m.get_evasion(), 0);

		// set_expadd 名 set 實以 i/100 累加
		m.set_expadd(10);
		check("expAdd10", m.getExpAdd(), 0.10);
		m.set_expadd(5);
		check("expAddAccumulates", m.getExpAdd(), 0.15);
		m.set_expadd(-15);
		check("expAddZero", m.getExpAdd(), 0.0);
		m.set_expadd(-50);
		check("expAddNegative", m.getExpAdd(), -0.5);

		if (failures > 0) {
			System.out.println("PcSetModifiersTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcSetModifiersTest PASS");
	}
}
