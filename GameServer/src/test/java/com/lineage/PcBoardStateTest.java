package com.lineage;

import com.lineage.server.model.PcBoardState;

/** PcBoardState 留言版暫存邊界測試（無 DB/server，CI 直接執行）。 */
public class PcBoardStateTest {

	private static int failures = 0;

	private static void check(final String name, final Object actual, final Object expected) {
		if (expected == null ? actual != null : !expected.equals(actual)) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcBoardState s = new PcBoardState();

		check("initTitle", s.get_board_title(), null);
		check("initContent", s.get_board_content(), null);

		s.set_board_title("title");
		s.set_board_content("content");
		check("title", s.get_board_title(), "title");
		check("content", s.get_board_content(), "content");

		// 兩欄獨立、空字串照收
		s.set_board_title("");
		check("emptyTitleRaw", s.get_board_title(), "");
		check("contentIndependent", s.get_board_content(), "content");

		// set null 照收（清理路徑）
		s.set_board_title(null);
		s.set_board_content(null);
		check("titleNullRaw", s.get_board_title(), null);
		check("contentNullRaw", s.get_board_content(), null);

		final PcBoardState other = new PcBoardState();
		other.set_board_title("other");
		check("instanceIndependent", s.get_board_title(), null);

		if (failures > 0) {
			System.out.println("PcBoardStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcBoardStateTest PASS");
	}
}
