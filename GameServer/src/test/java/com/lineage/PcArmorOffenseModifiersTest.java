package com.lineage;

import com.lineage.server.model.PcArmorOffenseModifiers;

/** PcArmorOffenseModifiers 狀態零件邊界測試（無 DB/server，CI 直接執行）。 */
public class PcArmorOffenseModifiersTest {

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
		final PcArmorOffenseModifiers m = new PcArmorOffenseModifiers();

		// 初始全 0
		check("initialHit", m.getHitModifierByArmor(), 0);
		check("initialDmg", m.getDmgModifierByArmor(), 0);
		check("initialBowHit", m.getBowHitModifierByArmor(), 0);
		check("initialBowDmg", m.getBowDmgModifierByArmor(), 0);

		// 四欄獨立累積不互串
		m.addHitModifierByArmor(3);
		m.addDmgModifierByArmor(5);
		m.addBowHitModifierByArmor(7);
		m.addBowDmgModifierByArmor(11);
		check("hitIndependent", m.getHitModifierByArmor(), 3);
		check("dmgIndependent", m.getDmgModifierByArmor(), 5);
		check("bowHitIndependent", m.getBowHitModifierByArmor(), 7);
		check("bowDmgIndependent", m.getBowDmgModifierByArmor(), 11);

		// 多件裝備疊加
		m.addHitModifierByArmor(2);
		check("hitStacked", m.getHitModifierByArmor(), 5);

		// 卸下傳負值對稱歸零
		m.addHitModifierByArmor(-5);
		m.addDmgModifierByArmor(-5);
		m.addBowHitModifierByArmor(-7);
		m.addBowDmgModifierByArmor(-11);
		check("hitUnequipToZero", m.getHitModifierByArmor(), 0);
		check("dmgUnequipToZero", m.getDmgModifierByArmor(), 0);
		check("bowHitUnequipToZero", m.getBowHitModifierByArmor(), 0);
		check("bowDmgUnequipToZero", m.getBowDmgModifierByArmor(), 0);

		// 負值原值回傳（無夾取，既有行為）
		m.addHitModifierByArmor(-4);
		m.addBowDmgModifierByArmor(-1);
		check("hitNegativeRaw", m.getHitModifierByArmor(), -4);
		check("bowDmgNegativeRaw", m.getBowDmgModifierByArmor(), -1);

		if (failures > 0) {
			System.out.println("PcArmorOffenseModifiersTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcArmorOffenseModifiersTest PASS");
	}
}
