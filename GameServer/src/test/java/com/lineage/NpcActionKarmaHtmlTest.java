package com.lineage;

import com.lineage.server.clientpackets.NpcActionKarmaHtml;

/** NpcActionKarmaHtmlTest karma htmlid 邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcActionKarmaHtmlTest {

	private static int failures = 0;

	private static void check(final String name, final String actual,
			final String expected) {
		if (!expected.equals(actual)) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected
					+ " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		check("zero", NpcActionKarmaHtml.karmaLevelToHtmlId(0), "");
		check("pos1", NpcActionKarmaHtml.karmaLevelToHtmlId(1), "vbk1");
		check("pos2", NpcActionKarmaHtml.karmaLevelToHtmlId(2), "vbk2");
		check("pos7", NpcActionKarmaHtml.karmaLevelToHtmlId(7), "vbk7");
		check("pos8Out", NpcActionKarmaHtml.karmaLevelToHtmlId(8), "");
		check("neg1", NpcActionKarmaHtml.karmaLevelToHtmlId(-1), "vyk1");
		check("neg2", NpcActionKarmaHtml.karmaLevelToHtmlId(-2), "vyk2");
		check("neg7", NpcActionKarmaHtml.karmaLevelToHtmlId(-7), "vyk7");
		check("neg8Out", NpcActionKarmaHtml.karmaLevelToHtmlId(-8), "");
		check("maxOut", NpcActionKarmaHtml
				.karmaLevelToHtmlId(Integer.MAX_VALUE), "");
		check("minOut", NpcActionKarmaHtml
				.karmaLevelToHtmlId(Integer.MIN_VALUE), "");

		if (failures > 0) {
			System.out.println("NpcActionKarmaHtmlTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionKarmaHtmlTest PASS");
	}
}
