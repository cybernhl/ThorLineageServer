package com.lineage;

import com.lineage.server.model.PcPkClanState;

/** PcPkClanState PK/血盟/性別邊界測試（無 DB/server，CI 直接執行）。 */
public class PcPkClanStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	private static void check(final String name, final Object actual, final Object expected) {
		if (expected == null ? actual != null : !expected.equals(actual)) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcPkClanState s = new PcPkClanState();

		check("initPkCount", s.get_PKcount(), 0);
		check("initPkCountForElf", s.getPkCountForElf(), 0);
		check("initClanid", s.getClanid(), 0);
		check("initClanname", s.getClanname(), null);
		check("initClanRank", s.getClanRank(), 0);
		check("initSex", s.get_sex(), 0);

		s.set_PKcount(5);
		s.setPkCountForElf(2);
		s.setClanid(12345);
		s.setClanname("clan");
		s.setClanRank(3);
		s.set_sex(1);
		check("pkCount", s.get_PKcount(), 5);
		check("pkCountForElf", s.getPkCountForElf(), 2);
		check("clanid", s.getClanid(), 12345);
		check("clanname", s.getClanname(), "clan");
		check("clanRank", s.getClanRank(), 3);
		check("sex", s.get_sex(), 1);

		// 原值存取無夾取；set_sex 以 (byte) 截斷怪癖保留
		s.set_PKcount(-1);
		s.set_sex(256);
		check("pkCountNegativeRaw", s.get_PKcount(), -1);
		check("sexByteTruncate256", s.get_sex(), 0);
		s.set_sex(257);
		check("sexByteTruncate257", s.get_sex(), 1);
		s.setClanname(null);
		check("clannameNullRaw", s.getClanname(), null);
		check("clanidIndependent", s.getClanid(), 12345);

		final PcPkClanState other = new PcPkClanState();
		check("instanceIndependent", other.get_PKcount(), 0);
		check("instanceIndependentClan", other.getClanname(), null);

		if (failures > 0) {
			System.out.println("PcPkClanStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcPkClanStateTest PASS");
	}
}
