package com.lineage.server.clientpackets;

import com.lineage.server.model.L1Object;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_NPCTalkReturn;

/**
 * NPC 對話收尾 html 出口（實體拆解第一百八十九輪自
 * C_NPCAction 抽出）：colos2 時補 UB 資訊字串、
 * craft handler 命中即 return、htmlid 非 null 時
 * 送 S_NPCTalkReturn，順序與原收尾逐字一致。
 * isColos2/shouldSendHtml 純判斷；htmlid 為 null
 * 時不送（原行為）。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionHtmlTail {

	private NpcActionHtmlTail() {
	}

	public static boolean isColos2(final String htmlid) {
		return (htmlid != null) && htmlid.equalsIgnoreCase("colos2");
	}

	public static boolean shouldSendHtml(final String htmlid) {
		return htmlid != null;
	}

	/** @return true 表示 craft handler 命中、呼叫端應 return。 */
	public static boolean handle(final L1PcInstance pc, final L1Object obj,
			final int objid, final NpcActionContext ctx) {
		if (isColos2(ctx.htmlid)) {
			ctx.htmldata = NpcActionUbHandler.makeUbInfoStrings(
					((L1NpcInstance) obj).getNpcTemplate().get_npcId());
		}
		if (NpcActionCraftHandler.handle(pc, obj, objid, ctx)) {
			return true;
		}
		if (shouldSendHtml(ctx.htmlid)) {
			pc.sendPackets(new S_NPCTalkReturn(objid, ctx.htmlid,
					ctx.htmldata));
		}
		return false;
	}
}
