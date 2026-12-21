package com.lineage;

import com.lineage.server.clientpackets.NpcActionPreDispatch;

/** NpcActionPreDispatchTest 前置分派判斷邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcActionPreDispatchTest {

	private static int failures = 0;

	private static void check(final String name, final boolean actual,
			final boolean expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected
					+ " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		check("boardAuction",
				NpcActionPreDispatch
						.isBoardClassname("other.Npc_AuctionBoard"),
				true);
		check("boardBoard",
				NpcActionPreDispatch.isBoardClassname("other.Npc_Board"),
				true);
		check("boardCase",
				NpcActionPreDispatch.isBoardClassname("OTHER.NPC_BOARD"),
				true);
		check("boardOther",
				NpcActionPreDispatch.isBoardClassname("other.Npc_Shop"),
				false);
		check("boardEmpty", NpcActionPreDispatch.isBoardClassname(""), false);
		boolean npe = false;
		try {
			NpcActionPreDispatch.isBoardClassname(null);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("boardNullNpe", npe, true);

		check("tooFar33", NpcActionPreDispatch.isTooFar(3, 3), false);
		check("tooFar40", NpcActionPreDispatch.isTooFar(4, 0), true);
		check("tooFar04", NpcActionPreDispatch.isTooFar(0, 4), true);
		check("tooFar00", NpcActionPreDispatch.isTooFar(0, 0), false);
		check("tooFarNegativeRaw", NpcActionPreDispatch.isTooFar(-5, 0),
				false);

		for (int i = 0; i <= 4; i++) {
			check("mahjongBet" + i,
					NpcActionPreDispatch.isMahjongBetAction("bet_type_" + i),
					true);
		}
		check("mahjongBetCase",
				NpcActionPreDispatch.isMahjongBetAction("BET_TYPE_2"), true);
		check("mahjongBet5",
				NpcActionPreDispatch.isMahjongBetAction("bet_type_5"), false);
		check("mahjongBetCheat",
				NpcActionPreDispatch.isMahjongBetAction("cheat_0"), false);

		for (int i = 0; i <= 8; i++) {
			check("mahjongCheat" + i,
					NpcActionPreDispatch.isMahjongCheatAction("cheat_" + i),
					true);
		}
		check("mahjongCheat9",
				NpcActionPreDispatch.isMahjongCheatAction("cheat_9"), false);
		check("mahjongCheatCase",
				NpcActionPreDispatch.isMahjongCheatAction("CHEAT_8"), true);

		final String[] baccarat = { "bet_player", "bet_player_pair",
				"bet_Tie", "bet_banker_pair", "bet_banker", "bet_100",
				"bet_500", "bet_1000", "bet_10000", "bet_remove",
				"bet_exit" };
		for (final String action : baccarat) {
			check("baccarat_" + action,
					NpcActionPreDispatch.isBaccaratAction(action), true);
		}
		check("baccaratCase",
				NpcActionPreDispatch.isBaccaratAction("BET_TIE"), true);
		check("baccaratMahjong",
				NpcActionPreDispatch.isBaccaratAction("bet_type_0"), false);

		npe = false;
		try {
			NpcActionPreDispatch.isMahjongBetAction(null);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("actionNullNpe", npe, true);


		// guardRoute（第一百八十八輪）：兩分支順序
		check("guardBaccaratFirst",
				NpcActionPreDispatch.guardRoute("bet_player", true, true) == 1,
				true);
		check("guardShopNoBaccarat",
				NpcActionPreDispatch.guardRoute("bet_player", true, false) == 2,
				true);
		check("guardTooFarBeforeMahjong",
				NpcActionPreDispatch.guardRoute("bet_type_0", true, false) == 2,
				true);
		check("guardMahjongBet",
				NpcActionPreDispatch.guardRoute("bet_type_0", false, true) == 3,
				true);
		check("guardMahjongCheat",
				NpcActionPreDispatch.guardRoute("cheat_0", false, false) == 4,
				true);
		check("guardNone",
				NpcActionPreDispatch.guardRoute("buy", false, true) == 0,
				true);
		check("guardShopTooFarNullS",
				NpcActionPreDispatch.guardRoute(null, true, false) == 2,
				true);
		npe = false;
		try {
			NpcActionPreDispatch.guardRoute(null, true, true);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("guardNormalNullNpe", npe, true);

		if (failures > 0) {
			System.out
					.println("NpcActionPreDispatchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionPreDispatchTest PASS");
	}
}
