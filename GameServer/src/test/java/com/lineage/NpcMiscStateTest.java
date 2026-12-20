package com.lineage;

import com.lineage.server.model.NpcMiscState;

/** NpcMiscStateTest NPC 雜項邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcMiscStateTest {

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
		final NpcMiscState s = new NpcMiscState();
		check("initFirstFound", s.isFirstFound() ? 1 : 0, 1);
		check("initShopObjId", s.getShopObjId(), -1);
		check("initMpr", s.isMprRunning() ? 1 : 0, 0);
		check("initRest", s.isRest() ? 1 : 0, 0);
		check("initResurrect", s.isResurrect() ? 1 : 0, 0);
		check("initMobGroupInfoNull", s.getMobGroupInfo() == null ? 1 : 0, 1);
		check("initMobGroupId", s.getMobGroupId(), 0);
		check("initDropitems", s.isDropitems() ? 1 : 0, 0);
		check("initForDropitems", s.isForDropitems() ? 1 : 0, 0);
		check("initBowActId", s.getBowActId(), -1);
		check("initRanged", s.getRanged(), -1);
		check("initRemoveArmor", s.isRemoveArmor() ? 1 : 0, 0);
		check("initDeadTimer", s.getDeadTimerTemp(), -1);
		check("initStopTime", s.getStopTime(), -1);
		s.addGlanceError();
		s.addGlanceError();
		check("glanceGetClearsTo0", s.getGlanceError(), 0);
		check("glanceSecondGet0", s.getGlanceError(), 0);
		check("drain10", s.drainMana(10, 100), 10);
		check("drainCapByMp", s.drainMana(100, 5), 5);
		check("drainCap40", s.drainMana(100, 100), 25);
		check("drainAfter40", s.drainMana(10, 100), 0);
		s.setFirstFound(false);
		check("firstFoundFalse", s.isFirstFound() ? 1 : 0, 0);
		s.setShopObjId(42);
		check("shopObjId42", s.getShopObjId(), 42);
		s.setBowActId(7);
		check("bowActId7", s.getBowActId(), 7);
		s.setRanged(3);
		check("ranged3", s.getRanged(), 3);
		s.setDeadTimerTemp(9);
		check("deadTimer9", s.getDeadTimerTemp(), 9);
		s.setStopTime(8);
		check("stopTime8", s.getStopTime(), 8);
		final NpcMiscState other = new NpcMiscState();
		check("independenceFirstFound", other.isFirstFound() ? 1 : 0, 1);
		check("independenceShop", other.getShopObjId(), -1);
		if (failures > 0) {
			System.out.println("NpcMiscStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcMiscStateTest PASS");
	}
}
