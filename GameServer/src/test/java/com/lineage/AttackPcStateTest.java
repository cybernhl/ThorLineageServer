package com.lineage;

import com.lineage.server.model.AttackPcState;

/** AttackPcStateTest PC 攻擊狀態邊界測試（無 DB/server，CI 直接執行）。 */
public class AttackPcStateTest {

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
		final AttackPcState s = new AttackPcState();

		check("initWeaponTotalDamage", s.getWeaponTotalDamage(), 0);
		check("initHitRndZeroQuirk", s.getHitRnd(), 0);
		check("initAttackTypeZeroQuirk", s.getAttackType(), 0);
		s.clampHitRnd();
		check("clampHitRndZeroStays", s.getHitRnd(), 0);
		s.setHitRnd(200);
		s.clampHitRnd();
		check("clampHitRndHigh95", s.getHitRnd(), 95);
		s.setHitRnd(95);
		s.clampHitRnd();
		check("clampHitRndExact95", s.getHitRnd(), 95);
		s.setHitRnd(50);
		s.clampHitRnd();
		check("clampHitRndMidKeeps", s.getHitRnd(), 50);
		s.setHitRnd(-3);
		s.clampHitRnd();
		check("clampHitRndLow0", s.getHitRnd(), 0);
		s.setWeaponTotalDamage(123);
		check("weaponTotalDamage123", s.getWeaponTotalDamage(), 123);
		s.setAttackType((byte) 0x02);
		check("attackType02", s.getAttackType(), 2);

		final AttackPcState other = new AttackPcState();
		check("independenceHitRnd", other.getHitRnd(), 0);
		check("independenceAttackType", other.getAttackType(), 0);


		if (failures > 0) {
			System.out.println("AttackPcStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("AttackPcStateTest PASS");
	}
}
