package com.lineage;

import java.sql.Timestamp;

import com.lineage.server.model.ItemUseState;

/** ItemUseStateTest 物品使用狀態邊界測試（無 DB/server，CI 直接執行）。 */
public class ItemUseStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual,
			final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected
					+ " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final ItemUseState s = new ItemUseState();
		check("initLightingFalse", s.isNowLighting() ? 1 : 0, 0);
		check("initMatchFalse", s.isMatch() ? 1 : 0, 0);
		check("initCharObjidMinus1", s.getCharObjid(), -1);
		check("initTimeNull", s.getTime() == null ? 1 : 0, 1);

		s.setNowLighting(true);
		check("lightingTrue", s.isNowLighting() ? 1 : 0, 1);
		s.setNowLighting(false);
		check("lightingFalse", s.isNowLighting() ? 1 : 0, 0);
		s.setMatch(true);
		check("matchTrue", s.isMatch() ? 1 : 0, 1);
		s.setCharObjid(12345);
		check("charObjidSet", s.getCharObjid(), 12345);
		s.setCharObjid(-1);
		check("charObjidBackMinus1", s.getCharObjid(), -1);

		final Timestamp time = new Timestamp(1700000000000L);
		s.setTime(time);
		check("timeIdentity", s.getTime() == time ? 1 : 0, 1);
		s.setTime(null);
		check("timeClearNull", s.getTime() == null ? 1 : 0, 1);

		final ItemUseState other = new ItemUseState();
		check("instanceCharIndependent", other.getCharObjid(), -1);
		check("instanceMatchIndependent", other.isMatch() ? 1 : 0, 0);

		if (failures > 0) {
			System.out.println("ItemUseStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ItemUseStateTest PASS");
	}
}
