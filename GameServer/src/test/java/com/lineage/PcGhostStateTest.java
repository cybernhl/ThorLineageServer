package com.lineage;

import com.lineage.server.model.PcGhostState;

/** PcGhostState 鬼魂模式狀態邊界測試（無 DB/server，CI 直接執行）。 */
public class PcGhostStateTest {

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
		final PcGhostState g = new PcGhostState();

		check("initGhost", g.isGhost() ? 1 : 0, 0);
		check("initGhostTime", g.get_ghostTime(), -1);
		check("initCanTalk", g.isGhostCanTalk() ? 1 : 0, 1);
		check("initReserve", g.isReserveGhost() ? 1 : 0, 0);
		check("initSaveX", g.getGhostSaveLocX(), 0);
		check("initSaveY", g.getGhostSaveLocY(), 0);
		check("initSaveMap", g.getGhostSaveMapId(), 0);
		check("initSaveHeading", g.getGhostSaveHeading(), 0);

		// beginGhost 形狀：設狀態、存座標、canTalk、時間
		g.setGhost(true);
		g.saveLocation(32701, 32777, (short) 666, 5);
		g.setGhostCanTalk(false);
		g.set_ghostTime(300);
		check("ghostOn", g.isGhost() ? 1 : 0, 1);
		check("saveX", g.getGhostSaveLocX(), 32701);
		check("saveY", g.getGhostSaveLocY(), 32777);
		check("saveMap", g.getGhostSaveMapId(), 666);
		check("saveHeading", g.getGhostSaveHeading(), 5);
		check("canTalkOff", g.isGhostCanTalk() ? 1 : 0, 0);
		check("ghostTime", g.get_ghostTime(), 300);

		// makeReadyEndGhost / endGhost 形狀
		g.setReserveGhost(true);
		check("reserveOn", g.isReserveGhost() ? 1 : 0, 1);
		g.set_ghostTime(-1);
		g.setGhost(false);
		g.setGhostCanTalk(true);
		g.setReserveGhost(false);
		check("ghostOff", g.isGhost() ? 1 : 0, 0);
		check("ghostTimeReset", g.get_ghostTime(), -1);
		check("canTalkReset", g.isGhostCanTalk() ? 1 : 0, 1);
		check("reserveOff", g.isReserveGhost() ? 1 : 0, 0);
		// 保存座標不因 endGhost 清除（既有行為）
		check("saveXKept", g.getGhostSaveLocX(), 32701);

		if (failures > 0) {
			System.out.println("PcGhostStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcGhostStateTest PASS");
	}
}
