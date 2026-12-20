package com.lineage.server.clientpackets;

/**
 * NPC 對話 karma 等級 htmlid 純函式（實體拆解第一百零二輪
 * 自 C_NPCAction 抽出，依特徵測試計畫純 helper 先行）。
 * 行為逐字保留：level 0 或超出 -7..7 回空字串；正值
 * "vbk"+level、負值 "vyk"+abs(level)。無狀態、無全域查找，
 * 分派順序與呼叫點不變。
 */
public final class NpcActionKarmaHtml {

	private NpcActionKarmaHtml() {
	}

	public static String karmaLevelToHtmlId(final int level) {
		if ((level == 0) || (level < -7) || (7 < level)) {
			return "";
		}
		String htmlid = "";
		if (0 < level) {
			htmlid = "vbk" + level;
		} else if (level < 0) {
			htmlid = "vyk" + Math.abs(level);
		}
		return htmlid;
	}
}
