package com.lineage.server.clientpackets;

import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_CloseList;
import com.william.BlendTable;
import com.william.L1Blend;
import com.william.L1BlendTable;

/**
 * NPC 對話 craft/ACTION 前置分派（實體拆解第一百八十二輪自
 * C_NPCAction 抽出）：WorldPcShop 商店 NPC 分支與一般 NPC
 * 分支原有兩份逐字相同的區塊（request craft 清單、條件
 * 清單、confirm/cancel craft、ACTION executor、onFinalAction），
 * 合一為本 handler，兩呼叫點位置與順序不變。唯一差異：
 * 商店分支 onFinalAction 後 return，一般分支 fallthrough
 * 繼續 XML action 等後續分派——以 returnAfterFinalAction
 * 參數保留，handle 回傳 true 表示呼叫端應 return。
 * craftkey 原用 npctemp.get_npcId()，兩分支 npctemp 皆為
 * 該 npc 的 template，改 npc.getNpcTemplate().get_npcId()
 * 等價。s 為 null 時 equalsIgnoreCase 拋 NPE（原行為，
 * 靠外層 catch 吞掉），不改成回 false。Smoke 不覆蓋
 * NPC 對話。
 */
public final class NpcActionCraftDispatch {

	private NpcActionCraftDispatch() {
	}

	public static boolean isRequestCraft(final String s) {
		return s.equalsIgnoreCase("request craft");
	}

	public static boolean isConfirmCraft(final String s) {
		return s.equalsIgnoreCase("confirm craft");
	}

	public static boolean isCancelCraft(final String s) {
		return s.equalsIgnoreCase("cancel craft");
	}

	/**
	 * @return true 表示已處理且呼叫端應 return；false 僅發生於
	 *         一般分支 onFinalAction 後的 fallthrough。
	 */
	public static boolean handle(final L1PcInstance pc,
			final L1NpcInstance npc, final String s, final String s2,
			final boolean returnAfterFinalAction) {
		/** 顯示可製造的物品列表 */
		if (isRequestCraft(s)) {
			NpcActionCraftList.showCraftList(pc, npc);
			return true;
		}
		/** END */

		/** 顯示條件清單 */
		String craftkey = npc.getNpcTemplate().get_npcId() + s;// 製造命令
		final BlendTable blendTable = L1BlendTable.getInstance();
		L1Blend ItemBlend = blendTable.getTemplate(
				craftkey);
		if (ItemBlend != null) {
			ItemBlend.ShowCraftHtml(pc, npc, ItemBlend);// 顯示條件清單
			pc.set_craftkey(craftkey);// 暫存製造命令
			return true;
		}
		/** END */

		/** 確認或取消製造道具 */
		String craftkey2 = pc.get_craftkey();// 取回製造命令
		L1Blend ItemBlend2 = blendTable.getTemplate(craftkey2);
		if (ItemBlend2 != null) {
			if (isConfirmCraft(s)) {// 確認製造道具
				ItemBlend2.CheckCraftItem(pc, npc, ItemBlend2, 1,
						false);
				return true;
			} else if (isCancelCraft(s)) {// 取消製造道具
				pc.sendPackets(new S_CloseList(pc.getId()));
				pc.set_craftkey(null);// 清空製造命令
				return true;
			}
		}
		/** END */
		if (npc.ACTION != null) {
			if (s2 != null && s2.length() > 0) {
				npc.ACTION.action(pc, npc, s + "," + s2, 0);
				return true;
			}
			npc.ACTION.action(pc, npc, s, 0);
			return true;
		}
		npc.onFinalAction(pc, s);
		return returnAfterFinalAction;
	}
}
