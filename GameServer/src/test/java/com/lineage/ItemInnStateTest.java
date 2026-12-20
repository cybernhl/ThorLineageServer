package com.lineage;

import java.sql.Timestamp;

import com.lineage.server.model.ItemInnState;

/** ItemInnStateTest 物品旅館資料邊界測試（無 DB/server，CI 直接執行）。 */
public class ItemInnStateTest {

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
		final ItemInnState s = new ItemInnState();
		check("initKeyId", s.getKeyId(), 0);
		check("initInnNpcId", s.getInnNpcId(), 0);
		check("initDueTimeNull", s.getDueTime() == null ? 1 : 0, 1);
		check("initHallFalse", s.isHall() ? 1 : 0, 0);

		s.setKeyId(123);
		check("keyIdSet", s.getKeyId(), 123);
		s.setKeyId(-1);
		check("keyIdNegativeRaw", s.getKeyId(), -1);
		s.setInnNpcId(70534);
		check("innNpcIdSet", s.getInnNpcId(), 70534);
		s.setHall(true);
		check("hallTrue", s.isHall() ? 1 : 0, 1);
		s.setHall(false);
		check("hallFalse", s.isHall() ? 1 : 0, 0);

		final Timestamp due = new Timestamp(1700000000000L);
		s.setDueTime(due);
		check("dueTimeIdentity", s.getDueTime() == due ? 1 : 0, 1);
		s.setDueTime(null);
		check("dueTimeClearNull", s.getDueTime() == null ? 1 : 0, 1);

		final ItemInnState other = new ItemInnState();
		check("instanceKeyIndependent", other.getKeyId(), 0);
		check("instanceHallIndependent", other.isHall() ? 1 : 0, 0);

		if (failures > 0) {
			System.out.println("ItemInnStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ItemInnStateTest PASS");
	}
}
