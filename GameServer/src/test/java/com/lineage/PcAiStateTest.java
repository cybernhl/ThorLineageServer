package com.lineage;

import com.lineage.server.model.PcAiState;

/** PcAiStateTest PC AI 狀態邊界測試（無 DB/server，CI 直接執行）。 */
public class PcAiStateTest {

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
		final PcAiState s = new PcAiState();

		check("initMove", s.getMove(), 0);
		checkBool("initAiRunning", s.isAiRunning(), false);
		checkBool("initActived", s.isActived(), false);
		checkBool("initPathfinding", s.isPathfinding(), false);
		check("initRandomMoveDirection", s.getrandomMoveDirection(), 0);

		s.incMove();
		s.incMove();
		check("incMove", s.getMove(), 2);
		s.setMove(50);
		check("moveThresholdValue", s.getMove(), 50);
		s.setMove(0);
		check("moveReset", s.getMove(), 0);

		s.setAiRunning(true);
		checkBool("aiRunningSet", s.isAiRunning(), true);
		s.setActived(true);
		checkBool("activedSet", s.isActived(), true);
		s.setPathfinding(true);
		checkBool("pathfindingSet", s.isPathfinding(), true);
		s.setrandomMoveDirection(7);
		check("randomMoveDirection7", s.getrandomMoveDirection(), 7);
		s.setrandomMoveDirection(8);
		check("randomMoveDirection8Raw", s.getrandomMoveDirection(), 8);
		s.setrandomMoveDirection(-1);
		check("randomMoveDirectionNegativeRaw", s.getrandomMoveDirection(), -1);

		checkBool("aiRunningIndependent", s.isAiRunning(), true);
		check("moveIndependent", s.getMove(), 0);

		final PcAiState other = new PcAiState();
		checkBool("instanceIndependent", other.isActived(), false);
		check("instanceMoveIndependent", other.getMove(), 0);


		if (failures > 0) {
			System.out.println("PcAiStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcAiStateTest PASS");
	}
}
