package com.lineage;

import com.lineage.server.clientpackets.NpcActionWarehouse;
import com.lineage.server.model.L1Clan;

/**
 * NpcActionWarehouseTest 倉庫判定邊界測試（無 DB/server，
 * CI 直接執行）：密碼 -256、血盟 rank/稱謂矩陣。
 */
public class NpcActionWarehouseTest {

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
		check("pwdUnset", NpcActionWarehouse.warehousePasswordBlocks(-256), false);
		check("pwdZero", NpcActionWarehouse.warehousePasswordBlocks(0), true);
		check("pwdSet", NpcActionWarehouse.warehousePasswordBlocks(1234), true);
		check("publicNoTitle", NpcActionWarehouse.pledgeRankAllowed(
				L1Clan.CLAN_RANK_PUBLIC, ""), false);
		check("publicTitle", NpcActionWarehouse.pledgeRankAllowed(
				L1Clan.CLAN_RANK_PUBLIC, "knight"), true);
		check("guardianNoTitle", NpcActionWarehouse.pledgeRankAllowed(
				L1Clan.NORMAL_CLAN_RANK_GUARDIAN, ""), false);
		check("princeNoTitle", NpcActionWarehouse.pledgeRankAllowed(
				L1Clan.CLAN_RANK_PRINCE, ""), true);
		check("normalPrinceNullTitle", NpcActionWarehouse.pledgeRankAllowed(
				L1Clan.NORMAL_CLAN_RANK_PRINCE, null), true);
		check("rankZero", NpcActionWarehouse.pledgeRankAllowed(0, "x"), false);
		check("rankOne", NpcActionWarehouse.pledgeRankAllowed(1, "x"), false);
		check("rank99", NpcActionWarehouse.pledgeRankAllowed(99, "x"), false);
		boolean npe = false;
		try {
			NpcActionWarehouse.pledgeRankAllowed(L1Clan.CLAN_RANK_PUBLIC, null);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("publicNullTitleNpe", npe, true);
		if (failures > 0) {
			System.out.println("NpcActionWarehouseTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionWarehouseTest PASS");
	}
}
