package com.lineage.server.clientpackets;

import com.lineage.server.model.L1Object;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * 煉金術師 Perita handler（實體拆解第一百七十四輪
 * 自 C_NPCAction 主鏈抽出）：71128 A 推薦書判定
 * perita2/3、p/q/s 三組黑耳環判別 perita43-69
 * （p 組末支重查 40987 使 perita48 不可達怪癖
 * 保留）、B 淨化藥水 40925、G/H/I/J 神秘藥水
 * 1-4 階（4 階 createitem 仍 40928 怪癖保留）、
 * K/L/M/b/d/a/c 耳環升級。逐字搬移，判定抽純函式
 * isPeritaNpc/recommendHtml/earringCreateItem。
 * 主鏈單分支原位置分派、順序不變。Smoke 不覆蓋
 * NPC 對話。
 */
public final class NpcActionPerita {

	private NpcActionPerita() {
	}

	/** 是否 Perita npcId。 */
	public static boolean isPeritaNpc(final int npcId) {
		return npcId == 71128;
	}

	/** A 推薦書 html：有 41010→perita2、無→perita3。 */
	public static String recommendHtml(final boolean hasRecommend) {
		return hasRecommend ? "perita2" : "perita3";
	}

	/**
	 * 耳環升級產物：21015→41179、21016→41182、
	 * 21009→41180、21012→41183、21008→41181、
	 * 21010→41184，其他 -1。
	 */
	public static int earringCreateItem(final int sourceItemId) {
		switch (sourceItemId) {
		case 21015:
			return 41179;
		case 21016:
			return 41182;
		case 21009:
			return 41180;
		case 21012:
			return 41183;
		case 21008:
			return 41181;
		case 21010:
			return 41184;
		default:
			return -1;
		}
	}

	public static void handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx) {
		// 煉金術師 
		if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71128) {
			if (s.equals("A")) {
				if (pc.getInventory().checkItem(41010, 1)) { // 推薦書
					ctx.htmlid = recommendHtml(true);
				} else {
					ctx.htmlid = recommendHtml(false);
				}
			} else if (s.equals("p")) {
				// 咒判別
				if (pc.getInventory().checkItem(40987, 1) // 
						&& pc.getInventory().checkItem(40988, 1) // 
						&& pc.getInventory().checkItem(40989, 1)) { // 
					ctx.htmlid = "perita43";
				} else if (pc.getInventory().checkItem(40987, 1) // 
						&& pc.getInventory().checkItem(40989, 1)) { // 
					ctx.htmlid = "perita44";
				} else if (pc.getInventory().checkItem(40987, 1) // 
						&& pc.getInventory().checkItem(40988, 1)) { // 
					ctx.htmlid = "perita45";
				} else if (pc.getInventory().checkItem(40988, 1) // 
						&& pc.getInventory().checkItem(40989, 1)) { // 
					ctx.htmlid = "perita47";
				} else if (pc.getInventory().checkItem(40987, 1)) { // 
					ctx.htmlid = "perita46";
				} else if (pc.getInventory().checkItem(40988, 1)) { // 
					ctx.htmlid = "perita49";
				} else if (pc.getInventory().checkItem(40987, 1)) { // 
					ctx.htmlid = "perita48";
				} else {
					ctx.htmlid = "perita50";
				}
			} else if (s.equals("q")) {
				// 判別
				if (pc.getInventory().checkItem(41173, 1) // 
						&& pc.getInventory().checkItem(41174, 1) // 
						&& pc.getInventory().checkItem(41175, 1)) { // 
					ctx.htmlid = "perita54";
				} else if (pc.getInventory().checkItem(41173, 1) // 
						&& pc.getInventory().checkItem(41175, 1)) { // 
					ctx.htmlid = "perita55";
				} else if (pc.getInventory().checkItem(41173, 1) // 
						&& pc.getInventory().checkItem(41174, 1)) { // 
					ctx.htmlid = "perita56";
				} else if (pc.getInventory().checkItem(41174, 1) // 
						&& pc.getInventory().checkItem(41175, 1)) { // 
					ctx.htmlid = "perita58";
				} else if (pc.getInventory().checkItem(41174, 1)) { // 
					ctx.htmlid = "perita57";
				} else if (pc.getInventory().checkItem(41175, 1)) { // 
					ctx.htmlid = "perita60";
				} else if (pc.getInventory().checkItem(41176, 1)) { // 
					ctx.htmlid = "perita59";
				} else {
					ctx.htmlid = "perita61";
				}
			} else if (s.equals("s")) {
				//  判別
				if (pc.getInventory().checkItem(41161, 1) // 
						&& pc.getInventory().checkItem(41162, 1) // 
						&& pc.getInventory().checkItem(41163, 1)) { // 
					ctx.htmlid = "perita62";
				} else if (pc.getInventory().checkItem(41161, 1) // 
						&& pc.getInventory().checkItem(41163, 1)) { // 
					ctx.htmlid = "perita63";
				} else if (pc.getInventory().checkItem(41161, 1) // 
						&& pc.getInventory().checkItem(41162, 1)) { // 
					ctx.htmlid = "perita64";
				} else if (pc.getInventory().checkItem(41162, 1) // 
						&& pc.getInventory().checkItem(41163, 1)) { // 
					ctx.htmlid = "perita66";
				} else if (pc.getInventory().checkItem(41161, 1)) { // 
					ctx.htmlid = "perita65";
				} else if (pc.getInventory().checkItem(41162, 1)) { // 
					ctx.htmlid = "perita68";
				} else if (pc.getInventory().checkItem(41163, 1)) { // 
					ctx.htmlid = "perita67";
				} else {
					ctx.htmlid = "perita69";
				}
			} else if (s.equals("B")) {
				// 淨化
				if (pc.getInventory().checkItem(40651, 10) // 火息吹
						&& pc.getInventory().checkItem(40643, 10) // 水息吹
						&& pc.getInventory().checkItem(40618, 10) // 大地息吹
						&& pc.getInventory().checkItem(40645, 10) // 風息吹
						&& pc.getInventory().checkItem(40676, 10) // 闇息吹
						&& pc.getInventory().checkItem(40442, 5) // 胃液
						&& pc.getInventory().checkItem(40051, 1)) { // 高級
					ctx.htmlid = "perita7";
					ctx.materials = new int[] { 40651, 40643, 40618, 40645,
							40676, 40442, 40051 };
					ctx.counts = new int[] { 10, 10, 10, 10, 20, 5, 1 };
					ctx.createitem = new int[] { 40925 }; // 淨化
					ctx.createcount = new int[] { 1 };
				} else {
					ctx.htmlid = "perita8";
				}
			} else if (s.equals("G") || s.equals("h") || s.equals("i")) {
				//  ：１段階
				if (pc.getInventory().checkItem(40651, 5) // 火息吹
						&& pc.getInventory().checkItem(40643, 5) // 水息吹
						&& pc.getInventory().checkItem(40618, 5) // 大地息吹
						&& pc.getInventory().checkItem(40645, 5) // 風息吹
						&& pc.getInventory().checkItem(40676, 5) // 闇息吹
						&& pc.getInventory().checkItem(40675, 5) // 闇礦石
						&& pc.getInventory().checkItem(40049, 3) // 高級
						&& pc.getInventory().checkItem(40051, 1)) { // 高級
					ctx.htmlid = "perita27";
					ctx.materials = new int[] { 40651, 40643, 40618, 40645,
							40676, 40675, 40049, 40051 };
					ctx.counts = new int[] { 5, 5, 5, 5, 10, 10, 3, 1 };
					ctx.createitem = new int[] { 40926 }; // ：１段階
					ctx.createcount = new int[] { 1 };
				} else {
					ctx.htmlid = "perita28";
				}
			} else if (s.equals("H") || s.equals("j") || s.equals("k")) {
				//  ：２段階
				if (pc.getInventory().checkItem(40651, 10) // 火息吹
						&& pc.getInventory().checkItem(40643, 10) // 水息吹
						&& pc.getInventory().checkItem(40618, 10) // 大地息吹
						&& pc.getInventory().checkItem(40645, 10) // 風息吹
						&& pc.getInventory().checkItem(40676, 20) // 闇息吹
						&& pc.getInventory().checkItem(40675, 10) // 闇礦石
						&& pc.getInventory().checkItem(40048, 3) // 高級
						&& pc.getInventory().checkItem(40051, 1)) { // 高級
					ctx.htmlid = "perita29";
					ctx.materials = new int[] { 40651, 40643, 40618, 40645,
							40676, 40675, 40048, 40051 };
					ctx.counts = new int[] { 10, 10, 10, 10, 20, 10, 3, 1 };
					ctx.createitem = new int[] { 40927 }; // ：２段階
					ctx.createcount = new int[] { 1 };
				} else {
					ctx.htmlid = "perita30";
				}
			} else if (s.equals("I") || s.equals("l") || s.equals("m")) {
				//  ：３段階
				if (pc.getInventory().checkItem(40651, 20) // 火息吹
						&& pc.getInventory().checkItem(40643, 20) // 水息吹
						&& pc.getInventory().checkItem(40618, 20) // 大地息吹
						&& pc.getInventory().checkItem(40645, 20) // 風息吹
						&& pc.getInventory().checkItem(40676, 30) // 闇息吹
						&& pc.getInventory().checkItem(40675, 10) // 闇礦石
						&& pc.getInventory().checkItem(40050, 3) // 高級
						&& pc.getInventory().checkItem(40051, 1)) { // 高級
					ctx.htmlid = "perita31";
					ctx.materials = new int[] { 40651, 40643, 40618, 40645,
							40676, 40675, 40050, 40051 };
					ctx.counts = new int[] { 20, 20, 20, 20, 30, 10, 3, 1 };
					ctx.createitem = new int[] { 40928 }; // ：３段階
					ctx.createcount = new int[] { 1 };
				} else {
					ctx.htmlid = "perita32";
				}
			} else if (s.equals("J") || s.equals("n") || s.equals("o")) {
				//  ：４段階
				if (pc.getInventory().checkItem(40651, 30) // 火息吹
						&& pc.getInventory().checkItem(40643, 30) // 水息吹
						&& pc.getInventory().checkItem(40618, 30) // 大地息吹
						&& pc.getInventory().checkItem(40645, 30) // 風息吹
						&& pc.getInventory().checkItem(40676, 30) // 闇息吹
						&& pc.getInventory().checkItem(40675, 20) // 闇礦石
						&& pc.getInventory().checkItem(40052, 1) // 最高級
						&& pc.getInventory().checkItem(40051, 1)) { // 高級
					ctx.htmlid = "perita33";
					ctx.materials = new int[] { 40651, 40643, 40618, 40645,
							40676, 40675, 40052, 40051 };
					ctx.counts = new int[] { 30, 30, 30, 30, 30, 20, 1, 1 };
					ctx.createitem = new int[] { 40928 }; // ：４段階
					ctx.createcount = new int[] { 1 };
				} else {
					ctx.htmlid = "perita34";
				}
			} else if (s.equals("K")) { // １段階(靈魂)
				int earinga = 0;
				int earingb = 0;
				if (pc.getInventory().checkEquipped(21014)
						|| pc.getInventory().checkEquipped(21006)
						|| pc.getInventory().checkEquipped(21007)) {
					ctx.htmlid = "perita36";
				} else if (pc.getInventory().checkItem(21014, 1)) { // 
					earinga = 21014;
					earingb = 41176;
				} else if (pc.getInventory().checkItem(21006, 1)) { // 
					earinga = 21006;
					earingb = 41177;
				} else if (pc.getInventory().checkItem(21007, 1)) { // 
					earinga = 21007;
					earingb = 41178;
				} else {
					ctx.htmlid = "perita36";
				}
				if (earinga > 0) {
					ctx.materials = new int[] { earinga };
					ctx.counts = new int[] { 1 };
					ctx.createitem = new int[] { earingb };
					ctx.createcount = new int[] { 1 };
				}
			} else if (s.equals("L")) { // ２段階(知惠)
				if (pc.getInventory().checkEquipped(21015)) {
					ctx.htmlid = "perita22";
				} else if (pc.getInventory().checkItem(21015, 1)) {
					ctx.materials = new int[] { 21015 };
					ctx.counts = new int[] { 1 };
					ctx.createitem = new int[] { earringCreateItem(21015) };
					ctx.createcount = new int[] { 1 };
				} else {
					ctx.htmlid = "perita22";
				}
			} else if (s.equals("M")) { // ３段階(真實)
				if (pc.getInventory().checkEquipped(21016)) {
					ctx.htmlid = "perita26";
				} else if (pc.getInventory().checkItem(21016, 1)) {
					ctx.materials = new int[] { 21016 };
					ctx.counts = new int[] { 1 };
					ctx.createitem = new int[] { earringCreateItem(21016) };
					ctx.createcount = new int[] { 1 };
				} else {
					ctx.htmlid = "perita26";
				}
			} else if (s.equals("b")) { // ２段階(情熱)
				if (pc.getInventory().checkEquipped(21009)) {
					ctx.htmlid = "perita39";
				} else if (pc.getInventory().checkItem(21009, 1)) {
					ctx.materials = new int[] { 21009 };
					ctx.counts = new int[] { 1 };
					ctx.createitem = new int[] { earringCreateItem(21009) };
					ctx.createcount = new int[] { 1 };
				} else {
					ctx.htmlid = "perita39";
				}
			} else if (s.equals("d")) { // ３段階(名譽)
				if (pc.getInventory().checkEquipped(21012)) {
					ctx.htmlid = "perita41";
				} else if (pc.getInventory().checkItem(21012, 1)) {
					ctx.materials = new int[] { 21012 };
					ctx.counts = new int[] { 1 };
					ctx.createitem = new int[] { earringCreateItem(21012) };
					ctx.createcount = new int[] { 1 };
				} else {
					ctx.htmlid = "perita41";
				}
			} else if (s.equals("a")) { // ２段階(憤怒)
				if (pc.getInventory().checkEquipped(21008)) {
					ctx.htmlid = "perita38";
				} else if (pc.getInventory().checkItem(21008, 1)) {
					ctx.materials = new int[] { 21008 };
					ctx.counts = new int[] { 1 };
					ctx.createitem = new int[] { earringCreateItem(21008) };
					ctx.createcount = new int[] { 1 };
				} else {
					ctx.htmlid = "perita38";
				}
			} else if (s.equals("c")) { // ３段階(勇猛)
				if (pc.getInventory().checkEquipped(21010)) {
					ctx.htmlid = "perita40";
				} else if (pc.getInventory().checkItem(21010, 1)) {
					ctx.materials = new int[] { 21010 };
					ctx.counts = new int[] { 1 };
					ctx.createitem = new int[] { earringCreateItem(21010) };
					ctx.createcount = new int[] { 1 };
				} else {
					ctx.htmlid = "perita40";
				}
			}
		}
	}
}
