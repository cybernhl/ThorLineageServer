package com.lineage;

import com.lineage.server.clientpackets.NpcActionDimensionDoor;

/** NpcActionDimensionDoorTest 次元之門參數表特徵測試（無 DB/server，CI 直接執行）。 */
public class NpcActionDimensionDoorTest {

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

	private static void checkDoor(final int npcId, final int protectionId,
			final int sealId, final int locX, final int locY,
			final int mapId) {
		final int[] p = NpcActionDimensionDoor.doorParams(npcId);
		check(npcId + "len", p.length, 5);
		check(npcId + "protection", p[0], protectionId);
		check(npcId + "seal", p[1], sealId);
		check(npcId + "locX", p[2], locX);
		check(npcId + "locY", p[3], locY);
		check(npcId + "mapId", p[4], mapId);
	}

	public static void main(final String[] args) {
		checkDoor(80059, 40909, 40913, 32773, 32835, 607);
		checkDoor(80060, 40912, 40916, 32757, 32842, 606);
		checkDoor(80061, 40910, 40914, 32830, 32822, 604);
		checkDoor(80062, 40911, 40915, 32835, 32822, 605);
		checkDoor(80058, 0, 0, 0, 0, 0);
		checkDoor(0, 0, 0, 0, 0, 0);

		final int[] a = NpcActionDimensionDoor.doorParams(80059);
		a[0] = -1;
		check("paramsFreshArray",
				NpcActionDimensionDoor.doorParams(80059)[0], 40909);

		if (failures > 0) {
			System.out.println(
					"NpcActionDimensionDoorTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionDimensionDoorTest PASS");
	}
}
