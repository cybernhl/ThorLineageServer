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
 * 諜報員（影之神殿側）handler（實體拆解第一百
 * 七十八輪自 C_NPCAction 主鏈抽出）：81202 n 變身
 * 6035 給粉 41123-41125 並設 QUEST_SHADOWS step 1
 * （迴圈內重複 set_step 怪癖保留）、d 放棄消費
 * 41121/41122、k 初始化消費粉與精髓 41123-41129
 * step 歸 0、e 交精髓 41129 減 karma 1600*rate
 * 結束、g 給契約書 41121。逐字搬移，判定抽純函式
 * isShadowAgentNpc/shadowPolyId/shadowKarmaBase/
 * powderItem。主鏈單分支原位置分派、順序不變。
 * Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionShadowAgent {

	private NpcActionShadowAgent() {
	}

	/** 是否影之神殿諜報員 npcId。 */
	public static boolean isShadowAgentNpc(final int npcId) {
		return npcId == 81202;
	}

	/** n 變身 polyId。 */
	public static int shadowPolyId() {
		return 6035;
	}

	/** e 交精髓 karma 基礎值（乘 RATE_KARMA 後取負）。 */
	public static int shadowKarmaBase() {
		return -1600;
	}

	/** 粉 itemId：index 0-2→41123-41125，其他 -1。 */
	public static int powderItem(final int index) {
		if ((index < 0) || (index > 2)) {
			return -1;
		}
		return 41123 + index;
	}

	public static void handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx,
			final ClientExecutor client) {
		// 諜報員(影神殿側)
		if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 81202) {
			// 「頭承諾」
			if (s.equalsIgnoreCase("n")) {
				ctx.htmlid = "";
				NpcActionPolyHandler.poly(client, shadowPolyId());
				final int[] item_ids = { powderItem(0), powderItem(1), powderItem(2) };
				final int[] item_amounts = { 1, 1, 1 };
				for (int i = 0; i < item_ids.length; i++) {
					final L1ItemInstance item = pc.getInventory()
							.storeItem(item_ids[i], item_amounts[i]);
					pc.sendPackets(new S_ServerMessage(143,
							((L1NpcInstance) obj).getNpcTemplate()
									.get_name(), item.getItem().getNameId()));
					pc.getQuest().set_step(L1PcQuest.QUEST_SHADOWS, 1);
				}
				// 「任務」
			} else if (s.equalsIgnoreCase("d")) {
				ctx.htmlid = "minitos09";
				pc.getInventory().consumeItem(41121, 1);
				pc.getInventory().consumeItem(41122, 1);
				// 「初期化」
			} else if (s.equalsIgnoreCase("k")) {
				ctx.htmlid = "";
				pc.getInventory().consumeItem(41123, 1); // 墮落粉
				pc.getInventory().consumeItem(41124, 1); // 無力粉
				pc.getInventory().consumeItem(41125, 1); // 我執粉
				pc.getInventory().consumeItem(41126, 1); // 血痕墮落精髓
				pc.getInventory().consumeItem(41127, 1); // 血痕無力精髓
				pc.getInventory().consumeItem(41128, 1); // 血痕我執精髓
				pc.getInventory().consumeItem(41129, 1); // 血痕精髓
				pc.getQuest().set_step(L1PcQuest.QUEST_SHADOWS, 0);
				// 精髓渡
			} else if (s.equalsIgnoreCase("e")) {
				if ((pc.getQuest().get_step(L1PcQuest.QUEST_SHADOWS) == L1PcQuest.QUEST_END)
						|| (pc.getKarmaLevel() >= 1)) {
					ctx.htmlid = "";
				} else {
					if (pc.getInventory().checkItem(41129)) {
						ctx.htmlid = "";
						pc.addKarma((int) (shadowKarmaBase() * ConfigRate.RATE_KARMA));
						pc.getInventory().consumeItem(41121, 1); // 契約書
						pc.getInventory().consumeItem(41122, 1); // 指令書
						pc.getInventory().consumeItem(41129, 1); // 血痕精髓
						pc.getQuest().set_step(L1PcQuest.QUEST_SHADOWS,
								L1PcQuest.QUEST_END);
					} else {
						ctx.htmlid = "minitos04";
					}
				}
				// 素早受取
			} else if (s.equalsIgnoreCase("g")) {
				ctx.htmlid = "";
				final int[] item_ids = { 41121 }; // 契約書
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
