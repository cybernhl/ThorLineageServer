package com.lineage;

import com.lineage.server.clientpackets.NpcActionHtmlTail;

/**
 * NpcActionHtmlTailTest 收尾 html 判斷邊界測試
 * （無 DB/server，CI 直接執行）：colos2 大小寫
 * 不敏感、null 不送、空字串仍送（原行為）。
 */
public class NpcActionHtmlTailTest {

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
		check("colos2", NpcActionHtmlTail.isColos2("colos2") ? 1 : 0, 1);
		check("colos2Case", NpcActionHtmlTail.isColos2("COLOS2") ? 1 : 0, 1);
		check("colos3No", NpcActionHtmlTail.isColos2("colos3") ? 1 : 0, 0);
		check("colos2Null", NpcActionHtmlTail.isColos2(null) ? 1 : 0, 0);
		check("sendHtml", NpcActionHtmlTail.shouldSendHtml("agpay") ? 1 : 0, 1);
		check("sendEmpty", NpcActionHtmlTail.shouldSendHtml("") ? 1 : 0, 1);
		check("sendNull", NpcActionHtmlTail.shouldSendHtml(null) ? 1 : 0, 0);
		if (failures > 0) {
			System.out.println("NpcActionHtmlTailTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionHtmlTailTest PASS");
	}
}
