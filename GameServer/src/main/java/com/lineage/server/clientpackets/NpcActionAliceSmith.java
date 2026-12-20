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
 * 軍師/鍛冶屋 npcId 群 handler（實體拆解第一百六十輪自
 * C_NPCAction 主鏈抽出）：80052 詛咒（先清 DE_LV30/
 * CKEW_LV50、已有 YAHEE 詛咒訊息 79、否則 BARLOG
 * 1500 秒＋音效 7246＋訊息 1127）與 80053 alice
 * 製作（材料掃描順序 40991,196..203、karmaLevel 門檻
 * -1..-8、ctx 製作欄位）逐字搬移。參數表抽純函式
 * aliceParams。主鏈兩分支合一分派、位置與順序不變。
 * Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionAliceSmith {

	private NpcActionAliceSmith() {
	}

	/** 是否屬本群 npcId。 */
	public static boolean isSmithNpc(final int npcId) {
		return (npcId == 80052) || (npcId == 80053);
	}

	/**
	 * alice 製作參數 {材料0, 數量0, 產出, karmaLevel 門檻,
	 * success 編號}；203/未知全 0。
	 */
	public static int[] aliceParams(final int materialId) {
		switch (materialId) {
		case 40991:
			return new int[] { 40995, 100, 196, -1, 1 };
		case 196:
			return new int[] { 40997, 100, 197, -2, 2 };
		case 197:
			return new int[] { 40990, 100, 198, -3, 3 };
		case 198:
			return new int[] { 40994, 50, 199, -4, 4 };
		case 199:
			return new int[] { 40993, 50, 200, -5, 5 };
		case 200:
			return new int[] { 40998, 50, 201, -6, 6 };
		case 201:
			return new int[] { 40996, 10, 202, -7, 7 };
		case 202:
			return new int[] { 40992, 10, 203, -8, 8 };
		default:
			return new int[] { 0, 0, 0, 0, 0 };
		}
	}

	/** 材料掃描順序（第一個持有的為準）。 */
	public static int[] materialScanOrder() {
		return new int[] { 40991, 196, 197, 198, 199, 200, 201, 202,
				203 };
	}

	public static void handle(final L1PcInstance pc,
			final L1NpcInstance npc, final String s,
			final NpcActionContext ctx) {
		final int npcId = npc.getNpcTemplate().get_npcId();
		if (npcId == 80052) {
			if (s.equalsIgnoreCase("a")) {
				if (pc.hasSkillEffect(DE_LV30)) {
					pc.removeSkillEffect(DE_LV30);
				}
				if (pc.hasSkillEffect(CKEW_LV50)) {
					pc.removeSkillEffect(CKEW_LV50);
				}
				if (pc.hasSkillEffect(STATUS_CURSE_YAHEE)) {
					pc.sendPackets(new S_ServerMessage(79));
				} else {
					pc.setSkillEffect(STATUS_CURSE_BARLOG, 1500 * 1000);
					pc.sendPacketsX8(new S_SkillSound(pc.getId(), 7246));
					pc.sendPackets(new S_ServerMessage(1127));
				}
			}
		} else if (npcId == 80053) {
			final int karmaLevel = pc.getKarmaLevel();
			if (s.equalsIgnoreCase("a")) {
				int aliceMaterialId = 0;
				for (final int id : materialScanOrder()) {
					if (pc.getInventory().checkItem(id)) {
						aliceMaterialId = id;
						break;
					}
				}
				if (aliceMaterialId == 0) {
					ctx.htmlid = "alice_no";
				} else if (aliceMaterialId == 203) {
					ctx.htmlid = "alice_8";
				} else {
					final int[] params = aliceParams(aliceMaterialId);
					if (karmaLevel <= params[3]) {
						ctx.materials = new int[] { params[0], 40718,
								aliceMaterialId };
						ctx.counts = new int[] { params[1], 100, 1 };
						ctx.createitem = new int[] { params[2] };
						ctx.createcount = new int[] { 1 };
						ctx.successHtmlid = "alice_" + params[4];
						ctx.failureHtmlid = "alice_no";
					} else if (aliceMaterialId == 40991) {
						ctx.htmlid = "aliceyet";
					} else {
						ctx.htmlid = "alice_" + (params[4] - 1);
					}
				}
			}
		}
	}
}
