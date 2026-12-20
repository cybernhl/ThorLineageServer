package com.lineage;

import java.util.TimerTask;

import com.lineage.server.datatables.CustomAttachStatTable;
import com.lineage.server.model.ItemTimerRefState;
import com.lineage.server.model.Instance.L1PcInstance;

/** ItemTimerRefStateTest 物品計時/鑲嵌參照邊界測試（無 DB/server，CI 直接執行）。 */
public class ItemTimerRefStateTest {

	private static int failures = 0;

	private static void check(final String name, final boolean actual,
			final boolean expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected
					+ " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final ItemTimerRefState s = new ItemTimerRefState();
		check("initRunningFalse", s.isRunning(), false);
		check("initTimerNull", s.getTimer() == null, true);
		check("initPcNull", s.getPc() == null, true);
		check("initAttachStatNull", s.getAttachStat() == null, true);

		final TimerTask timer = new TimerTask() {
			@Override
			public void run() {
			}
		};
		s.setTimer(timer);
		s.setRunning(true);
		check("timerIdentity", s.getTimer() == timer, true);
		check("runningTrue", s.isRunning(), true);
		// 旗標與 timer 互不連動（呼叫端成對維護）
		s.setRunning(false);
		check("timerKeptWhenFlagOff", s.getTimer() == timer, true);
		s.setTimer(null);
		check("timerClearNull", s.getTimer() == null, true);

		final L1PcInstance pc = new L1PcInstance(null);
		s.setPc(pc);
		check("pcIdentity", s.getPc() == pc, true);
		s.setPc(null);
		check("pcClearNull", s.getPc() == null, true);

		final CustomAttachStatTable.CustomAttachStat stat =
				new CustomAttachStatTable.CustomAttachStat(1, "test", 1, 0, 0,
						0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
		s.setAttachStat(stat);
		check("attachStatIdentity", s.getAttachStat() == stat, true);
		s.setAttachStat(null);
		check("attachStatClearNull", s.getAttachStat() == null, true);

		final ItemTimerRefState other = new ItemTimerRefState();
		check("instanceRunningIndependent", other.isRunning(), false);
		check("instanceTimerIndependent", other.getTimer() == null, true);

		if (failures > 0) {
			System.out.println("ItemTimerRefStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("ItemTimerRefStateTest PASS");
	}
}
