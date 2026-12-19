package com.lineage;

import java.util.Random;

import com.lineage.server.model.PcFafurionState;

/** PcFafurionState 法利昂治癒守護邊界測試（無 DB/server，CI 直接執行）。 */
public class PcFafurionStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	/** 依序回傳預設擲骰值並記錄 bound 的 Random。 */
	private static final class StubRandom extends Random {
		private static final long serialVersionUID = 1L;
		private final int[] values;
		private int pos = 0;
		private int calls = 0;
		private int lastBound = -1;

		StubRandom(final int... values) {
			this.values = values;
		}

		@Override
		public int nextInt(final int bound) {
			calls++;
			lastBound = bound;
			return values[pos++];
		}
	}

	public static void main(final String[] args) {
		final PcFafurionState s = new PcFafurionState();
		final int[] triggered = {0};
		final Runnable onTrigger = () -> triggered[0]++;

		check("initRate", s.get_elitePlateMail_Fafurion(), 0);
		check("initHpMin", s.get_fafurion_hpmin(), 0);
		check("initHpMax", s.get_fafurion_hpmax(), 0);

		// rate=0 不擲骰、不觸發
		final StubRandom r0 = new StubRandom();
		check("rateZeroNoHeal", s.rollHeal(r0, onTrigger), 0);
		check("rateZeroNoRoll", r0.calls, 0);
		check("rateZeroNoTrigger", triggered[0], 0);

		s.set_elitePlateMail_Fafurion(40, 72, 86);
		check("rate", s.get_elitePlateMail_Fafurion(), 40);
		check("hpMin", s.get_fafurion_hpmin(), 72);
		check("hpMax", s.get_fafurion_hpmax(), 86);

		// 擲 41 > 40 不觸發
		final StubRandom r1 = new StubRandom(41);
		check("rollAboveRateNoHeal", s.rollHeal(r1, onTrigger), 0);
		check("rollAboveRateNoTrigger", triggered[0], 0);

		// 擲 40 == rate 觸發（<= 含等號）；回復擲 0 -> min 72，bound=15
		final StubRandom r2 = new StubRandom(40, 0);
		check("rollEqualRateHealsMin", s.rollHeal(r2, onTrigger), 72);
		check("triggeredOnce", triggered[0], 1);
		check("healBound", r2.lastBound, 15);

		// 擲 0 觸發；回復擲 14 -> max 86
		final StubRandom r3 = new StubRandom(0, 14);
		check("rollZeroHealsMax", s.rollHeal(r3, onTrigger), 86);
		check("triggeredTwice", triggered[0], 2);

		// 負 rate 不擲骰
		s.set_elitePlateMail_Fafurion(-1, 72, 86);
		final StubRandom r4 = new StubRandom();
		check("negativeRateNoHeal", s.rollHeal(r4, onTrigger), 0);
		check("negativeRateNoRoll", r4.calls, 0);

		final PcFafurionState other = new PcFafurionState();
		check("instanceIndependent", other.get_elitePlateMail_Fafurion(), 0);

		if (failures > 0) {
			System.out.println("PcFafurionStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcFafurionStateTest PASS");
	}
}
