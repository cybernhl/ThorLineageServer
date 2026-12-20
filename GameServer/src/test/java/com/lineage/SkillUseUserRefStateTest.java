package com.lineage;

import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.skill.SkillUseUserRefState;

/** SkillUseUserRefStateTest 技能施放者參照邊界測試（無 DB/server，CI 直接執行）。 */
public class SkillUseUserRefStateTest {

	private static int failures = 0;

	private static void check(final String name, final boolean actual,
			final boolean expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected
					+ " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final SkillUseUserRefState s = new SkillUseUserRefState();
		check("initUserNull", s.getUser() == null, true);
		check("initPlayerNull", s.getPlayer() == null, true);

		// PC 施放：呼叫端連動 user 與 player 同一實例
		final L1PcInstance pc = new L1PcInstance(null);
		s.setPlayer(pc);
		s.setUser(s.getPlayer());
		check("playerIdentity", s.getPlayer() == pc, true);
		check("userSameAsPlayer", s.getUser() == pc, true);

		// NPC 施放：user 換 npc、player 不連動（零件不強制同步）
		final L1NpcInstance npc = new L1NpcInstance(null);
		s.setUser(npc);
		check("userNpcIdentity", s.getUser() == npc, true);
		check("playerNotSynced", s.getPlayer() == pc, true);

		s.setUser(null);
		check("userClearNull", s.getUser() == null, true);
		check("playerIndependent", s.getPlayer() == pc, true);
		s.setPlayer(null);
		check("playerClearNull", s.getPlayer() == null, true);

		final SkillUseUserRefState other = new SkillUseUserRefState();
		check("instanceUserIndependent", other.getUser() == null, true);
		check("instancePlayerIndependent", other.getPlayer() == null, true);

		if (failures > 0) {
			System.out.println("SkillUseUserRefStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("SkillUseUserRefStateTest PASS");
	}
}
