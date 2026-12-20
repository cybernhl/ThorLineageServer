package com.lineage.server.clientpackets;

import java.util.Random;

import com.lineage.server.model.L1Object;
import com.lineage.server.model.L1TownLocation;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.item.L1ItemId;
import com.lineage.server.serverpackets.S_HPUpdate;
import com.lineage.server.serverpackets.S_MPUpdate;
import com.lineage.server.serverpackets.S_PacketBoxHpMsg;
import com.lineage.server.serverpackets.S_ServerMessage;
import com.lineage.server.serverpackets.S_SkillSound;

/**
 * 村莊顧問/治療師 handler（實體拆解第一百六十六輪自
 * C_NPCAction 主鏈抽出）：顧問十 npcId（70534/70556/
 * 70572/70631/70663/70761/70788/70806/70830/70876）
 * r 只算 town_id 無動作、t/c 空分支怪癖保留；70512
 * 歌島治療師 0/fullheal 回 HP random(21)+70 關窗、
 * 71037 訓練場 0 全回 HP/MP 不關窗、71030 西部
 * fullheal 收 5 金幣全回＋隊伍 miniHP、不足訊息 337
 * 逐字搬移。判定抽純函式 isAdvisorNpc/isHealerNpc/
 * advisorRoute/healHp/westHealCost。主鏈四分支合一
 * 分派、位置與順序不變。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionAdvisorHealer {

	private NpcActionAdvisorHealer() {
	}

	/** 是否村莊顧問 npcId。 */
	public static boolean isAdvisorNpc(final int npcId) {
		return (npcId == 70534) || (npcId == 70556) || (npcId == 70572)
				|| (npcId == 70631) || (npcId == 70663) || (npcId == 70761)
				|| (npcId == 70788) || (npcId == 70806) || (npcId == 70830)
				|| (npcId == 70876);
	}

	/** 是否治療師 npcId。 */
	public static boolean isHealerNpc(final int npcId) {
		return (npcId == 70512) || (npcId == 71037) || (npcId == 71030);
	}

	/** 是否屬本群 npcId。 */
	public static boolean isAdvisorHealerNpc(final int npcId) {
		return isAdvisorNpc(npcId) || isHealerNpc(npcId);
	}

	/** 顧問 action 分流：r=1、t=2、c=3、未知 0。 */
	public static int advisorRoute(final String s) {
		if (s.equalsIgnoreCase("r")) {
			return 1;
		} else if (s.equalsIgnoreCase("t")) {
			return 2;
		} else if (s.equalsIgnoreCase("c")) {
			return 3;
		}
		return 0;
	}

	/** 70512 回復量：roll(0–20)+70。 */
	public static int healHp(final int roll) {
		return roll + 70;
	}

	/** 71030 西部治療費用金幣。 */
	public static int westHealCost() {
		return 5;
	}

	public static void handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx,
			final Random random) {
		final int npcId = ((L1NpcInstance) obj).getNpcTemplate()
				.get_npcId();
		if (isAdvisorNpc(npcId)) {
			if (advisorRoute(s) == 1) {
				if (obj instanceof L1NpcInstance) {
					final int town_id = L1TownLocation
							.getTownIdByNpcid(npcId);
				}
			} else if (advisorRoute(s) == 2) {
				// 稅率變更（原空分支）
			} else if (advisorRoute(s) == 3) {
				// 報酬（原空分支）
			}
		} else if (npcId == 70512) {
			if (s.equalsIgnoreCase("0") || s.equalsIgnoreCase("fullheal")) {
				final int hp = healHp(random.nextInt(21));
				pc.setCurrentHp(pc.getCurrentHp() + hp);
				pc.sendPackets(new S_PacketBoxHpMsg());
				pc.sendPackets(new S_SkillSound(pc.getId(), 830));
				pc.sendPackets(new S_HPUpdate(pc));
				ctx.htmlid = "";
			}
		} else if (npcId == 71037) {
			if (s.equalsIgnoreCase("0")) {
				pc.setCurrentHp(pc.getMaxHp());
				pc.setCurrentMp(pc.getMaxMp());
				pc.sendPackets(new S_PacketBoxHpMsg());
				pc.sendPackets(new S_SkillSound(pc.getId(), 830));
				pc.sendPackets(new S_HPUpdate(pc));
				pc.sendPackets(new S_MPUpdate(pc));
			}
		} else if (npcId == 71030) {
			if (s.equalsIgnoreCase("fullheal")) {
				if (pc.getInventory().checkItem(L1ItemId.ADENA,
						westHealCost())) {
					pc.getInventory().consumeItem(L1ItemId.ADENA,
							westHealCost());
					pc.setCurrentHp(pc.getMaxHp());
					pc.setCurrentMp(pc.getMaxMp());
					pc.sendPackets(new S_PacketBoxHpMsg());
					pc.sendPackets(new S_SkillSound(pc.getId(), 830));
					pc.sendPackets(new S_HPUpdate(pc));
					pc.sendPackets(new S_MPUpdate(pc));
					if (pc.isInParty()) {
						pc.getParty().updateMiniHP(pc);
					}
				} else {
					pc.sendPackets(new S_ServerMessage(337, "$4"));
				}
			}
		}
	}
}
