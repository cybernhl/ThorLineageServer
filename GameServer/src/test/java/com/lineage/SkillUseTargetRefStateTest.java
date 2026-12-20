package com.lineage;

import java.util.ArrayList;

import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.skill.SkillUseTargetRefState;
import com.lineage.server.model.skill.TargetStatus;

/** SkillUseTargetRefStateTest 技能目標參照邊界測試（無 DB/server，CI 直接執行）。 */
public class SkillUseTargetRefStateTest {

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
		final SkillUseTargetRefState s = new SkillUseTargetRefState();
		check("initTargetNull", s.getTarget() == null, true);
		check("initTargetListNull", s.getTargetList() == null, true);

		final L1NpcInstance target = new L1NpcInstance(null);
		s.setTarget(target);
		check("targetIdentity", s.getTarget() == target, true);
		check("listStillNull", s.getTargetList() == null, true);

		// 清單回傳本體，呼叫端增刪直接生效
		final ArrayList<TargetStatus> list = new ArrayList<TargetStatus>();
		s.setTargetList(list);
		check("listIdentity", s.getTargetList() == list, true);
		s.getTargetList().add(new TargetStatus(target));
		check("listBodyShared", list.size() == 1, true);
		check("targetIndependent", s.getTarget() == target, true);

		// 目標入替與清除
		final L1NpcInstance summon = new L1NpcInstance(null);
		s.setTarget(summon);
		check("targetSwapped", s.getTarget() == summon, true);
		s.setTarget(null);
		check("targetClearNull", s.getTarget() == null, true);
		s.setTargetList(null);
		check("listClearNull", s.getTargetList() == null, true);

		final SkillUseTargetRefState other = new SkillUseTargetRefState();
		check("instanceTargetIndependent", other.getTarget() == null, true);
		check("instanceListIndependent", other.getTargetList() == null, true);

		if (failures > 0) {
			System.out.println("SkillUseTargetRefStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("SkillUseTargetRefStateTest PASS");
	}
}
