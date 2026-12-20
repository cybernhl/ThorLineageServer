package com.lineage;

import com.lineage.server.clientpackets.NpcActionContext;

/** NpcActionContextTest NPC 對話 context 邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcActionContextTest {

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
		final NpcActionContext ctx = new NpcActionContext();
		check("initMaterialsNull", ctx.materials == null ? 1 : 0, 1);
		check("initCountsNull", ctx.counts == null ? 1 : 0, 1);
		check("initCreateitemNull", ctx.createitem == null ? 1 : 0, 1);
		check("initCreatecountNull", ctx.createcount == null ? 1 : 0, 1);
		check("initHtmlidNull", ctx.htmlid == null ? 1 : 0, 1);
		check("initSuccessNull", ctx.successHtmlid == null ? 1 : 0, 1);
		check("initFailureNull", ctx.failureHtmlid == null ? 1 : 0, 1);
		check("initHtmldataNull", ctx.htmldata == null ? 1 : 0, 1);
		final int[] mats = new int[] { 1, 2 };
		ctx.materials = mats;
		check("materialsSameRef", ctx.materials == mats ? 1 : 0, 1);
		ctx.htmlid = "colos2";
		check("htmlidSet", "colos2".equals(ctx.htmlid) ? 1 : 0, 1);
		ctx.htmlid = null;
		check("htmlidBackNull", ctx.htmlid == null ? 1 : 0, 1);
		ctx.successHtmlid = "ok";
		ctx.failureHtmlid = "ng";
		ctx.htmldata = new String[] { "a" };
		check("successSet", "ok".equals(ctx.successHtmlid) ? 1 : 0, 1);
		check("failureSet", "ng".equals(ctx.failureHtmlid) ? 1 : 0, 1);
		check("htmldataLen", ctx.htmldata.length, 1);
		final NpcActionContext other = new NpcActionContext();
		check("independenceHtmlid", other.htmlid == null ? 1 : 0, 1);
		check("independenceMaterials", other.materials == null ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionContextTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionContextTest PASS");
	}
}
