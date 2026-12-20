package com.lineage.server.clientpackets;

import com.lineage.config.ConfigRate;
import com.lineage.echo.ClientExecutor;
import com.lineage.server.model.L1Object;
import com.lineage.server.model.L1PcQuest;
import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * 諜報員（慾望洞窟側）handler（實體拆解第一百
 * 七十七輪自 C_NPCAction 主鏈抽出）：80067 n 變身
 * 6034 給粉 41132-41134 並設 QUEST_DESIRE step 1
 * （迴圈內重複 set_step 怪癖保留）、d 放棄消費
 * 41130/41131、k 初始化消費粉與精髓 41132-41138
 * step 歸 0、e 交精髓 41138 加 karma 1600*rate
 * 結束、g 給契約書 41130。逐字搬移，判定抽純函式
 * isDesireAgentNpc/desirePolyId/desireKarmaBase/
 * powderItem。主鏈單分支原位置分派、順序不變。
 * Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionDesireAgent {

	private NpcActionDesireAgent() {
	}

	/** 是否慾望洞窟諜報員 npcId。 */
	public static boolean isDesireAgentNpc(final int npcId) {
		return npcId == 80067;
	}

	/** n 變身 polyId。 */
	public static int desirePolyId() {
		return 6034;
	}

	/** e 交精髓 karma 基礎值（乘 RATE_KARMA）。 */
	public static int desireKarmaBase() {
		return 1600;
	}

	/** 血痕粉 itemId：index 0-2→41132-41134，其他 -1。 */
	public static int powderItem(final int index) {
		if ((index < 0) || (index > 2)) {
			return -1;
		}
		return 41132 + index;
	}

	public static void handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx,
			final ClientExecutor client) {
		// 諜報員(慾望洞窟側)
		if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 80067) {
			// 「動搖承諾」
			if (s.equalsIgnoreCase("n")) {
				ctx.htmlid = "";
				NpcActionPolyHandler.poly(client, desirePolyId());
				final int[] item_ids = { powderItem(0), powderItem(1), powderItem(2) };
				final int[] item_amounts = { 1, 1, 1 };
				for (int i = 0; i < item_ids.length; i++) {
					final L1ItemInstance item = pc.getInventory()
							.storeItem(item_ids[i], item_amounts[i]);
					pc.sendPackets(new S_ServerMessage(143,
							((L1NpcInstance) obj).getNpcTemplate()
									.get_name(), item.getItem().getNameId()));
					pc.getQuest().set_step(L1PcQuest.QUEST_DESIRE, 1);
				}
				// 「任務」
			} else if (s.equalsIgnoreCase("d")) {
				ctx.htmlid = "minicod09";
				pc.getInventory().consumeItem(41130, 1);
				pc.getInventory().consumeItem(41131, 1);
				// 「初期化」
			} else if (s.equalsIgnoreCase("k")) {
				ctx.htmlid = "";
				pc.getInventory().consumeItem(41132, 1); // 血痕墮落粉
				pc.getInventory().consumeItem(41133, 1); // 血痕無力粉
				pc.getInventory().consumeItem(41134, 1); // 血痕我執粉
				pc.getInventory().consumeItem(41135, 1); // 墮落精髓
				pc.getInventory().consumeItem(41136, 1); // 無力精髓
				pc.getInventory().consumeItem(41137, 1); // 我執精髓
				pc.getInventory().consumeItem(41138, 1); // 精髓
				pc.getQuest().set_step(L1PcQuest.QUEST_DESIRE, 0);
				// 精髓渡
			} else if (s.equalsIgnoreCase("e")) {
				if ((pc.getQuest().get_step(L1PcQuest.QUEST_DESIRE) == L1PcQuest.QUEST_END)
						|| (pc.getKarmaLevel() >= 1)) {
					ctx.htmlid = "";
				} else {
					if (pc.getInventory().checkItem(41138)) {
						ctx.htmlid = "";
						pc.addKarma((int) (desireKarmaBase() * ConfigRate.RATE_KARMA));
						pc.getInventory().consumeItem(41130, 1); // 血痕契約書
						pc.getInventory().consumeItem(41131, 1); // 血痕指令書
						pc.getInventory().consumeItem(41138, 1); // 精髓
						pc.getQuest().set_step(L1PcQuest.QUEST_DESIRE,
								L1PcQuest.QUEST_END);
					} else {
						ctx.htmlid = "minicod04";
					}
				}
				// 
			} else if (s.equalsIgnoreCase("g")) {
				ctx.htmlid = "";
				final int[] item_ids = { 41130 }; // 血痕契約書
				final int[] item_amounts = { 1 };
				for (int i = 0; i < item_ids.length; i++) {
					final L1ItemInstance item = pc.getInventory()
							.storeItem(item_ids[i], item_amounts[i]);
					pc.sendPackets(new S_ServerMessage(143,
							((L1NpcInstance) obj).getNpcTemplate()
									.get_name(), item.getItem().getNameId()));
				}
			}
		}
	}
}
