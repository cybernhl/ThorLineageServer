package com.lineage;

import com.lineage.server.model.PcTeleportState;

/** PcTeleportState 傳送目的地邊界測試（無 DB/server，CI 直接執行）。 */
public class PcTeleportStateTest {

	private static int failures = 0;

	private static void check(final String name, final int actual, final int expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcTeleportState t = new PcTeleportState();

		check("initX", t.getTeleportX(), 0);
		check("initY", t.getTeleportY(), 0);
		check("initMapId", t.getTeleportMapId(), 0);
		check("initHeading", t.getTeleportHeading(), 0);

		t.setTeleportX(32701);
		t.setTeleportY(32777);
		t.setTeleportMapId((short) 666);
		t.setTeleportHeading(5);
		check("setX", t.getTeleportX(), 32701);
		check("setY", t.getTeleportY(), 32777);
		check("setMapId", t.getTeleportMapId(), 666);
		check("setHeading", t.getTeleportHeading(), 5);

		// 原值存取無夾取：負值/大面向照存，四欄獨立
		t.setTeleportX(-1);
		t.setTeleportHeading(99);
		check("negativeX", t.getTeleportX(), -1);
		check("headingNoClamp", t.getTeleportHeading(), 99);
		check("yUnchanged", t.getTeleportY(), 32777);
		check("mapUnchanged", t.getTeleportMapId(), 666);

		if (failures > 0) {
			System.out.println("PcTeleportStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcTeleportStateTest PASS");
	}
}
