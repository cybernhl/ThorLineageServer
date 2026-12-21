package com.lineage.server.clientpackets;

import com.add.CustomBaccarat;
import com.add.CustomTaiwanMahjong;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * NPC 對話前置分派判斷（實體拆解第一百一十二輪自
 * C_NPCAction 建構子前置段抽出，context 化後首個
 * handler 邊界）。只收純判斷：公告板 classname（決定
 * 是否多讀一個 readS，讀取本身留建構子）、距離 >3
 * 無效、麻將/百家樂 action 字串集合。呼叫點順序、
 * guard、寵物/召喚/executor/XML 分派與 fallthrough
 * 全部不動；s/classname 為 null 時仍由
 * equalsIgnoreCase 拋 NPE（原行為，靠外層 catch 吞掉），
 * 不改成回 false。無狀態、無全域查找。
 */
public final class NpcActionPreDispatch {

	private NpcActionPreDispatch() {
	}

	/** 公告板 NPC：封包需多讀一個字串（原兩分支皆 readS）。 */
	public static boolean isBoardClassname(final String classname) {
		return classname.equalsIgnoreCase("other.Npc_AuctionBoard")
				|| classname.equalsIgnoreCase("other.Npc_Board");
	}

	/** 距離檢查：任一軸差 >3 即無效（差值原為 Math.abs 結果）。 */
	public static boolean isTooFar(final int difflocx, final int difflocy) {
		return (difflocx > 3) || (difflocy > 3);
	}

	public static boolean isMahjongBetAction(final String s) {
		return s.equalsIgnoreCase("bet_type_0")
				|| s.equalsIgnoreCase("bet_type_1")
				|| s.equalsIgnoreCase("bet_type_2")
				|| s.equalsIgnoreCase("bet_type_3")
				|| s.equalsIgnoreCase("bet_type_4");
	}

	public static boolean isMahjongCheatAction(final String s) {
		return s.equalsIgnoreCase("cheat_0")
				|| s.equalsIgnoreCase("cheat_1")
				|| s.equalsIgnoreCase("cheat_2")
				|| s.equalsIgnoreCase("cheat_3")
				|| s.equalsIgnoreCase("cheat_4")
				|| s.equalsIgnoreCase("cheat_5")
				|| s.equalsIgnoreCase("cheat_6")
				|| s.equalsIgnoreCase("cheat_7")
				|| s.equalsIgnoreCase("cheat_8");
	}

	public static boolean isBaccaratAction(final String s) {
		return s.equalsIgnoreCase("bet_player")
				|| s.equalsIgnoreCase("bet_player_pair")
				|| s.equalsIgnoreCase("bet_Tie")
				|| s.equalsIgnoreCase("bet_banker_pair")
				|| s.equalsIgnoreCase("bet_banker")
				|| s.equalsIgnoreCase("bet_100")
				|| s.equalsIgnoreCase("bet_500")
				|| s.equalsIgnoreCase("bet_1000")
				|| s.equalsIgnoreCase("bet_10000")
				|| s.equalsIgnoreCase("bet_remove")
				|| s.equalsIgnoreCase("bet_exit");
	}

	/**
	 * 前置 guard 分派（實體拆解第一百八十八輪）：商店分支
	 * 順序 距離>麻將下注>麻將作弊；一般分支 百家樂>距離>
	 * 麻將下注>麻將作弊。includeBaccarat 區分兩分支，
	 * 順序不重排。回傳 0 無 guard 命中、1 百家樂、
	 * 2 距離過遠、3 麻將下注、4 麻將作弊。
	 */
	public static int guardRoute(final String s, final boolean tooFar,
			final boolean includeBaccarat) {
		if (includeBaccarat && isBaccaratAction(s)) {
			return 1;
		} else if (tooFar) {
			return 2;
		} else if (isMahjongBetAction(s)) {
			return 3;
		} else if (isMahjongCheatAction(s)) {
			return 4;
		}
		return 0;
	}

	/** @return true 表示 guard 命中、呼叫端應 return。 */
	public static boolean handleGuards(final L1PcInstance pc,
			final int objid, final String s, final int difflocx,
			final int difflocy, final boolean includeBaccarat) {
		switch (guardRoute(s, isTooFar(difflocx, difflocy),
				includeBaccarat)) {
		case 1:
			CustomBaccarat.getInstance().npcAction(pc, s);
			return true;
		case 2:
			return true;
		case 3:
			CustomTaiwanMahjong.get().npcAction(pc, objid, s);
			return true;
		case 4:
			CustomTaiwanMahjong.get().cheatAction(pc, s);
			return true;
		default:
			return false;
		}
	}
}
