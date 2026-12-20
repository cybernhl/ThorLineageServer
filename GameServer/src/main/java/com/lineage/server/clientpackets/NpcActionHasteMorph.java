package com.lineage.server.clientpackets;

import static com.lineage.server.model.skill.L1SkillId.STATUS_HASTE;

import com.lineage.echo.ClientExecutor;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_ServerMessage;
import com.lineage.server.serverpackets.S_SkillHaste;
import com.lineage.server.serverpackets.S_SkillSound;

/**
 * 加速師/變身專門家 handler（實體拆解第一百五十六輪自
 * C_NPCAction 主鏈抽出）：haste（npcId 70514 才加速
 * 1600 秒、訊息 183、音效 755）與八種 nbmorph 變身
 * 逐字搬移；變身對照抽純函式 morphPolyId，未知回 -1
 * （主鏈八分支合一分派、位置不變）。主鏈分派順序不變。
 * Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionHasteMorph {

	private NpcActionHasteMorph() {
	}

	/** nbmorph 選項對應 polyId，未知回 -1。 */
	public static int morphPolyId(final String s) {
		if (s.equalsIgnoreCase("skeleton nbmorph")) {
			return 2374;
		} else if (s.equalsIgnoreCase("lycanthrope nbmorph")) {
			return 3874;
		} else if (s.equalsIgnoreCase("shelob nbmorph")) {
			return 95;
		} else if (s.equalsIgnoreCase("ghoul nbmorph")) {
			return 3873;
		} else if (s.equalsIgnoreCase("ghast nbmorph")) {
			return 3875;
		} else if (s.equalsIgnoreCase("atuba orc nbmorph")) {
			return 3868;
		} else if (s.equalsIgnoreCase("skeleton axeman nbmorph")) {
			return 2376;
		} else if (s.equalsIgnoreCase("troll nbmorph")) {
			return 3878;
		}
		return -1;
	}

	public static void haste(final L1PcInstance pc,
			final L1NpcInstance npc, final NpcActionContext ctx) {
		final int npcid = npc.getNpcTemplate().get_npcId();
		if (npcid == 70514) {
			pc.sendPackets(new S_ServerMessage(183));
			pc.sendPackets(new S_SkillHaste(pc.getId(), 1, 1600));
			pc.broadcastPacketAll(new S_SkillHaste(pc.getId(), 1, 0));
			pc.sendPacketsX8(new S_SkillSound(pc.getId(), 755));
			pc.setMoveSpeed(1);
			pc.setSkillEffect(STATUS_HASTE, 1600 * 1000);
			ctx.htmlid = ""; // ウィンドウを消す
		}
	}

	public static void morph(final ClientExecutor client, final String s,
			final NpcActionContext ctx) {
		NpcActionPolyHandler.poly(client, morphPolyId(s));
		ctx.htmlid = ""; // ウィンドウを消す
	}
}
