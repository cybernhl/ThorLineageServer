package com.lineage.server.clientpackets;

import java.util.Random;

import com.lineage.echo.ClientExecutor;
import com.lineage.server.model.L1Object;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * NPC 對話 npcId 主題組分派段（實體拆解第一百八十七輪
 * 自 C_NPCAction 抽出）：OrcInvestigation 起至
 * RarsonKuen 共 24 組 handler 的 else-if 鏈，順序
 * 逐字不重排（KarmaDoorTax 的 tax action 與
 * TownMaster 的 town action 兩個字串判定位置不變）。
 * route 純判斷（npcId + s）；handle 回傳 NOT_MATCHED
 * 落回收尾、HANDLED 已處理。obj 非 NPC 時原鏈
 * ((L1NpcInstance) obj) 轉型拋 ClassCastException
 * 靠外層 catch 吞掉，本段在 handle 入口同樣轉型
 * 取 npcId，行為等價。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionNpcIdDispatch {

	public static final int NOT_MATCHED = 0;
	public static final int HANDLED = 1;

	private NpcActionNpcIdDispatch() {
	}

	public static int route(final int npcId, final String s) {
		if (NpcActionOrcInvestigation.isInvestigationNpc(npcId)) {
			return 1;
		} else if (NpcActionKarmaMeet.isMeetNpc(npcId)) {
			return 2;
		} else if (NpcActionAliceSmith.isSmithNpc(npcId)) {
			return 3;
		} else if (NpcActionBarlogMeet.isBarlogNpc(npcId)) {
			return 4;
		} else if (NpcActionYaheeTail.isYaheeNpc(npcId)) {
			return 5;
		} else if (NpcActionBarlogSmith.isSmithNpc(npcId)) {
			return 6;
		} else if (NpcActionKarmaDoorTax.isKarmaDoorNpc(npcId)
				|| NpcActionKarmaDoorTax.isTaxAction(s)) {
			return 7;
		} else if (NpcActionTownMaster.isTownAction(s)) {
			return 8;
		} else if (NpcActionAdvisorHealer.isAdvisorHealerNpc(npcId)) {
			return 9;
		} else if (NpcActionCancelQuestStart.isCancelQuestNpc(npcId)) {
			return 10;
		} else if (NpcActionTreasureSimizz.isTreasureSimizzNpc(npcId)) {
			return 11;
		} else if (NpcActionPirateQuest.isPirateQuestNpc(npcId)) {
			return 12;
		} else if (NpcActionCrystalLizard.isCrystalLizardNpc(npcId)) {
			return 13;
		} else if (NpcActionKeplisha.isKeplishaNpc(npcId)) {
			return 14;
		} else if (NpcActionArumHelmet.isArumHelmetNpc(npcId)) {
			return 15;
		} else if (NpcActionErisVoyager.isErisVoyagerNpc(npcId)) {
			return 16;
		} else if (NpcActionPerita.isPeritaNpc(npcId)) {
			return 17;
		} else if (NpcActionRumtis.isRumtisNpc(npcId)) {
			return 18;
		} else if (NpcActionLasHistory.isLasHistoryNpc(npcId)) {
			return 19;
		} else if (NpcActionDesireAgent.isDesireAgentNpc(npcId)) {
			return 20;
		} else if (NpcActionShadowAgent.isShadowAgentNpc(npcId)) {
			return 21;
		} else if (NpcActionJoeGolem.isJoeGolemNpc(npcId)) {
			return 22;
		} else if (NpcActionTebeGate.isTebeGateNpc(npcId)) {
			return 23;
		} else if (NpcActionRarsonKuen.isRarsonKuenNpc(npcId)) {
			return 24;
		}
		return NOT_MATCHED;
	}

	public static int handle(final L1PcInstance pc, final L1Object obj,
			final String s, final NpcActionContext ctx,
			final ClientExecutor client, final Random random)
			throws Exception {
		final int npcId = ((L1NpcInstance) obj).getNpcTemplate()
				.get_npcId();
		switch (route(npcId, s)) {
		case 1:
			NpcActionOrcInvestigation.handle(pc, (L1NpcInstance) obj, s, ctx);
			return HANDLED;
		case 2:
			NpcActionKarmaMeet.handle(pc, (L1NpcInstance) obj, s, ctx);
			return HANDLED;
		case 3:
			NpcActionAliceSmith.handle(pc, (L1NpcInstance) obj, s, ctx);
			return HANDLED;
		case 4:
			NpcActionBarlogMeet.handle(pc, (L1NpcInstance) obj, s, ctx);
			return HANDLED;
		case 5:
			NpcActionYaheeTail.handle(pc, (L1NpcInstance) obj, s, ctx);
			return HANDLED;
		case 6:
			NpcActionBarlogSmith.handle(pc, (L1NpcInstance) obj, s, ctx);
			return HANDLED;
		case 7:
			NpcActionKarmaDoorTax.handle(pc, (L1NpcInstance) obj, s, ctx);
			return HANDLED;
		case 8:
			NpcActionTownMaster.handle(pc, obj, s, ctx);
			return HANDLED;
		case 9:
			NpcActionAdvisorHealer.handle(pc, obj, s, ctx, random);
			return HANDLED;
		case 10:
			NpcActionCancelQuestStart.handle(pc, obj, s, ctx);
			return HANDLED;
		case 11:
			NpcActionTreasureSimizz.handle(pc, obj, s, ctx, random);
			return HANDLED;
		case 12:
			NpcActionPirateQuest.handle(pc, obj, s, ctx);
			return HANDLED;
		case 13:
			NpcActionCrystalLizard.handle(pc, obj, s, ctx);
			return HANDLED;
		case 14:
			NpcActionKeplisha.handle(pc, obj, s, ctx, client, random);
			return HANDLED;
		case 15:
			NpcActionArumHelmet.handle(pc, obj, s, ctx);
			return HANDLED;
		case 16:
			NpcActionErisVoyager.handle(pc, obj, s, ctx, random);
			return HANDLED;
		case 17:
			NpcActionPerita.handle(pc, obj, s, ctx);
			return HANDLED;
		case 18:
			NpcActionRumtis.handle(pc, obj, s, ctx);
			return HANDLED;
		case 19:
			NpcActionLasHistory.handle(pc, obj, s, ctx);
			return HANDLED;
		case 20:
			NpcActionDesireAgent.handle(pc, obj, s, ctx, client);
			return HANDLED;
		case 21:
			NpcActionShadowAgent.handle(pc, obj, s, ctx, client);
			return HANDLED;
		case 22:
			NpcActionJoeGolem.handle(pc, obj, s, ctx);
			return HANDLED;
		case 23:
			NpcActionTebeGate.handle(pc, obj, s, ctx);
			return HANDLED;
		case 24:
			NpcActionRarsonKuen.handle(pc, obj, s, ctx);
			return HANDLED;
		default:
			return NOT_MATCHED;
		}
	}
}
