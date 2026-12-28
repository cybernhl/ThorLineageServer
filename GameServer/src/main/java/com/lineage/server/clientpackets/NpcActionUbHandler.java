package com.lineage.server.clientpackets;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.lineage.server.datatables.UBTable;
import com.lineage.server.datatables.storage.UBStorage;
import com.lineage.server.model.L1HauntedHouse;
import com.lineage.server.model.L1Location;
import com.lineage.server.model.L1Teleport;
import com.lineage.server.model.L1UltimateBattle;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.item.L1ItemId;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * UB（Ultimate Battle）／鬼屋主題 handler（實體拆解第一百
 * 二十二輪自 C_NPCAction 抽出，npcId 主題組第二組）。
 * 主鏈分派（ent/par/info 與 npcId 條件、ent 先無條件
 * watchUb(50038) 的既有行為）位置與優先序不變，只換
 * 呼叫目標；入場拒絕判定抽純函式供特徵測試鎖定
 * （判定順序：時間外 colos2 → 競技中 colos1 → 滿員
 * colos4；鬼屋：進行中 1182 → 滿 10 人 1184）。
 * Smoke 不覆蓋 NPC 對話，等價靠判定邊界測試＋逐字搬移。
 */
public final class NpcActionUbHandler {

	private static final Log _log = LogFactory
			.getLog(NpcActionUbHandler.class);

	private NpcActionUbHandler() {
	}

	/** UB 入場拒絕 htmlid；可入場回 null。判定順序逐字保留。 */
	public static String ubEnterRejection(final boolean active,
			final boolean canEnter, final boolean nowUb,
			final int membersCount, final int maxPlayer) {
		if (!active || !canEnter) { // 時間外
			return "colos2";
		}
		if (nowUb) { // 競技中
			return "colos1";
		}
		if (membersCount >= maxPlayer) { // 定員
			return "colos4";
		}
		return null;
	}

	/** 鬼屋入場拒絕訊息 id；可入場回 0。判定順序逐字保留。 */
	public static int hauntedHouseRejection(final boolean playing,
			final int membersCount) {
		if (playing) { // 競技中
			return 1182;
		}
		if (membersCount >= 10) { // 定員
			return 1184;
		}
		return 0;
	}

	public static String watchUb(final L1PcInstance pc, final int npcId) {
		final UBStorage ubTable = UBTable.getInstance();
		final L1UltimateBattle ub = ubTable.getUbForNpcId(npcId);
		final L1Location loc = ub.getLocation();
		if (pc.getInventory().consumeItem(L1ItemId.ADENA, 100)) {
			try {
				pc.save();
				pc.beginGhost(loc.getX(), loc.getY(), (short) loc.getMapId(),
						true);

			} catch (final Exception e) {
				_log.error(e.getLocalizedMessage(), e);
			}

		} else {
			pc.sendPackets(new S_ServerMessage(189)); // 189 \f1金幣不足。
		}
		return "";
	}

	public static String enterUb(final L1PcInstance pc, final int npcId) {
		final UBStorage ubTable = UBTable.getInstance();
		final L1UltimateBattle ub = ubTable.getUbForNpcId(npcId);
		final String rejection = ubEnterRejection(ub.isActive(),
				ub.canPcEnter(pc), ub.isNowUb(), ub.getMembersCount(),
				ub.getMaxPlayer());
		if (rejection != null) {
			return rejection;
		}

		ub.addMember(pc); // 追加
		final L1Location loc = ub.getLocation().randomLocation(10, false);
		L1Teleport.teleport(pc, loc.getX(), loc.getY(), ub.getMapId(), 5, true);
		return "";
	}

	public static String enterHauntedHouse(final L1PcInstance pc) {
		final int rejection = hauntedHouseRejection(
				L1HauntedHouse.getInstance().getHauntedHouseStatus()
						== L1HauntedHouse.STATUS_PLAYING,
				L1HauntedHouse.getInstance().getMembersCount());
		if (rejection != 0) {
			pc.sendPackets(new S_ServerMessage(rejection));
			return "";
		}

		L1HauntedHouse.getInstance().addMember(pc); // 追加
		L1Teleport.teleport(pc, 32722, 32830, (short) 5140, 2, true);
		return "";
	}

	public static String[] makeUbInfoStrings(final int npcId) {
		final UBStorage ubTable = UBTable.getInstance();
		final L1UltimateBattle ub = ubTable.getUbForNpcId(npcId);
		return ub.makeUbInfoStrings();
	}

	/** 鬼屋 npcId（80085-80087）。 */
	public static boolean isHauntedHouseNpc(final int npcId) {
		return (npcId == 80085) || (npcId == 80086) || (npcId == 80087);
	}

	/** ent 分流：1=鬼屋、2=副管理人觀戰、0=UB 入場。 */
	public static int entRoute(final int npcId) {
		if (isHauntedHouseNpc(npcId)) {
			return 1;
		} else if ((npcId == 50038) || (npcId == 50042)
				|| (npcId == 50029) || (npcId == 50019)
				|| (npcId == 50062)) { // 副管理人の場合は観戦
			return 2;
		}
		return 0;
	}

	public static void ent(final L1PcInstance pc,
			final L1NpcInstance npc, final NpcActionContext ctx) {
		watchUb(pc, 50038);
		final int npcId = npc.getNpcId();
		if (entRoute(npcId) == 1) {
			ctx.htmlid = enterHauntedHouse(pc);
		} else if (entRoute(npcId) == 2) {
			ctx.htmlid = watchUb(pc, npcId);
		} else {
			ctx.htmlid = enterUb(pc, npcId);
		}
	}

	public static void par(final L1PcInstance pc,
			final L1NpcInstance npc, final NpcActionContext ctx) {
		ctx.htmlid = enterUb(pc, npc.getNpcId());
	}

	public static void info(final L1NpcInstance npc,
			final NpcActionContext ctx) {
		final int npcId = npc.getNpcId();
		if (isHauntedHouseNpc(npcId)) {
		} else {
			ctx.htmlid = "colos2";
		}
	}

	public static void sco(final NpcActionContext ctx) {
		ctx.htmldata = new String[10];
		ctx.htmlid = "colos3";
	}
}
