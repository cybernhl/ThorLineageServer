package com.lineage;

import com.lineage.server.model.PcAdvenStatsState;

/** PcAdvenStatsState 暫時能力/成長計數邊界測試（無 DB/server，CI 直接執行）。 */
public class PcAdvenStatsStateTest {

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
		final PcAdvenStatsState s = new PcAdvenStatsState();

		check("initAdvenHp", s.getAdvenHp(), 0);
		check("initAdvenMp", s.getAdvenMp(), 0);
		check("initHighLevel", s.getHighLevel(), 0);
		check("initBonus", s.getBonusStats(), 0);
		check("initElixir", s.getElixirStats(), 0);

		s.setAdvenHp(100);
		s.setAdvenMp(50);
		s.setHighLevel(80);
		s.setBonusStats(30);
		s.setElixirStats(10);
		check("advenHp", s.getAdvenHp(), 100);
		check("advenMp", s.getAdvenMp(), 50);
		check("highLevel", s.getHighLevel(), 80);
		check("bonus", s.getBonusStats(), 30);
		check("elixir", s.getElixirStats(), 10);

		// 原值存取無夾取：highLevel 可被 set 更小（只升不降在呼叫端）
		s.setHighLevel(1);
		check("highLevelLowerRaw", s.getHighLevel(), 1);
		s.setAdvenHp(-5);
		check("advenHpNegative", s.getAdvenHp(), -5);
		check("advenMpIndependent", s.getAdvenMp(), 50);
		s.setBonusStats(0);
		check("bonusReset", s.getBonusStats(), 0);
		check("elixirIndependent", s.getElixirStats(), 10);

		if (failures > 0) {
			System.out.println("PcAdvenStatsStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcAdvenStatsStateTest PASS");
	}
}
