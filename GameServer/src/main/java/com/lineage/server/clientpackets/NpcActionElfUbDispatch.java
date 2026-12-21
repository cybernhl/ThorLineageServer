package com.lineage.server.clientpackets;

import com.lineage.echo.ClientExecutor;
import com.lineage.server.model.L1Object;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * NPC 對話 action 字串鏈精靈/UB/加速變身段分派
 * （實體拆解第一百八十六輪自 C_NPCAction 抽出）：
 * fire/water/air/earth、init、exp、ent、par、info、
 * sco、haste、變身 morph，順序與原 else-if 鏈逐字一致。
 * route 純判斷（morph 以 morphPolyId 值傳入，-1 表示
 * 非變身字串，原判定 morphPolyId(s) != -1）；
 * handle 回傳 NOT_MATCHED 繼續後段、HANDLED 已處理
 * 落回收尾、RETURN 呼叫端應 return（setAttr/init
 * 回 true 時，原行為）。setAttr/init 宣告 throws
 * Exception 原樣保留（外層 catch 吞掉）。
 * s 為 null 時 NPE 原行為。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionElfUbDispatch {

	public static final int NOT_MATCHED = 0;
	public static final int HANDLED = 1;
	public static final int RETURN = 2;

	private NpcActionElfUbDispatch() {
	}

	public static int route(final String s, final int morphPolyId) {
		if (s.equalsIgnoreCase("fire") || s.equalsIgnoreCase("water")
				|| s.equalsIgnoreCase("air")
				|| s.equalsIgnoreCase("earth")) {
			return 1;
		} else if (s.equalsIgnoreCase("init")) {
			return 2;
		} else if (s.equalsIgnoreCase("exp")) {
			return 3;
		} else if (s.equalsIgnoreCase("ent")) {
			return 4;
		} else if (s.equalsIgnoreCase("par")) {
			return 5;
		} else if (s.equalsIgnoreCase("info")) {
			return 6;
		} else if (s.equalsIgnoreCase("sco")) {
			return 7;
		} else if (s.equalsIgnoreCase("haste")) {
			return 8;
		} else if (morphPolyId != -1) {
			return 9;
		}
		return NOT_MATCHED;
	}

	public static int handle(final L1PcInstance pc, final L1Object obj,
			final ClientExecutor client, final String s,
			final NpcActionContext ctx) throws Exception {
		switch (route(s, NpcActionHasteMorph.morphPolyId(s))) {
		case 1:
			return NpcActionElfAttr.setAttr(pc, s, ctx)
					? RETURN : HANDLED;
		case 2:
			return NpcActionElfAttr.init(pc, ctx) ? RETURN : HANDLED;
		case 3:
			NpcActionExpRestore.exp(pc, ctx);
			return HANDLED;
		case 4:
			NpcActionUbHandler.ent(pc, (L1NpcInstance) obj, ctx);
			return HANDLED;
		case 5:
			NpcActionUbHandler.par(pc, (L1NpcInstance) obj, ctx);
			return HANDLED;
		case 6:
			NpcActionUbHandler.info((L1NpcInstance) obj, ctx);
			return HANDLED;
		case 7:
			NpcActionUbHandler.sco(ctx);
			return HANDLED;
		case 8:
			NpcActionHasteMorph.haste(pc, (L1NpcInstance) obj, ctx);
			return HANDLED;
		case 9:
			NpcActionHasteMorph.morph(client, s, ctx);
			return HANDLED;
		default:
			return NOT_MATCHED;
		}
	}
}
