package com.lineage;

import com.lineage.server.clientpackets.NpcActionHouseHandler;

/** NpcActionHouseHandlerTest 房屋賣屋/稅字串邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcActionHouseHandlerTest {

	private static int failures = 0;

	private static void check(final String name, final String actual,
			final String expected) {
		if (expected == null ? actual != null : !expected.equals(actual)) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected
					+ " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		// 賣屋判定順序
		check("noClan", NpcActionHouseHandler.sellHouseRejection(false, 5,
				true, true, true, false), "");
		check("noHouse", NpcActionHouseHandler.sellHouseRejection(true, 0,
				true, true, true, false), "");
		check("notKeeper", NpcActionHouseHandler.sellHouseRejection(true, 5,
				false, true, true, false), "");
		check("notCrown", NpcActionHouseHandler.sellHouseRejection(true, 5,
				true, false, true, false), "518");
		check("notLeader", NpcActionHouseHandler.sellHouseRejection(true, 5,
				true, true, false, false), "518");
		check("onSale", NpcActionHouseHandler.sellHouseRejection(true, 5,
				true, true, true, true), "agonsale");
		check("sellable", NpcActionHouseHandler.sellHouseRejection(true, 5,
				true, true, true, false), null);
		// 優先序：無血盟優先於販售中、非君主優先於販售中
		check("noClanBeforeOnSale",
				NpcActionHouseHandler.sellHouseRejection(false, 0, false,
						false, false, true),
				"");
		check("notCrownBeforeOnSale",
				NpcActionHouseHandler.sellHouseRejection(true, 5, true,
						false, false, true),
				"518");

		// 稅字串
		final String[] tax = NpcActionHouseHandler.houseTaxStrings("keeper",
				3, 12, 31, 23);
		check("taxName", tax[0], "keeper");
		check("taxAmount", tax[1], "30000");
		check("taxMonth", tax[2], "12");
		check("taxDay", tax[3], "31");
		check("taxHour", tax[4], "23");
		check("taxZeroMembers",
				NpcActionHouseHandler.houseTaxStrings("k", 0, 1, 1, 0)[1],
				"0");

		final String[] def = NpcActionHouseHandler
				.defaultHouseTaxStrings("keeper");
		check("defaultName", def[0], "keeper");
		check("defaultAmount", def[1], "2000");
		check("defaultMonth", def[2], "1");
		check("defaultDay", def[3], "1");
		check("defaultHour", def[4], "00");

		if (failures > 0) {
			System.out.println("NpcActionHouseHandlerTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionHouseHandlerTest PASS");
	}
}
