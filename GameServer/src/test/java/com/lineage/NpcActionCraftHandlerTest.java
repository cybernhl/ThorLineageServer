package com.lineage;

import com.lineage.server.clientpackets.NpcActionContext;
import com.lineage.server.clientpackets.NpcActionCraftHandler;

/** NpcActionCraftHandlerTest 製作尾段邊界測試（無 DB/server，CI 直接執行）。 */
public class NpcActionCraftHandlerTest {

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
		check("capacity180exact",
				NpcActionCraftHandler.isCapacityExceeded(180, 0), false);
		check("capacity179plus1",
				NpcActionCraftHandler.isCapacityExceeded(179, 1), false);
		check("capacity179plus2",
				NpcActionCraftHandler.isCapacityExceeded(179, 2), true);
		check("capacity0plus181",
				NpcActionCraftHandler.isCapacityExceeded(0, 181), true);
		check("capacityNegativeCreate",
				NpcActionCraftHandler.isCapacityExceeded(0, -1), false);

		check("weightExact",
				NpcActionCraftHandler.isWeightExceeded(100, 90, 10), false);
		check("weightOver",
				NpcActionCraftHandler.isWeightExceeded(100, 90, 11), true);
		check("weightAlreadyOver",
				NpcActionCraftHandler.isWeightExceeded(100, 101, 0), true);
		check("weightFractionalMax",
				NpcActionCraftHandler.isWeightExceeded(100.5, 90, 10),
				false);
		check("weightFractionalOver",
				NpcActionCraftHandler.isWeightExceeded(100.5, 90, 11),
				true);

		// 無製作設定：不碰 pc/obj，落回 htmlid 收尾（回 false）。
		final NpcActionContext ctx = new NpcActionContext();
		check("noCraftNoop",
				NpcActionCraftHandler.handle(null, null, 0, ctx), false);

		// createitem 有值但 materials null：原行為 NPE（外層 catch 吞掉）。
		ctx.createitem = new int[] { 1 };
		boolean npe = false;
		try {
			NpcActionCraftHandler.handle(null, null, 0, ctx);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("nullMaterialsNpe", npe, true);

		if (failures > 0) {
			System.out
					.println("NpcActionCraftHandlerTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionCraftHandlerTest PASS");
	}
}
