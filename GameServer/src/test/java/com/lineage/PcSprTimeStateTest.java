package com.lineage;

import com.lineage.server.model.PcSprTimeState;

/** PcSprTimeState 封包接收速度紀錄邊界測試（無 DB/server，CI 直接執行）。 */
public class PcSprTimeStateTest {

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
		final PcSprTimeState s = new PcSprTimeState();

		check("initMove", s.get_spr_move_time(), 0);
		check("initAttack", s.get_spr_attack_time(), 0);
		check("initSkill", s.get_spr_skill_time(), 0);

		s.set_spr_move_time(1000L);
		s.set_spr_attack_time(2000L);
		s.set_spr_skill_time(3000L);
		check("move", s.get_spr_move_time(), 1000L);
		check("attack", s.get_spr_attack_time(), 2000L);
		check("skill", s.get_spr_skill_time(), 3000L);

		// long 原值存取無夾取、三欄獨立
		s.set_spr_move_time(Long.MAX_VALUE);
		check("moveMax", s.get_spr_move_time(), Long.MAX_VALUE);
		check("attackIndependent", s.get_spr_attack_time(), 2000L);
		s.set_spr_skill_time(-1L);
		check("skillNegative", s.get_spr_skill_time(), -1L);
		check("moveIndependent", s.get_spr_move_time(), Long.MAX_VALUE);

		if (failures > 0) {
			System.out.println("PcSprTimeStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcSprTimeStateTest PASS");
	}
}
