package com.lineage;

import java.util.Random;

import com.lineage.server.model.PcArmorModifiers;

/** PcArmorModifiers 狀態零件邊界測試（無 DB/server，CI 直接執行）。 */
public class PcArmorModifiersTest {

	private static int failures = 0;

	private static void check(final String name, final double actual, final double expected) {
		if (Math.abs(actual - expected) > 0.0001) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	/** nextInt(bound) 恆回傳固定偏移的 stub，用來鎖隨機區間上下界。 */
	private static Random stubRandom(final int offset) {
		return new Random() {
			@Override
			public int nextInt(final int bound) {
				return offset < 0 ? bound - 1 : offset;
			}
		};
	}

	public static void main(final String[] args) {
		final Random any = stubRandom(0);
		final PcArmorModifiers m = new PcArmorModifiers();

		// 初始全 0
		check("initialArmor", m.getDamageReductionByArmor(any), 0);
		check("initialArmor1", m.getDamageReductionByArmor1(), 0.0);
		check("initialArmor2", m.getDamageReductionByArmor2(), 0.0);
		check("initialReduction", m.getReductionDmg(), 0);
		check("initialMagicReduction", m.getMagicReductionDmg(), 0);

		// 門檻 10 原值回傳（不走隨機）
		m.addDamageReductionByArmor(10);
		check("threshold10", m.getDamageReductionByArmor(stubRandom(-1)), 10);

		// 11 時隨機區間只有 11 本身
		m.addDamageReductionByArmor(1);
		check("threshold11", m.getDamageReductionByArmor(any), 11);

		// 20 時區間 11..20：stub 下界 11、上界 20
		m.addDamageReductionByArmor(9);
		check("range20Low", m.getDamageReductionByArmor(stubRandom(0)), 11);
		check("range20High", m.getDamageReductionByArmor(stubRandom(-1)), 20);

		// 卸下傳負值對稱歸零、再負值原值回傳
		m.addDamageReductionByArmor(-20);
		check("unequipToZero", m.getDamageReductionByArmor(any), 0);
		m.addDamageReductionByArmor(-3);
		check("negativeRaw", m.getDamageReductionByArmor(any), -3);
		m.addDamageReductionByArmor(3);

		// Armor1 比例單位：加 50 得 0.5，卸下歸零
		m.addDamageReductionByArmor1(50);
		check("armor1Percent", m.getDamageReductionByArmor1(), 0.5);
		m.addDamageReductionByArmor1(-50);
		check("armor1Unequip", m.getDamageReductionByArmor1(), 0.0);

		// Armor2 原始值單位（與 Armor1 不對稱，鎖定現況）：加 3 得 3.0
		m.addDamageReductionByArmor2(3);
		check("armor2Raw", m.getDamageReductionByArmor2(), 3.0);
		m.addDamageReductionByArmor2(-3);
		check("armor2Unequip", m.getDamageReductionByArmor2(), 0.0);

		// 套裝兩欄獨立累積不互串
		m.addReductionDmg(7);
		m.addMagicReductionDmg(4);
		check("reductionIndependent", m.getReductionDmg(), 7);
		check("magicReductionIndependent", m.getMagicReductionDmg(), 4);
		m.addReductionDmg(-7);
		m.addMagicReductionDmg(-4);
		check("reductionUnequip", m.getReductionDmg(), 0);
		check("magicReductionUnequip", m.getMagicReductionDmg(), 0);

		if (failures > 0) {
			System.out.println("PcArmorModifiersTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcArmorModifiersTest PASS");
	}
}
