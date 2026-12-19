package com.lineage;

import com.lineage.server.model.PcCharResetState;

/** PcCharResetState 人物重設/控制選單邊界測試（無 DB/server，CI 直接執行）。 */
public class PcCharResetStateTest {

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
		final PcCharResetState s = new PcCharResetState();

		checkBool("initInCharReset", s.isInCharReset(), false);
		check("initTempLevel", s.getTempLevel(), 1);
		check("initTempMaxLevel", s.getTempMaxLevel(), 1);
		checkBool("initSummonMonster", s.isSummonMonster(), false);
		checkBool("initShapeChange", s.isShapeChange(), false);

		s.setInCharReset(true);
		checkBool("inCharResetSet", s.isInCharReset(), true);
		s.setInCharReset(false);
		checkBool("inCharResetClear", s.isInCharReset(), false);

		s.setTempLevel(50);
		check("tempLevelSet", s.getTempLevel(), 50);
		s.setTempLevel(0);
		check("tempLevelZeroNoClamp", s.getTempLevel(), 0);
		s.setTempLevel(-5);
		check("tempLevelNegativeNoClamp", s.getTempLevel(), -5);

		s.setTempMaxLevel(80);
		check("tempMaxLevelSet", s.getTempMaxLevel(), 80);
		s.setTempMaxLevel(-1);
		check("tempMaxBelowMinNoCheck", s.getTempMaxLevel(), -1);

		s.setSummonMonster(true);
		checkBool("summonMonsterSet", s.isSummonMonster(), true);
		s.setShapeChange(true);
		checkBool("shapeChangeSet", s.isShapeChange(), true);
		checkBool("summonIndependent", s.isSummonMonster(), true);

		final PcCharResetState other = new PcCharResetState();
		check("instanceIndependent", other.getTempLevel(), 1);
		checkBool("instanceFlagIndependent", other.isShapeChange(), false);


		if (failures > 0) {
			System.out.println("PcCharResetStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcCharResetStateTest PASS");
	}
}
