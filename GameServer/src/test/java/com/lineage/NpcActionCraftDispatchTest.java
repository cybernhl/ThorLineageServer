package com.lineage;

import com.lineage.server.clientpackets.NpcActionCraftDispatch;

/**
 * NpcActionCraftDispatchTest craft 前置分派判斷邊界測試
 * （無 DB/server，CI 直接執行）：request/confirm/cancel
 * craft 字串大小寫不敏感、互不重疊、null 拋 NPE 原行為。
 */
public class NpcActionCraftDispatchTest {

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
		check("request", NpcActionCraftDispatch.isRequestCraft("request craft") ? 1 : 0, 1);
		check("requestCase", NpcActionCraftDispatch.isRequestCraft("Request Craft") ? 1 : 0, 1);
		check("confirm", NpcActionCraftDispatch.isConfirmCraft("confirm craft") ? 1 : 0, 1);
		check("cancel", NpcActionCraftDispatch.isCancelCraft("cancel craft") ? 1 : 0, 1);
		check("requestNotConfirm", NpcActionCraftDispatch.isConfirmCraft("request craft") ? 1 : 0, 0);
		check("confirmNotCancel", NpcActionCraftDispatch.isCancelCraft("confirm craft") ? 1 : 0, 0);
		check("buyNo", NpcActionCraftDispatch.isRequestCraft("buy") ? 1 : 0, 0);
		check("emptyNo", NpcActionCraftDispatch.isCancelCraft("") ? 1 : 0, 0);
		boolean npe = false;
		try {
			NpcActionCraftDispatch.isRequestCraft(null);
		} catch (final NullPointerException e) {
			npe = true;
		}
		check("nullNpe", npe ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcActionCraftDispatchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcActionCraftDispatchTest PASS");
	}
}
