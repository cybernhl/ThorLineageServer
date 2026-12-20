package com.lineage.server.clientpackets;

import static com.lineage.server.model.skill.L1SkillId.CKEW_LV50;
import static com.lineage.server.model.skill.L1SkillId.DE_LV30;
import static com.lineage.server.model.skill.L1SkillId.STATUS_CURSE_BARLOG;
import static com.lineage.server.model.skill.L1SkillId.STATUS_CURSE_YAHEE;

import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_ServerMessage;
import com.lineage.server.serverpackets.S_SkillSound;

/**
 * 雅希尾群 npcId handler（實體拆解第一百六十二輪自
 * C_NPCAction 主鏈抽出）：80066 背叛（karma>=10000000
 * 才 setKarma(-1000000)、訊息 1079、betray03）、80071
 * 巴洛古補佐官耳環、80073 巴洛古軍師（先清 DE_LV30/
 * CKEW_LV50、已有 BARLOG 詛咒訊息 79、否則 YAHEE
 * 詛咒 1020 秒、音效 7247、訊息 1127）逐字搬移。
 * 判定抽純函式 canBetray/curseDurationMs。主鏈三分支
 * 合一分派、位置與順序不變。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionYaheeTail {

	private NpcActionYaheeTail() {
	}

	/** 是否屬本群 npcId。 */
	public static boolean isYaheeNpc(final int npcId) {
		return (npcId == 80066) || (npcId == 80071) || (npcId == 80073);
	}

	/** 80066 背叛門檻：karma>=10000000。 */
	public static boolean canBetray(final int karma) {
		return karma >= 10000000;
	}

	/** 背叛後 karma 值。 */
	public static int betrayKarma() {
		return -1000000;
	}

	/** YAHEE 詛咒持續毫秒（1020 秒）。 */
	public static int curseDurationMs() {
		return 1020 * 1000;
	}

	public static void handle(final L1PcInstance pc,
			final L1NpcInstance npc, final String s,
			final NpcActionContext ctx) {
		final int npcId = npc.getNpcTemplate().get_npcId();
		if (npcId == 80066) {
			if (s.equalsIgnoreCase("1")) {
				if (canBetray(pc.getKarma())) {
					pc.setKarma(betrayKarma());
					pc.sendPackets(new S_ServerMessage(1079));
					ctx.htmlid = "betray03";
				}
			}
		} else if (npcId == 80071) {
			ctx.htmlid = NpcActionKarmaAccessory.getBarlogEarring(pc, npc,
					s);
		} else if (npcId == 80073) {
			if (s.equalsIgnoreCase("a")) {
				if (pc.hasSkillEffect(DE_LV30)) {
					pc.removeSkillEffect(DE_LV30);
				}
				if (pc.hasSkillEffect(CKEW_LV50)) {
					pc.removeSkillEffect(CKEW_LV50);
				}
				if (pc.hasSkillEffect(STATUS_CURSE_BARLOG)) {
					// 沒有任何事情發生
					pc.sendPackets(new S_ServerMessage(79));
				} else {
					pc.setSkillEffect(STATUS_CURSE_YAHEE, curseDurationMs());
					pc.sendPacketsX8(new S_SkillSound(pc.getId(), 7247));
					pc.sendPackets(new S_ServerMessage(1127));
				}
			}
		}
	}
}
