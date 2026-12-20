package com.lineage;

import com.lineage.server.model.CharacterLifeState;

/** CharacterLifeStateTest 角色生命/雜項邊界測試（無 DB/server，CI 直接執行）。 */
public class CharacterLifeStateTest {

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

	private static void checkBool(final String name, final boolean actual,
			final boolean expected) {
		check(name, actual ? 1 : 0, expected ? 1 : 0);
	}

	public static void main(final String[] args) {
		final CharacterLifeState s = new CharacterLifeState();
		checkBool("initDead", s.isDead(), false);
		check("initStatus", s.getStatus(), 0);
		check("initTmp", s.getTmp(), 0);
		check("initTmpMr", s.getTmpMr(), 0);
		check("initDodge", s.getDodge(), 0);
		check("initDodgeDown", s.getDodgeDown(), 0);
		check("initBloodletting", s.getBloodletting(), 0);
		check("initInnKeyId", s.getInnKeyId(), 0);
		check("initInnRoom", s.getInnRoomNumber(), 0);
		checkBool("initHall", s.isHall(), false);
		s.setDead(true);
		checkBool("deadTrue", s.isDead(), true);
		s.setStatus(3);
		check("status3", s.getStatus(), 3);
		s.setTmp(-5);
		check("tmpNegative", s.getTmp(), -5);
		s.setTmpMr(7);
		check("tmpMr7", s.getTmpMr(), 7);
		s.addDodge(4);
		check("dodge4", s.getDodge(), 4);
		s.addDodge(99);
		check("dodgeClamp10", s.getDodge(), 10);
		s.addDodge(-99);
		check("dodgeClamp0", s.getDodge(), 0);
		s.addDodgeDown(10);
		check("dodgeDown10", s.getDodgeDown(), 10);
		s.addDodgeDown(1);
		check("dodgeDownClamp10", s.getDodgeDown(), 10);
		s.addDodgeDown(-20);
		check("dodgeDownClamp0", s.getDodgeDown(), 0);
		s.setBloodletting(2);
		check("bloodletting2", s.getBloodletting(), 2);
		s.setInnKeyId(11);
		check("innKeyId11", s.getInnKeyId(), 11);
		s.setInnRoomNumber(12);
		check("innRoom12", s.getInnRoomNumber(), 12);
		s.setHall(true);
		checkBool("hallTrue", s.isHall(), true);
		final CharacterLifeState other = new CharacterLifeState();
		checkBool("independenceDead", other.isDead(), false);
		check("independenceDodge", other.getDodge(), 0);
		if (failures > 0) {
			System.out.println("CharacterLifeStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CharacterLifeStateTest PASS");
	}
}
