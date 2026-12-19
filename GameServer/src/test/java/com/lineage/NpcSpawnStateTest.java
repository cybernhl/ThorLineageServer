package com.lineage;

import com.lineage.server.model.NpcSpawnState;

/** NpcSpawnStateTest NPC 出生邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcSpawnStateTest {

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
		final NpcSpawnState s = new NpcSpawnState();

		checkBool("initSpawnNull", s.getSpawn() == null, true);
		check("initSpawnNumber", s.getSpawnNumber(), 0);
		checkBool("initReSpawn", s.isReSpawn(), false);
		check("initSpawnTime", s.getSpawnTime(), 0);
		checkBool("initIsSpawnTime", s.isSpawnTime(), false);
		s.setSpawn(null);
		checkBool("setSpawnNullOk", s.getSpawn() == null, true);
		s.setSpawnNumber(42);
		check("spawnNumber42", s.getSpawnNumber(), 42);
		s.setSpawnNumber(-1);
		check("spawnNumberNegative", s.getSpawnNumber(), -1);
		s.setReSpawn(true);
		checkBool("reSpawnTrue", s.isReSpawn(), true);
		s.setSpawnTime(300);
		check("spawnTime300", s.getSpawnTime(), 300);
		checkBool("isSpawnTimeAfterSet", s.isSpawnTime(), true);
		s.setSpawnTime(0);
		check("spawnTimeZero", s.getSpawnTime(), 0);
		checkBool("isSpawnTimeStaysTrueAtZero", s.isSpawnTime(), true);

		final NpcSpawnState other = new NpcSpawnState();
		checkBool("independenceIsSpawnTime", other.isSpawnTime(), false);
		check("independenceSpawnNumber", other.getSpawnNumber(), 0);


		if (failures > 0) {
			System.out.println("NpcSpawnStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcSpawnStateTest PASS");
	}
}
