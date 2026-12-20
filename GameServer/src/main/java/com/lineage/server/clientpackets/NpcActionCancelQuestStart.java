package com.lineage.server.clientpackets;

import static com.lineage.server.model.skill.L1SkillId.CANCELLATION;

import com.lineage.server.model.L1Object;
import com.lineage.server.model.L1PcQuest;
import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.skill.L1SkillUse;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * 取消魔法師/任務起點 handler（實體拆解第一百六十七輪自
 * C_NPCAction 主鏈抽出）：71002 取消師 0 且 level<=13 施放
 * CANCELLATION 關窗、71025 歌島 0 給 41225/jpe0083、
 * 71055 海賊島 Lukein 0 給 40701/QUEST_LUKEIN1=1/lukein8、
 * 2 則 lukein12/QUEST_RESTA=3 逐字搬移。判定抽純函式
 * isCancelQuestNpc/canCancel/giveItemId。主鏈三分支合一
 * 分派、位置與順序不變。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionCancelQuestStart {

	private NpcActionCancelQuestStart() {
	}

	/** 是否屬本群 npcId。 */
	public static boolean isCancelQuestNpc(final int npcId) {
		return (npcId == 71002) || (npcId == 71025) || (npcId == 71055);
	}

	/** 71002 取消魔法等級門檻：level<=13。 */
	public static boolean canCancel(final int level) {
		return level <= 13;
	}

	/** 0 動作給予物品：71025→41225、71055→40701、其他 -1。 */
	public static int giveItemId(final int npcId) {
		if (npcId == 71025) {
			return 41225;
		} else if (npcId == 71055) {
			return 40701;
		}
		return -1;
	}

	public static void handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx) {
		// 師
		if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71002) {
			// 魔法
			if (s.equalsIgnoreCase("0")) {
				if (canCancel(pc.getLevel())) {
					final L1SkillUse skillUse = new L1SkillUse();
					skillUse.handleCommands(pc, CANCELLATION, pc.getId(),
							pc.getX(), pc.getY(), 0,
							L1SkillUse.TYPE_NPCBUFF, (L1NpcInstance) obj);
					ctx.htmlid = ""; // 消
				}
			}
		}
		// (歌島)
		else if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71025) {
			if (s.equalsIgnoreCase("0")) {
				final int[] item_ids = { giveItemId(71025), };
				final int[] item_amounts = { 1, };
				for (int i = 0; i < item_ids.length; i++) {
					final L1ItemInstance item = pc.getInventory()
							.storeItem(item_ids[i], item_amounts[i]);
					pc.sendPackets(new S_ServerMessage(143,
							((L1NpcInstance) obj).getNpcTemplate()
									.get_name(), item.getItem().getNameId()));
				}
				ctx.htmlid = "jpe0083";
			}
		}
		// (海賊島)
		else if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71055) {
			// 受取
			if (s.equalsIgnoreCase("0")) {
				final int[] item_ids = { giveItemId(71055), };
				final int[] item_amounts = { 1, };
				for (int i = 0; i < item_ids.length; i++) {
					final L1ItemInstance item = pc.getInventory()
							.storeItem(item_ids[i], item_amounts[i]);
					pc.sendPackets(new S_ServerMessage(143,
							((L1NpcInstance) obj).getNpcTemplate()
									.get_name(), item.getItem().getNameId()));
				}
				pc.getQuest().set_step(L1PcQuest.QUEST_LUKEIN1, 1);
				ctx.htmlid = "lukein8";
			} else if (s.equalsIgnoreCase("2")) {
				ctx.htmlid = "lukein12";
				pc.getQuest().set_step(L1PcQuest.QUEST_RESTA, 3);
			}
		}
	}
}
