package com.lineage.server.clientpackets;

import java.util.Random;

import com.lineage.server.model.L1Object;
import com.lineage.server.model.L1PcQuest;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * 寶箱/Simizz/Doil handler（實體拆解第一百六十八輪自
 * C_NPCAction 主鏈抽出）：71063 小箱1 與 71064–71066
 * 小箱2 0 皆以 40701 換 40702/maptbox1、QUEST_TBOX1/2
 * 結束、隨機下一箱寫 QUEST_LUKEIN1 step；71056 Simizz
 * a/b/d、71057 Doil 3/6/1 逐字搬移。判定抽純函式
 * isTreasureSimizzNpc/box1NextStep/box2NextStep/
 * simizzRoute/doilHtml。主鏈四分支合一分派、位置與
 * 順序不變。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionTreasureSimizz {

	private NpcActionTreasureSimizz() {
	}

	/** 是否屬本群 npcId。 */
	public static boolean isTreasureSimizzNpc(final int npcId) {
		return (npcId == 71063) || (npcId == 71064) || (npcId == 71065)
				|| (npcId == 71066) || (npcId == 71056) || (npcId == 71057);
	}

	/** 小箱1 隨機 nb(1-3) 對應 QUEST_LUKEIN1 step(2-4)。 */
	public static int box1NextStep(final int nb) {
		return nb + 1;
	}

	/** 小箱2 隨機 nb2(1-6) 對應 QUEST_LUKEIN1 step(5-10)。 */
	public static int box2NextStep(final int nb2) {
		return nb2 + 4;
	}

	/** Simizz action 分流：a=1、b=2、d=3、未知 0。 */
	public static int simizzRoute(final String s) {
		if (s.equalsIgnoreCase("a")) {
			return 1;
		} else if (s.equalsIgnoreCase("b")) {
			return 2;
		} else if (s.equalsIgnoreCase("d")) {
			return 3;
		}
		return 0;
	}

	/** Doil 純 html action：3→doil4、6→doil6、其他 null。 */
	public static String doilHtml(final String s) {
		if (s.equalsIgnoreCase("3")) {
			return "doil4";
		} else if (s.equalsIgnoreCase("6")) {
			return "doil6";
		}
		return null;
	}

	public static void handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx,
			final Random random) {
		// 小箱-1番目
		if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71063) {
			if (s.equalsIgnoreCase("0")) {
				ctx.materials = new int[] { 40701 }; // 小寶地圖
				ctx.counts = new int[] { 1 };
				ctx.createitem = new int[] { 40702 }; // 小袋
				ctx.createcount = new int[] { 1 };
				ctx.htmlid = "maptbox1";
				pc.getQuest().set_end(L1PcQuest.QUEST_TBOX1);
				final int[] nextbox = { 1, 2, 3 };
				final int pid = random.nextInt(nextbox.length);
				final int nb = nextbox[pid];
				if (nb == 1) { // b地點
					pc.getQuest().set_step(L1PcQuest.QUEST_LUKEIN1,
							box1NextStep(nb));
				} else if (nb == 2) { // c地點
					pc.getQuest().set_step(L1PcQuest.QUEST_LUKEIN1,
							box1NextStep(nb));
				} else if (nb == 3) { // d地點
					pc.getQuest().set_step(L1PcQuest.QUEST_LUKEIN1,
							box1NextStep(nb));
				}
			}
		}
		// 小箱-2番目
		else if ((((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71064)
				|| (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71065)
				|| (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71066)) {
			if (s.equalsIgnoreCase("0")) {
				ctx.materials = new int[] { 40701 }; // 小寶地圖
				ctx.counts = new int[] { 1 };
				ctx.createitem = new int[] { 40702 }; // 小袋
				ctx.createcount = new int[] { 1 };
				ctx.htmlid = "maptbox1";
				pc.getQuest().set_end(L1PcQuest.QUEST_TBOX2);
				final int[] nextbox2 = { 1, 2, 3, 4, 5, 6 };
				final int pid = random.nextInt(nextbox2.length);
				final int nb2 = nextbox2[pid];
				if (nb2 == 1) { // e地點
					pc.getQuest().set_step(L1PcQuest.QUEST_LUKEIN1,
							box2NextStep(nb2));
				} else if (nb2 == 2) { // f地點
					pc.getQuest().set_step(L1PcQuest.QUEST_LUKEIN1,
							box2NextStep(nb2));
				} else if (nb2 == 3) { // g地點
					pc.getQuest().set_step(L1PcQuest.QUEST_LUKEIN1,
							box2NextStep(nb2));
				} else if (nb2 == 4) { // h地點
					pc.getQuest().set_step(L1PcQuest.QUEST_LUKEIN1,
							box2NextStep(nb2));
				} else if (nb2 == 5) { // i地點
					pc.getQuest().set_step(L1PcQuest.QUEST_LUKEIN1,
							box2NextStep(nb2));
				} else if (nb2 == 6) { // j地點
					pc.getQuest().set_step(L1PcQuest.QUEST_LUKEIN1,
							box2NextStep(nb2));
				}
			}
		}
		// (海賊島)
		else if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71056) {
			// 息子搜
			if (s.equalsIgnoreCase("a")) {
				pc.getQuest().set_step(L1PcQuest.QUEST_SIMIZZ, 1);
				ctx.htmlid = "SIMIZZ7";
			} else if (s.equalsIgnoreCase("b")) {
				if (pc.getInventory().checkItem(40661)
						&& pc.getInventory().checkItem(40662)
						&& pc.getInventory().checkItem(40663)) {
					ctx.htmlid = "SIMIZZ8";
					pc.getQuest().set_step(L1PcQuest.QUEST_SIMIZZ, 2);
					ctx.materials = new int[] { 40661, 40662, 40663 };
					ctx.counts = new int[] { 1, 1, 1 };
					ctx.createitem = new int[] { 20044 };
					ctx.createcount = new int[] { 1 };
				} else {
					ctx.htmlid = "SIMIZZ9";
				}
			} else if (s.equalsIgnoreCase("d")) {
				ctx.htmlid = "SIMIZZ12";
				pc.getQuest().set_step(L1PcQuest.QUEST_SIMIZZ,
						L1PcQuest.QUEST_END);
			}
		}
		// (海賊島)
		else if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 71057) {
			// 聞
			if (s.equalsIgnoreCase("3")) {
				ctx.htmlid = "doil4";
			} else if (s.equalsIgnoreCase("6")) {
				ctx.htmlid = "doil6";
			} else if (s.equalsIgnoreCase("1")) {
				if (pc.getInventory().checkItem(40714)) {
					ctx.htmlid = "doil8";
					ctx.materials = new int[] { 40714 };
					ctx.counts = new int[] { 1 };
					ctx.createitem = new int[] { 40647 };
					ctx.createcount = new int[] { 1 };
					pc.getQuest().set_step(L1PcQuest.QUEST_DOIL,
							L1PcQuest.QUEST_END);
				} else {
					ctx.htmlid = "doil7";
				}
			}
		}
	}
}
