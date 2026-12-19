package com.lineage;

import java.util.Random;

import com.lineage.server.model.PcChanceModifiers;

/** PcChanceModifiers 機率 modifier 邊界測試（無 DB/server，CI 直接執行）。 */
public class PcChanceModifiersTest {

	private static int failures = 0;

	private static void check(final String name, final Object actual, final Object expected) {
		if (expected == null ? actual != null : !expected.equals(actual)) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	/** nextInt(100) 固定回傳指定值（0..99）的 stub。 */
	private static Random stub(final int roll) {
		return new Random() {
			@Override
			public int nextInt(final int bound) {
				return roll;
			}
		};
	}

	public static void main(final String[] args) {
		final PcChanceModifiers m = new PcChanceModifiers();

		// 初始機率 0：不觸發（且不擲骰，stub 值無關）
		check("initDmgAdd", m.rollDmgAdd(stub(0)), null);
		check("initDmgDowe", m.rollDmgDowe(stub(0)), null);

		// set 名實累加：值 10、機率 50
		m.set_dmgAdd(10, 50);
		check("dmgAddRoll49Proc", m.rollDmgAdd(stub(49)), 10);
		check("dmgAddRoll50Miss", m.rollDmgAdd(stub(50)), null);
		check("dmgAddRoll0Proc", m.rollDmgAdd(stub(0)), 10);
		m.set_dmgAdd(5, 50);
		check("dmgAddAccumulatedValue", m.rollDmgAdd(stub(99)), 15);
		m.set_dmgAdd(-15, -100);
		check("dmgAddBackToZeroChance", m.rollDmgAdd(stub(0)), null);

		// 機率 >=100 必觸發、負機率永不觸發、觸發值可為 0（非 null）
		m.set_dmgAdd(0, 100);
		check("dmgAddChance100Value0", m.rollDmgAdd(stub(99)), 0);
		m.set_dmgAdd(7, -150);
		check("dmgAddNegativeChance", m.rollDmgAdd(stub(0)), null);

		// dmgDowe 同形狀、與 dmgAdd 獨立
		m.set_dmgDowe(8, 30);
		check("dmgDoweRoll29Proc", m.rollDmgDowe(stub(29)), 8);
		check("dmgDoweRoll30Miss", m.rollDmgDowe(stub(30)), null);
		m.set_dmgDowe(-8, -30);
		check("dmgDoweBackToZero", m.rollDmgDowe(stub(0)), null);
		m.set_dmgDowe(3, 200);
		check("dmgDoweChance200", m.rollDmgDowe(stub(99)), 3);

		if (failures > 0) {
			System.out.println("PcChanceModifiersTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcChanceModifiersTest PASS");
	}
}
