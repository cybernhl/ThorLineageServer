package com.lineage;

import com.lineage.server.model.NpcRandomMoveState;

/** NpcRandomMoveStateTest NPC 隨機移動邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcRandomMoveStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final NpcRandomMoveState s = new NpcRandomMoveState();

		check("initDistance", s.getRandomMoveDistance(), 0);
		check("initDirection", s.getRandomMoveDirection(), 0);
		s.setRandomMoveDistance(3);
		check("distance3", s.getRandomMoveDistance(), 3);
		s.decrementRandomMoveDistance();
		check("distanceDecrement2", s.getRandomMoveDistance(), 2);
		s.decrementRandomMoveDistance();
		s.decrementRandomMoveDistance();
		check("distanceDecrementToZero", s.getRandomMoveDistance(), 0);
		s.decrementRandomMoveDistance();
		check("distanceBelowZeroNoClamp", s.getRandomMoveDistance(), -1);
		s.setRandomMoveDirection(7);
		check("direction7", s.getRandomMoveDirection(), 7);
		s.setRandomMoveDirection(39);
		check("directionPauseRangeKept", s.getRandomMoveDirection(), 39);
		s.setRandomMoveDirection(-1);
		check("directionMinusOneKept", s.getRandomMoveDirection(), -1);
		s.setRandomMoveDistance(100);
		check("distanceNoUpperClamp", s.getRandomMoveDistance(), 100);

		final NpcRandomMoveState other = new NpcRandomMoveState();
		check("independenceDistance", other.getRandomMoveDistance(), 0);
		check("independenceDirection", other.getRandomMoveDirection(), 0);

		if (failures > 0) {
			System.out.println("NpcRandomMoveStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcRandomMoveStateTest PASS");
	}
}
