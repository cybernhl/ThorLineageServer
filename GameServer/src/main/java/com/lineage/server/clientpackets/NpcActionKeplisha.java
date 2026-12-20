package com.lineage.server.clientpackets;

import java.util.Random;

import com.lineage.echo.ClientExecutor;
import com.lineage.server.model.L1Object;
import com.lineage.server.model.L1PcQuest;
import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.item.L1ItemId;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * 占星術師 Keplisha handler（實體拆解第一百七十一輪自
 * C_NPCAction 主鏈抽出）：80079 0 契約給壺 41312、
 * 1 援助金 1000 金幣＋玉 41313 換守護 41314 與隨機
 * horos html、2 祝福變身 poly 6180+random(64) 與
 * horomon html、3 破棄契約消費 41312/41313/41314
 * 逐字搬移。判定抽純函式 isKeplishaNpc/fortuneCost/
 * horosHtml/horomonHtml/polyId。主鏈單分支原位置
 * 分派、順序不變。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionKeplisha {

	private NpcActionKeplisha() {
	}

	/** 是否占星術師 npcId。 */
	public static boolean isKeplishaNpc(final int npcId) {
		return npcId == 80079;
	}

	/** 運勢援助金金幣。 */
	public static int fortuneCost() {
		return 1000;
	}

	/** 運勢 html：htmlA 1-3→horosa/b/c + htmlB，其他 null。 */
	public static String horosHtml(final int htmlA, final int htmlB) {
		if (htmlA == 1) {
			return "horosa" + htmlB;
		} else if (htmlA == 2) {
			return "horosb" + htmlB;
		} else if (htmlA == 3) {
			return "horosc" + htmlB;
		}
		return null;
	}

	/** 祝福 html：1-9→horomon11/12/13/21/22/23/31/32/33，其他 null。 */
	public static String horomonHtml(final int html) {
		final String[] names = { "horomon11", "horomon12", "horomon13",
				"horomon21", "horomon22", "horomon23", "horomon31",
				"horomon32", "horomon33" };
		if ((html < 1) || (html > names.length)) {
			return null;
		}
		return names[html - 1];
	}

	/** 祝福變身 polyId：6180+roll(0-63)。 */
	public static int polyId(final int roll) {
		return 6180 + roll;
	}

	public static void handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx,
			final ClientExecutor client, final Random random) {
		// 占星術師
		if (((L1NpcInstance) obj).getNpcTemplate().get_npcId() == 80079) {
			// 魂契約結
			if (s.equalsIgnoreCase("0")) {
				if (!pc.getInventory().checkItem(41312)) { // 占星術師壺
					final L1ItemInstance item = pc.getInventory()
							.storeItem(41312, 1);
					if (item != null) {
						pc.sendPackets(new S_ServerMessage(143,
								((L1NpcInstance) obj).getNpcTemplate()
										.get_name(), item.getItem()
										.getNameId())); // \f1%0%1。
						pc.getQuest().set_step(L1PcQuest.QUEST_KEPLISHA,
								L1PcQuest.QUEST_END);
					}
					ctx.htmlid = "keplisha7";
				}
			}
			// 援助金出運勢見
			else if (s.equalsIgnoreCase("1")) {
				if (!pc.getInventory().checkItem(41314)) { // 占星術師守
					if (pc.getInventory().checkItem(L1ItemId.ADENA, fortuneCost())) {
						ctx.materials = new int[] { L1ItemId.ADENA, 41313 }; // 、占星術師玉
						ctx.counts = new int[] { fortuneCost(), 1 };
						ctx.createitem = new int[] { 41314 }; // 占星術師守
						ctx.createcount = new int[] { 1 };
						final int htmlA = random.nextInt(3) + 1;
						final int htmlB = random.nextInt(100) + 1;
						switch (htmlA) {
						case 1:
							ctx.htmlid = horosHtml(htmlA, htmlB); // horosa1 ~
							// horosa100
							break;
						case 2:
							ctx.htmlid = horosHtml(htmlA, htmlB); // horosb1 ~
							// horosb100
							break;
						case 3:
							ctx.htmlid = horosHtml(htmlA, htmlB); // horosc1 ~
							// horosc100
							break;
						default:
							break;
						}
					} else {
						ctx.htmlid = "keplisha8";
					}
				}
			}
			// 祝福受
			else if (s.equalsIgnoreCase("2")) {
				if (pc.getTempCharGfx() != pc.getClassId()) {
					ctx.htmlid = "keplisha9";
				} else {
					if (pc.getInventory().checkItem(41314)) { // 占星術師守
						pc.getInventory().consumeItem(41314, 1); // 占星術師守
						final int html = random.nextInt(9) + 1;
						final int PolyId = polyId(random.nextInt(64));
						NpcActionPolyHandler.polyByKeplisha(client, PolyId);
						switch (html) {
						case 1:
							ctx.htmlid = horomonHtml(html);
							break;
						case 2:
							ctx.htmlid = horomonHtml(html);
							break;
						case 3:
							ctx.htmlid = horomonHtml(html);
							break;
						case 4:
							ctx.htmlid = horomonHtml(html);
							break;
						case 5:
							ctx.htmlid = horomonHtml(html);
							break;
						case 6:
							ctx.htmlid = horomonHtml(html);
							break;
						case 7:
							ctx.htmlid = horomonHtml(html);
							break;
						case 8:
							ctx.htmlid = horomonHtml(html);
							break;
						case 9:
							ctx.htmlid = horomonHtml(html);
							break;
						default:
							break;
						}
					}
				}
			}
			// 壺割契約破棄
			else if (s.equalsIgnoreCase("3")) {
				if (pc.getInventory().checkItem(41312)) { // 占星術師壺
					pc.getInventory().consumeItem(41312, 1);
					ctx.htmlid = "";
				}
				if (pc.getInventory().checkItem(41313)) { // 占星術師玉
					pc.getInventory().consumeItem(41313, 1);
					ctx.htmlid = "";
				}
				if (pc.getInventory().checkItem(41314)) { // 占星術師守
					pc.getInventory().consumeItem(41314, 1);
					ctx.htmlid = "";
				}
			}
		}
	}
}
