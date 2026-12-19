package com.lineage;

import com.lineage.server.model.PcCustomRefState;

/** PcCustomRefStateTest 自訂功能參照邊界測試（無 DB/server，CI 直接執行）。 */
public class PcCustomRefStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	private static void checkBool(final String name, final boolean actual, final boolean expected) {
		check(name, actual ? 1 : 0, expected ? 1 : 0);
	}

	public static void main(final String[] args) {
		final PcCustomRefState s = new PcCustomRefState();

		checkBool("initLookNull", s.getLookPlayerInstance() == null, true);
		checkBool("initClanStatNull", s.getClanStatData() == null, true);

		final com.custom.LookPlayerInstance look = new com.custom.LookPlayerInstance(null, "x", null, null, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
		s.setLookPlayerInstance(look);
		checkBool("lookIdentity", s.getLookPlayerInstance() == look, true);
		s.setLookPlayerInstance(null);
		checkBool("lookClearNull", s.getLookPlayerInstance() == null, true);

		final com.custom.clan.ClanStatData stat = new com.custom.clan.ClanStatData(1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, new String[0], new String[0], 0);
		s.setClanStatData(stat);
		checkBool("clanStatIdentity", s.getClanStatData() == stat, true);
		s.setClanStatData(null);
		checkBool("clanStatClearNull", s.getClanStatData() == null, true);

		s.setLookPlayerInstance(look);
		checkBool("lookIndependent", s.getLookPlayerInstance() == look, true);
		checkBool("clanStatIndependent", s.getClanStatData() == null, true);

		final PcCustomRefState other = new PcCustomRefState();
		checkBool("instanceIndependent", other.getLookPlayerInstance() == null, true);


		if (failures > 0) {
			System.out.println("PcCustomRefStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcCustomRefStateTest PASS");
	}
}
