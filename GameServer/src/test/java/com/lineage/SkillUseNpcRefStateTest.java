package com.lineage;

import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.skill.SkillUseNpcRefState;

/** SkillUseNpcRefStateTest 技能 NPC 參照邊界測試（無 DB/server，CI 直接執行）。 */
public class SkillUseNpcRefStateTest {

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
		final SkillUseNpcRefState s = new SkillUseNpcRefState();
		check("initNpcNull", s.getNpc() == null, true);
		check("initTargetNpcNull", s.getTargetNpc() == null, true);

		final L1NpcInstance npc = new L1NpcInstance(null);
		final L1NpcInstance target = new L1NpcInstance(null);
		s.setNpc(npc);
		check("npcIdentity", s.getNpc() == npc, true);
		check("targetStillNull", s.getTargetNpc() == null, true);
		s.setTargetNpc(target);
		check("targetIdentity", s.getTargetNpc() == target, true);
		check("npcIndependent", s.getNpc() == npc, true);

		s.setNpc(null);
		check("npcClearNull", s.getNpc() == null, true);
		check("targetIndependent", s.getTargetNpc() == target, true);
		s.setTargetNpc(null);
		check("targetClearNull", s.getTargetNpc() == null, true);

		final SkillUseNpcRefState other = new SkillUseNpcRefState();
		check("instanceNpcIndependent", other.getNpc() == null, true);
		check("instanceTargetIndependent", other.getTargetNpc() == null,
				true);

		if (failures > 0) {
			System.out.println("SkillUseNpcRefStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("SkillUseNpcRefStateTest PASS");
	}
}
