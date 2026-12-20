package com.lineage.server.clientpackets;

import com.lineage.server.model.L1Object;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * 寶石細工師 Rumtis handler（實體拆解第一百七十五輪
 * 自 C_NPCAction 主鏈抽出）：71129 Z rumtis2、Y
 * 推薦書 rumtis3/4、q rumtis92、A/B/C/T/w/x/y/z/
 * U/V/W/X 神秘耳環持有判定 rumtis6-17（無則
 * rumtis101；C/T 同查 41167 卻給 rumtis8/9 怪癖
 * 保留）、D/E/F/G 四印章或徽章 x10 加寶石息吹
 * 換 40926（counts 10 項對 materials 9 項怪癖
 * 保留）。逐字搬移，判定抽純函式 isRumtisNpc/
 * recommendHtml/actionHtml。主鏈單分支原位置
 * 分派、順序不變。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionRumtis {

	private NpcActionRumtis() {
	}

	/** 是否 Rumtis npcId。 */
	public static boolean isRumtisNpc(final int npcId) {
		return npcId == 71129;
	}

	/** Y 推薦書 html：有 41010→rumtis3、無→rumtis4。 */
	public static String recommendHtml(final boolean hasRecommend) {
		return hasRecommend ? "rumtis3" : "rumtis4";
	}

	/**
	 * 耳環持有判定 html：A→6、B→7、C→8、T→9、
	 * w→14、x→15、y→16、z→17、U→10、V→11、
	 * W→12、X→13（皆 rumtis 前綴），其他 null。
	 */
	public static String actionHtml(final String action) {
		switch (action) {
		case "A":
			return "rumtis6";
		case "B":
			return "rumtis7";
		case "C":
			return "rumtis8";
		case "T":
			return "rumtis9";
		case "w":
			return "rumtis14";
		case "x":
			return "rumtis15";
		case "y":
			return "rumtis16";
		case "z":
			return "rumtis17";
		case "U":
			return "rumtis10";
		case "V":
			return "rumtis11";
		case "W":
			return "rumtis12";
		case "X":
			return "rumtis13";
		default:
			return null;
		}
	}

	public static void handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx) {
		// 寶石細工師 
		if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71129) {
			if (s.equals("Z")) {
				ctx.htmlid = "rumtis2";
			} else if (s.equals("Y")) {
				if (pc.getInventory().checkItem(41010, 1)) { // 推薦書
					ctx.htmlid = recommendHtml(true);
				} else {
					ctx.htmlid = recommendHtml(false);
				}
			} else if (s.equals("q")) {
				ctx.htmlid = "rumtis92";
			} else if (s.equals("A")) {
				if (pc.getInventory().checkItem(41161, 1)) {
					// 
					ctx.htmlid = actionHtml("A");
				} else {
					ctx.htmlid = "rumtis101";
				}
			} else if (s.equals("B")) {
				if (pc.getInventory().checkItem(41164, 1)) {
					// 
					ctx.htmlid = actionHtml("B");
				} else {
					ctx.htmlid = "rumtis101";
				}
			} else if (s.equals("C")) {
				if (pc.getInventory().checkItem(41167, 1)) {
					// 
					ctx.htmlid = actionHtml("C");
				} else {
					ctx.htmlid = "rumtis101";
				}
			} else if (s.equals("T")) {
				if (pc.getInventory().checkItem(41167, 1)) {
					// 
					ctx.htmlid = actionHtml("T");
				} else {
					ctx.htmlid = "rumtis101";
				}
			} else if (s.equals("w")) {
				if (pc.getInventory().checkItem(41162, 1)) {
					// 
					ctx.htmlid = actionHtml("w");
				} else {
					ctx.htmlid = "rumtis101";
				}
			} else if (s.equals("x")) {
				if (pc.getInventory().checkItem(41165, 1)) {
					// 
					ctx.htmlid = actionHtml("x");
				} else {
					ctx.htmlid = "rumtis101";
				}
			} else if (s.equals("y")) {
				if (pc.getInventory().checkItem(41168, 1)) {
					// 
					ctx.htmlid = actionHtml("y");
				} else {
					ctx.htmlid = "rumtis101";
				}
			} else if (s.equals("z")) {
				if (pc.getInventory().checkItem(41171, 1)) {
					// 
					ctx.htmlid = actionHtml("z");
				} else {
					ctx.htmlid = "rumtis101";
				}
			} else if (s.equals("U")) {
				if (pc.getInventory().checkItem(41163, 1)) {
					// 
					ctx.htmlid = actionHtml("U");
				} else {
					ctx.htmlid = "rumtis101";
				}
			} else if (s.equals("V")) {
				if (pc.getInventory().checkItem(41166, 1)) {
					// 
					ctx.htmlid = actionHtml("V");
				} else {
					ctx.htmlid = "rumtis101";
				}
			} else if (s.equals("W")) {
				if (pc.getInventory().checkItem(41169, 1)) {
					// 
					ctx.htmlid = actionHtml("W");
				} else {
					ctx.htmlid = "rumtis101";
				}
			} else if (s.equals("X")) {
				if (pc.getInventory().checkItem(41172, 1)) {
					// 
					ctx.htmlid = actionHtml("X");
				} else {
					ctx.htmlid = "rumtis101";
				}
			} else if (s.equals("D") || s.equals("E") || s.equals("F")
					|| s.equals("G")) {
				int insn = 0;
				int bacn = 0;
				int me = 0;
				int mr = 0;
				int mj = 0;
				int an = 0;
				int men = 0;
				int mrn = 0;
				int mjn = 0;
				int ann = 0;
				if (pc.getInventory().checkItem(40959, 1) // 冥法軍王印章
						&& pc.getInventory().checkItem(40960, 1) // 魔靈軍王印章
						&& pc.getInventory().checkItem(40961, 1) // 魔獸軍王印章
						&& pc.getInventory().checkItem(40962, 1)) { // 暗殺軍王印章
					insn = 1;
					me = 40959;
					mr = 40960;
					mj = 40961;
					an = 40962;
					men = 1;
					mrn = 1;
					mjn = 1;
					ann = 1;
				} else if (pc.getInventory().checkItem(40642, 10) // 冥法軍
						&& pc.getInventory().checkItem(40635, 10) // 魔靈軍
						&& pc.getInventory().checkItem(40638, 10) // 魔獸軍
						&& pc.getInventory().checkItem(40667, 10)) { // 暗殺軍
					bacn = 1;
					me = 40642;
					mr = 40635;
					mj = 40638;
					an = 40667;
					men = 10;
					mrn = 10;
					mjn = 10;
					ann = 10;
				}
				if (pc.getInventory().checkItem(40046, 1) // 
						&& pc.getInventory().checkItem(40618, 5) // 大地息吹
						&& pc.getInventory().checkItem(40643, 5) // 水息吹
						&& pc.getInventory().checkItem(40645, 5) // 風息吹
						&& pc.getInventory().checkItem(40651, 5) // 火息吹
						&& pc.getInventory().checkItem(40676, 5)) { // 闇息吹
					if ((insn == 1) || (bacn == 1)) {
						ctx.htmlid = "rumtis60";
						ctx.materials = new int[] { me, mr, mj, an, 40046,
								40618, 40643, 40651, 40676 };
						ctx.counts = new int[] { men, mrn, mjn, ann, 1, 5, 5,
								5, 5, 5 };
						ctx.createitem = new int[] { 40926 }; // 加工：１段階
						ctx.createcount = new int[] { 1 };
					} else {
						ctx.htmlid = "rumtis18";
					}
				}
			}
		}
	}
}
