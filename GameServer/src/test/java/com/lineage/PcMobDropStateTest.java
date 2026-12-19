package com.lineage;

import com.lineage.server.model.PcMobDropState;

/** PcMobDropState 怪物掉落查詢邊界測試（無 DB/server，CI 直接執行）。 */
public class PcMobDropStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	private static void check(final String name, final Object actual, final Object expected) {
		if (expected == null ? actual != null : !expected.equals(actual)) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcMobDropState s = new PcMobDropState();

		check("initIndex", s.getMobdropIndex(), 0);
		check("initMaxIndex", s.getDropMonsterMaxIndex(), 0);

		final String[] list = new String[25];
		for (int i = 0; i < list.length; i++) {
			list[i] = "item" + i;
		}
		s.setMobdropIndex(2);
		s.setMobDropList(list);
		// setMobDropList 頁碼歸 0 怪癖
		check("indexResetOnSetList", s.getMobdropIndex(), 0);
		// 25/10 整除 = 2
		check("pageSizeFloor", s.getMobDropPageSize(), 2);

		s.setMonsterDropData("orc", "100");
		s.setDropMonsterMaxIndex(2);
		check("maxIndex", s.getDropMonsterMaxIndex(), 2);

		final String[] page0 = s.mobDropPage();
		check("pageLength", page0.length, 12);
		check("pageName", page0[0], "orc");
		check("pageFirst", page0[1], "item0");
		check("pageLast", page0[10], "item9");
		check("pageHp", page0[11], "100");

		s.setMobdropIndex(1);
		final String[] page1 = s.mobDropPage();
		check("page1First", page1[1], "item10");
		check("page1Last", page1[10], "item19");

		// 清單參照不複製：外部改陣列內容直接反映
		list[10] = "changed";
		check("listReferenceShared", s.mobDropPage()[1], "changed");

		// 越界照舊拋 ArrayIndexOutOfBounds（第 2 頁需 item20..29，僅 25 筆）
		s.setMobdropIndex(2);
		boolean thrown = false;
		try {
			s.mobDropPage();
		} catch (final ArrayIndexOutOfBoundsException e) {
			thrown = true;
		}
		check("outOfRangeThrows", thrown ? 1 : 0, 1);

		final PcMobDropState other = new PcMobDropState();
		check("instanceIndependent", other.getMobdropIndex(), 0);

		if (failures > 0) {
			System.out.println("PcMobDropStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcMobDropStateTest PASS");
	}
}
