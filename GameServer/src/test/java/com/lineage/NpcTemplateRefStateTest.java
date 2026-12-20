package com.lineage;

import com.lineage.server.model.NpcTemplateRefState;
import com.lineage.server.templates.L1Npc;

/** NpcTemplateRefStateTest NPC 模板參照邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcTemplateRefStateTest {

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
		final NpcTemplateRefState s = new NpcTemplateRefState();
		check("initNull", s.getNpcTemplate() == null, true);

		final L1Npc template = new L1Npc();
		template.set_npcId(45032);
		s.setNpcTemplate(template);
		check("identity", s.getNpcTemplate() == template, true);
		check("npcIdVisible", s.getNpcTemplate().get_npcId() == 45032,
				true);

		final L1Npc other = new L1Npc();
		other.set_npcId(45166);
		s.setNpcTemplate(other);
		check("replaceIdentity", s.getNpcTemplate() == other, true);
		check("replaceNpcId", s.getNpcTemplate().get_npcId() == 45166,
				true);

		s.setNpcTemplate(null);
		check("clearNull", s.getNpcTemplate() == null, true);

		final NpcTemplateRefState second = new NpcTemplateRefState();
		check("instanceIndependent", second.getNpcTemplate() == null, true);

		if (failures > 0) {
			System.out.println("NpcTemplateRefStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcTemplateRefStateTest PASS");
	}
}
