package com.lineage.server.clientpackets;

import com.lineage.server.model.L1CastleLocation;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * 業管理者/次元扉/物價稅率 handler（實體拆解第一百
 * 六十四輪自 C_NPCAction 主鏈抽出）：80074 業管理者
 * （karma>=10000000 才換靈魂水晶、恆關窗）、80057
 * karma html＋百分比、80059–80062 次元之扉、物價
 * pandora6/cold6/balsim3/mellin3/glen3（htmlid=s、
 * htmldata=城堡稅率）逐字搬移。判定抽純函式
 * isKarmaDoorNpc/isTaxAction/canSoulCrystal。主鏈四
 * 分支合一分派、npc 分支優先於物價分支、位置與
 * 順序不變。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionKarmaDoorTax {

	private NpcActionKarmaDoorTax() {
	}

	/** 是否屬本群 npcId。 */
	public static boolean isKarmaDoorNpc(final int npcId) {
		return (npcId == 80074) || (npcId == 80057) || (npcId == 80059)
				|| (npcId == 80060) || (npcId == 80061) || (npcId == 80062);
	}

	/** 是否物價稅率 action。 */
	public static boolean isTaxAction(final String s) {
		return s.equalsIgnoreCase("pandora6")
				|| s.equalsIgnoreCase("cold6")
				|| s.equalsIgnoreCase("balsim3")
				|| s.equalsIgnoreCase("mellin3")
				|| s.equalsIgnoreCase("glen3");
	}

	/** 80074 靈魂水晶門檻：karma>=10000000。 */
	public static boolean canSoulCrystal(final int karma) {
		return karma >= 10000000;
	}

	public static void handle(final L1PcInstance pc,
			final L1NpcInstance npc, final String s,
			final NpcActionContext ctx) {
		final int npcId = npc.getNpcTemplate().get_npcId();
		if (npcId == 80074) {
			if (canSoulCrystal(pc.getKarma())) {
				NpcActionKarmaCrystal.getSoulCrystalByKarma(pc, npc, s);
			}
			ctx.htmlid = "";
		} else if (npcId == 80057) {
			ctx.htmlid = NpcActionKarmaHtml
					.karmaLevelToHtmlId(pc.getKarmaLevel());
			ctx.htmldata = new String[] { String
					.valueOf(pc.getKarmaPercent()) };
		} else if ((npcId == 80059) || (npcId == 80060) || (npcId == 80061)
				|| (npcId == 80062)) {
			ctx.htmlid = NpcActionDimensionDoor.talk(pc, npc, s);
		} else if (isTaxAction(s)) {
			ctx.htmlid = s;
			final int taxRatesCastle = L1CastleLocation
					.getCastleTaxRateByNpcId(npcId);
			ctx.htmldata = new String[] { String.valueOf(taxRatesCastle) };
		}
	}
}
