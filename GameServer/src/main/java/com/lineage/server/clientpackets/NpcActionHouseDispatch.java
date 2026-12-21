package com.lineage.server.clientpackets;

import com.lineage.server.model.L1Object;
import com.lineage.server.model.Instance.L1HousekeeperInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * NPC 對話 action 字串鏈房屋段分派（實體拆解第一百八十五輪
 * 自 C_NPCAction 抽出）：open/close 城門門、expel、pay、
 * payfee、name、rem、tel0-3、upgrade、hall（管家地下室），
 * 順序與原 else-if 鏈逐字一致。route 純判斷（hall 需管家
 * 旗標；商人 hall 已由基本段先攔截）；handle 回傳
 * NOT_MATCHED 繼續後段、HANDLED 已處理落回收尾。
 * s 為 null 時 NPE 原行為。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionHouseDispatch {

	public static final int NOT_MATCHED = 0;
	public static final int HANDLED = 1;

	private NpcActionHouseDispatch() {
	}

	public static int route(final String s, final boolean isHousekeeper) {
		if (s.equalsIgnoreCase("open") || s.equalsIgnoreCase("close")) {
			return 1;
		} else if (s.equalsIgnoreCase("expel")) {
			return 2;
		} else if (s.equalsIgnoreCase("pay")) {
			return 3;
		} else if (s.equalsIgnoreCase("payfee")) {
			return 4;
		} else if (s.equalsIgnoreCase("name")) {
			return 5;
		} else if (s.equalsIgnoreCase("rem")) {
			return 6;
		} else if (s.equalsIgnoreCase("tel0")
				|| s.equalsIgnoreCase("tel1")
				|| s.equalsIgnoreCase("tel2")
				|| s.equalsIgnoreCase("tel3")) {
			return 7;
		} else if (s.equalsIgnoreCase("upgrade")) {
			return 8;
		} else if (s.equalsIgnoreCase("hall") && isHousekeeper) {
			return 9;
		}
		return NOT_MATCHED;
	}

	public static int handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx) {
		switch (route(s, obj instanceof L1HousekeeperInstance)) {
		case 1: {
			final L1NpcInstance npc = (L1NpcInstance) obj;
			NpcActionCastleDoor.openCloseDoor(pc, npc, s);
			ctx.htmlid = "";
			return HANDLED;
		}
		case 2: {
			final L1NpcInstance npc = (L1NpcInstance) obj;
			NpcActionClanGate.expelOtherClan(pc,
					npc.getNpcTemplate().get_npcId());
			ctx.htmlid = "";
			return HANDLED;
		}
		case 3: {
			final L1NpcInstance npc = (L1NpcInstance) obj;
			ctx.htmldata = NpcActionHouseHandler.makeHouseTaxStrings(pc, npc);
			ctx.htmlid = "agpay";
			return HANDLED;
		}
		case 4: {
			final L1NpcInstance npc = (L1NpcInstance) obj;
			NpcActionHouseTax.payFee(pc, npc);
			ctx.htmlid = "";
			return HANDLED;
		}
		case 5:
			NpcActionHouseKeeper.name(pc, (L1NpcInstance) obj, ctx);
			return HANDLED;
		case 6:
			NpcActionHouseKeeper.rem();
			return HANDLED;
		case 7:
			NpcActionHouseKeeper.tel(pc, (L1NpcInstance) obj, s, ctx);
			return HANDLED;
		case 8:
			NpcActionHouseKeeper.upgrade(pc, (L1NpcInstance) obj, ctx);
			return HANDLED;
		case 9:
			NpcActionHouseKeeper.hallBasement(pc, (L1NpcInstance) obj, ctx);
			return HANDLED;
		default:
			return NOT_MATCHED;
		}
	}
}
