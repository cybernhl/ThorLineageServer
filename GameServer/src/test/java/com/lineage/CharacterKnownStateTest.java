package com.lineage;

import com.lineage.server.model.CharacterKnownState;
import com.lineage.server.model.L1Object;

/** CharacterKnownStateTest 角色認識物件邊界測試（無 DB/server，CI 直接執行）。 */
public class CharacterKnownStateTest {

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
		final CharacterKnownState s = new CharacterKnownState();
		final L1Object a = new L1Object();
		final L1Object b = new L1Object();

		check("initKnownObjectsEmpty", s.getKnownObjects().size(), 0);
		check("initKnownPlayersEmpty", s.getKnownPlayers().size(), 0);
		checkBool("knownsObjectInitFalse", s.knownsObject(a), false);
		checkBool("knownObjectsSameInstance", s.getKnownObjects() == s.getKnownObjects(), true);
		checkBool("knownPlayersSameInstance", s.getKnownPlayers() == s.getKnownPlayers(), true);
		s.addKnownObject(a);
		checkBool("knownsObjectAfterAdd", s.knownsObject(a), true);
		check("knownObjectsSize1", s.getKnownObjects().size(), 1);
		check("nonPcNotInPlayers", s.getKnownPlayers().size(), 0);
		s.addKnownObject(a);
		check("duplicateAddNoop", s.getKnownObjects().size(), 1);
		s.addKnownObject(b);
		check("knownObjectsSize2", s.getKnownObjects().size(), 2);
		s.addKnownObject(null);
		checkBool("nullStoredQuirk", s.knownsObject(null), true);
		check("knownObjectsSize3WithNull", s.getKnownObjects().size(), 3);
		s.removeKnownObject(a);
		checkBool("knownsObjectAfterRemove", s.knownsObject(a), false);
		check("knownObjectsSizeAfterRemove", s.getKnownObjects().size(), 2);
		s.removeKnownObject(a);
		check("removeAbsentNoop", s.getKnownObjects().size(), 2);
		s.getKnownObjects().add(a);
		checkBool("bodyMutationVisible", s.knownsObject(a), true);
		s.removeAllKnownObjects();
		check("clearKnownObjects", s.getKnownObjects().size(), 0);
		check("clearKnownPlayers", s.getKnownPlayers().size(), 0);
		checkBool("knownsObjectAfterClear", s.knownsObject(b), false);

		final CharacterKnownState other = new CharacterKnownState();
		checkBool("independenceInstance", other.getKnownObjects() != s.getKnownObjects(), true);
		check("independenceEmpty", other.getKnownObjects().size(), 0);

		if (failures > 0) {
			System.out.println("CharacterKnownStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CharacterKnownStateTest PASS");
	}
}
