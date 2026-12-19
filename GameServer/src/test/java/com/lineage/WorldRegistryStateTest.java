package com.lineage;

import java.util.Arrays;
import java.util.Collections;

import com.lineage.server.model.L1Object;
import com.lineage.server.world.WorldRegistryState;

/** WorldRegistryStateTest 世界集合登錄邊界測試（無 DB/server，CI 直接執行）。 */
public class WorldRegistryStateTest {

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
		final WorldRegistryState s = new WorldRegistryState(Arrays.asList(4, 0, 100));

		check("initAllPlayersEmpty", s.getAllPlayersMap().size(), 0);
		check("initAllObjectsEmpty", s.getAllObjectsMap().size(), 0);
		check("visibleMapCount", s.getVisibleObjectsMap().size(), 3);
		checkBool("visibleMap4NonNull", s.getVisibleObjectsMap().get(4) != null, true);
		checkBool("visibleMapAbsentNull", s.getVisibleObjectsMap().get(999) == null, true);
		checkBool("allPlayersSameInstance", s.getAllPlayersMap() == s.getAllPlayersMap(), true);
		checkBool("allObjectsSameInstance", s.getAllObjectsMap() == s.getAllObjectsMap(), true);
		final L1Object obj = new L1Object();
		s.getAllObjectsMap().put(42, obj);
		checkBool("allValuesContainsPut", s.getAllValues().contains(obj), true);
		checkBool("allValuesCachedSameInstance", s.getAllValues() == s.getAllValues(), true);
		s.getAllObjectsMap().put(43, new L1Object());
		check("allValuesLiveViewSize", s.getAllValues().size(), 2);
		boolean unmodifiable = false;
		try {
			s.getAllValues().add(new L1Object());
		} catch (final UnsupportedOperationException e) {
			unmodifiable = true;
		}
		checkBool("allValuesUnmodifiable", unmodifiable, true);
		check("allPlayerValuesEmpty", s.getAllPlayerValues().size(), 0);
		checkBool("allPlayerValuesCached", s.getAllPlayerValues() == s.getAllPlayerValues(), true);
		s.getVisibleObjectsMap().get(4).put(42, obj);
		check("visibleMapPutVisible", s.getVisibleObjectsMap().get(4).size(), 1);

		final WorldRegistryState empty = new WorldRegistryState(Collections.<Integer>emptyList());
		check("emptyVisibleMapCount", empty.getVisibleObjectsMap().size(), 0);
		checkBool("independenceInstance", empty.getAllObjectsMap() != s.getAllObjectsMap(), true);

		if (failures > 0) {
			System.out.println("WorldRegistryStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("WorldRegistryStateTest PASS");
	}
}
