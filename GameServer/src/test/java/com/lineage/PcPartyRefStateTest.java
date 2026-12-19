package com.lineage;

import com.lineage.server.model.PcPartyRefState;

/** PcPartyRefStateTest 隊伍參照邊界測試（無 DB/server，CI 直接執行）。 */
public class PcPartyRefStateTest {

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
		final PcPartyRefState s = new PcPartyRefState();

		checkBool("initPartyNull", s.getParty() == null, true);
		checkBool("initChatPartyNull", s.getChatParty() == null, true);

		final com.lineage.server.model.L1Party party = new com.lineage.server.model.L1Party();
		s.setParty(party);
		checkBool("partyIdentity", s.getParty() == party, true);
		s.setParty(null);
		checkBool("partyClearNull", s.getParty() == null, true);

		final com.lineage.server.model.L1ChatParty chatParty = new com.lineage.server.model.L1ChatParty();
		s.setChatParty(chatParty);
		checkBool("chatPartyIdentity", s.getChatParty() == chatParty, true);
		s.setChatParty(null);
		checkBool("chatPartyClearNull", s.getChatParty() == null, true);

		s.setParty(party);
		checkBool("partyIndependent", s.getParty() == party, true);
		checkBool("chatPartyIndependent", s.getChatParty() == null, true);

		final PcPartyRefState other = new PcPartyRefState();
		checkBool("instanceIndependent", other.getParty() == null, true);


		if (failures > 0) {
			System.out.println("PcPartyRefStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcPartyRefStateTest PASS");
	}
}
