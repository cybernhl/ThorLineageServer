package com.lineage.server.clientpackets;

import com.lineage.echo.ClientExecutor;
import com.lineage.server.model.L1Object;
import com.lineage.server.model.Instance.L1MerchantInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * NPC 對話 action 字串鏈基本段分派（實體拆解第一百八十三輪
 * 自 C_NPCAction 抽出，分派殼整理首段）：buy/sell/
 * retrieve 系/get/room/hall（商人）/return/enter，
 * 順序與原 else-if 鏈逐字一致。route 為純判斷（hall 需
 * 商人旗標，非商人 hall 落回後段管家 hall）；handle 回傳
 * NOT_MATCHED 表示繼續後段鏈、HANDLED 表示已處理落回
 * 收尾 html、RETURN 表示呼叫端應 return（retrieve 系
 * handler 回 true 時，原行為）。s 為 null 時
 * equalsIgnoreCase 拋 NPE（原行為），不改。
 * Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionBasicDispatch {

	public static final int NOT_MATCHED = 0;
	public static final int HANDLED = 1;
	public static final int RETURN = 2;

	private NpcActionBasicDispatch() {
	}

	public static int route(final String s, final boolean isMerchant) {
		if (s.equalsIgnoreCase("buy")) {
			return 1;
		} else if (s.equalsIgnoreCase("sell")) {
			return 2;
		} else if (s.equalsIgnoreCase("retrieve")) {
			return 3;
		} else if (s.equalsIgnoreCase("retrieve-elven")) {
			return 4;
		} else if (s.equalsIgnoreCase("retrieve-pledge")) {
			return 5;
		} else if (s.equalsIgnoreCase("get")) {
			return 6;
		} else if (s.equalsIgnoreCase("room")) {
			return 7;
		} else if (s.equalsIgnoreCase("hall") && isMerchant) {
			return 8;
		} else if (s.equalsIgnoreCase("return")) {
			return 9;
		} else if (s.equalsIgnoreCase("enter")) {
			return 10;
		}
		return NOT_MATCHED;
	}

	public static int handle(final L1PcInstance pc, final L1Object obj,
			final ClientExecutor client, final int objid, final String s,
			final NpcActionContext ctx) {
		switch (route(s, obj instanceof L1MerchantInstance)) {
		case 1:
			NpcActionShop.buy(pc, objid);
			return HANDLED;
		case 2:
			NpcActionShop.sell(pc, (L1NpcInstance) obj, objid, ctx);
			return HANDLED;
		case 3:
			return NpcActionWarehouse.retrieve(pc, client, objid)
					? RETURN : HANDLED;
		case 4:
			return NpcActionWarehouse.retrieveElven(pc, client, objid)
					? RETURN : HANDLED;
		case 5:
			return NpcActionWarehouse.retrievePledge(pc, client, objid)
					? RETURN : HANDLED;
		case 6:
			NpcActionGetReward.get(pc, (L1NpcInstance) obj, ctx);
			return HANDLED;
		case 7:
			NpcActionInnRent.room(pc, (L1NpcInstance) obj, ctx);
			return HANDLED;
		case 8:
			NpcActionInnRent.hall(pc, (L1NpcInstance) obj, ctx);
			return HANDLED;
		case 9:
			NpcActionInnReturn.returnRoom(pc, (L1NpcInstance) obj, ctx);
			return HANDLED;
		case 10:
			NpcActionInnReturn.enter(pc, (L1NpcInstance) obj, ctx);
			return HANDLED;
		default:
			return NOT_MATCHED;
		}
	}
}
