package com.lineage.server.clientpackets;

import com.lineage.server.model.L1Object;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * NPC 對話 action 字串鏈城堡段分派（實體拆解第一百八十四輪
 * 自 C_NPCAction 抽出）：openigate/closeigate/askwartime/
 * inex/tax/withdrawal/cdeposit/employ/arrange/castlegate/
 * encw/enca/depositnpc/withdrawnpc，順序與原 else-if 鏈
 * 逐字一致；tax/employ/arrange 仍走 noOp 怪癖保留。
 * 原鏈中 select/map/apply 註解死碼（競賣揭示板）本輪
 * 一併移除（純註解、無行為）。route 純判斷；handle 回傳
 * NOT_MATCHED 繼續後段、HANDLED 已處理落回收尾。
 * s 為 null 時 NPE 原行為。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionCastleDispatch {

	public static final int NOT_MATCHED = 0;
	public static final int HANDLED = 1;

	private NpcActionCastleDispatch() {
	}

	public static int route(final String s) {
		if (s.equalsIgnoreCase("openigate")) {
			return 1;
		} else if (s.equalsIgnoreCase("closeigate")) {
			return 2;
		} else if (s.equalsIgnoreCase("askwartime")) {
			return 3;
		} else if (s.equalsIgnoreCase("inex")) {
			return 4;
		} else if (s.equalsIgnoreCase("tax")) {
			return 5;
		} else if (s.equalsIgnoreCase("withdrawal")) {
			return 6;
		} else if (s.equalsIgnoreCase("cdeposit")) {
			return 7;
		} else if (s.equalsIgnoreCase("employ")) {
			return 8;
		} else if (s.equalsIgnoreCase("arrange")) {
			return 9;
		} else if (s.equalsIgnoreCase("castlegate")) {
			return 10;
		} else if (s.equalsIgnoreCase("encw")) {
			return 11;
		} else if (s.equalsIgnoreCase("enca")) {
			return 12;
		} else if (s.equalsIgnoreCase("depositnpc")) {
			return 13;
		} else if (s.equalsIgnoreCase("withdrawnpc")) {
			return 14;
		}
		return NOT_MATCHED;
	}

	public static int handle(final L1PcInstance pc, final L1Object obj,
			final int objid, final String s,
			final NpcActionContext ctx) {
		switch (route(s)) {
		case 1: {
			final L1NpcInstance npc = (L1NpcInstance) obj;
			NpcActionCastleGate.openCloseGate(pc,
					npc.getNpcTemplate().get_npcId(), true);
			ctx.htmlid = "";
			return HANDLED;
		}
		case 2: {
			final L1NpcInstance npc = (L1NpcInstance) obj;
			NpcActionCastleGate.openCloseGate(pc,
					npc.getNpcTemplate().get_npcId(), false);
			ctx.htmlid = "";
			return HANDLED;
		}
		case 3:
			NpcActionWarTime.askWarTime((L1NpcInstance) obj, ctx);
			return HANDLED;
		case 4:
			NpcActionCastleFinance.inex(pc, ctx);
			return HANDLED;
		case 5:
			NpcActionCastleFinance.noOp(s);
			return HANDLED;
		case 6:
			NpcActionCastleFinance.withdrawal(pc);
			return HANDLED;
		case 7:
			NpcActionCastleFinance.cdeposit(pc);
			return HANDLED;
		case 8:
			NpcActionCastleFinance.noOp(s);
			return HANDLED;
		case 9:
			NpcActionCastleFinance.noOp(s);
			return HANDLED;
		case 10:
			NpcActionCastleFinance.castlegate(pc, ctx);
			return HANDLED;
		case 11:
			NpcActionEnchantPet.encw(pc, ctx);
			return HANDLED;
		case 12:
			NpcActionEnchantPet.enca(pc, ctx);
			return HANDLED;
		case 13:
			NpcActionEnchantPet.depositNpc(pc, ctx);
			return HANDLED;
		case 14:
			NpcActionEnchantPet.withdrawNpc(pc, objid);
			return HANDLED;
		default:
			return NOT_MATCHED;
		}
	}
}
