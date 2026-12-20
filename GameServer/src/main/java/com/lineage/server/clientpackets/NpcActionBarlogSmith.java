package com.lineage.server.clientpackets;

import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * 巴洛古鍛冶屋 npcId handler（實體拆解第一百六十三輪自
 * C_NPCAction 主鏈抽出）：80072 選單 0–8 對 lsmitha–h
 * （6 為空字串關窗）、製作 a–h 需 karmaLevel>=1–8、
 * 材料/數量/成品/failureHtml 逐字搬移、successHtml
 * 恆空字串。參數表抽純函式 menuHtml/craft*。主鏈單
 * 分支換分派呼叫、位置與順序不變。
 * Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionBarlogSmith {

	private NpcActionBarlogSmith() {
	}

	/** 是否屬本群 npcId。 */
	public static boolean isSmithNpc(final int npcId) {
		return npcId == 80072;
	}

	/** 選單 html；非 0–8 回 null。 */
	public static String menuHtml(final String s) {
		if (s.equalsIgnoreCase("0")) {
			return "lsmitha";
		} else if (s.equalsIgnoreCase("1")) {
			return "lsmithb";
		} else if (s.equalsIgnoreCase("2")) {
			return "lsmithc";
		} else if (s.equalsIgnoreCase("3")) {
			return "lsmithd";
		} else if (s.equalsIgnoreCase("4")) {
			return "lsmithe";
		} else if (s.equalsIgnoreCase("5")) {
			return "lsmithf";
		} else if (s.equalsIgnoreCase("6")) {
			return "";
		} else if (s.equalsIgnoreCase("7")) {
			return "lsmithg";
		} else if (s.equalsIgnoreCase("8")) {
			return "lsmithh";
		}
		return null;
	}

	/** 製作所需 karmaLevel；未知回 0。 */
	public static int craftRequiredLevel(final String s) {
		final String[] keys = { "a", "b", "c", "d", "e", "f", "g", "h" };
		for (int i = 0; i < keys.length; i++) {
			if (s.equalsIgnoreCase(keys[i])) {
				return i + 1;
			}
		}
		return 0;
	}

	/** 製作材料；未知回空陣列。 */
	public static int[] craftMaterials(final String s) {
		if (s.equalsIgnoreCase("a")) {
			return new int[] { 20158, 40669, 40678 };
		} else if (s.equalsIgnoreCase("b")) {
			return new int[] { 20144, 40672, 40678 };
		} else if (s.equalsIgnoreCase("c")) {
			return new int[] { 20075, 40671, 40678 };
		} else if (s.equalsIgnoreCase("d")) {
			return new int[] { 20183, 40674, 40678 };
		} else if (s.equalsIgnoreCase("e")) {
			return new int[] { 20190, 40674, 40678 };
		} else if (s.equalsIgnoreCase("f")) {
			return new int[] { 20078, 40674, 40678 };
		} else if (s.equalsIgnoreCase("g")) {
			return new int[] { 20078, 40670, 40678 };
		} else if (s.equalsIgnoreCase("h")) {
			return new int[] { 40719, 40673, 40678 };
		}
		return new int[0];
	}

	/** 製作材料數量；未知回空陣列。 */
	public static int[] craftCounts(final String s) {
		if (s.equalsIgnoreCase("a") || s.equalsIgnoreCase("b")
				|| s.equalsIgnoreCase("c")) {
			return new int[] { 1, 50, 100 };
		} else if (s.equalsIgnoreCase("d")) {
			return new int[] { 1, 20, 100 };
		} else if (s.equalsIgnoreCase("e")) {
			return new int[] { 1, 40, 100 };
		} else if (s.equalsIgnoreCase("f")) {
			return new int[] { 1, 5, 100 };
		} else if (s.equalsIgnoreCase("g") || s.equalsIgnoreCase("h")) {
			return new int[] { 1, 1, 100 };
		}
		return new int[0];
	}

	/** 製作成品 itemId；未知回 0。 */
	public static int craftCreateItem(final String s) {
		if (s.equalsIgnoreCase("a")) {
			return 20083;
		} else if (s.equalsIgnoreCase("b")) {
			return 20131;
		} else if (s.equalsIgnoreCase("c")) {
			return 20069;
		} else if (s.equalsIgnoreCase("d")) {
			return 20179;
		} else if (s.equalsIgnoreCase("e")) {
			return 20209;
		} else if (s.equalsIgnoreCase("f")) {
			return 20290;
		} else if (s.equalsIgnoreCase("g")) {
			return 20261;
		} else if (s.equalsIgnoreCase("h")) {
			return 20031;
		}
		return 0;
	}

	/** 製作失敗 html；未知回 null。 */
	public static String craftFailureHtml(final String s) {
		if (craftRequiredLevel(s) == 0) {
			return null;
		}
		return "lsmith" + s.toLowerCase() + s.toLowerCase();
	}

	public static void handle(final L1PcInstance pc,
			final L1NpcInstance npc, final String s,
			final NpcActionContext ctx) {
		final int karmaLevel = pc.getKarmaLevel();
		final String menu = menuHtml(s);
		if (menu != null) {
			ctx.htmlid = menu;
		} else if ((craftRequiredLevel(s) != 0)
				&& (karmaLevel >= craftRequiredLevel(s))) {
			ctx.materials = craftMaterials(s);
			ctx.counts = craftCounts(s);
			ctx.createitem = new int[] { craftCreateItem(s) };
			ctx.createcount = new int[] { 1 };
			ctx.successHtmlid = "";
			ctx.failureHtmlid = craftFailureHtml(s);
		}
	}
}
