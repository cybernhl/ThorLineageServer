package com.lineage;

import com.lineage.server.datatables.NpcChatTable;
import com.lineage.server.datatables.storage.NpcChatStorage;

/**
 * NpcChatStorageInterfaceTest singleton 介面邊界測試：NpcChatTable 實作 NpcChatStorage、get 入口不變、NpcChatTimer 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class NpcChatStorageInterfaceTest {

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

	public static void main(final String[] args) throws Exception {
		check("implements", NpcChatStorage.class.isAssignableFrom(NpcChatTable.class) ? 1 : 0, 1);
		check("getReturn", NpcChatTable.class.getDeclaredMethod("get").getReturnType() == NpcChatTable.class ? 1 : 0, 1);
		check("load", NpcChatStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("appearance", NpcChatStorage.class.getDeclaredMethod("getTemplateAppearance", int.class).getReturnType() == com.lineage.server.templates.L1NpcChat.class ? 1 : 0, 1);
		check("dead", NpcChatStorage.class.getDeclaredMethod("getTemplateDead", int.class).getReturnType() == com.lineage.server.templates.L1NpcChat.class ? 1 : 0, 1);
		check("hide", NpcChatStorage.class.getDeclaredMethod("getTemplateHide", int.class).getReturnType() == com.lineage.server.templates.L1NpcChat.class ? 1 : 0, 1);
		check("gameTime", NpcChatStorage.class.getDeclaredMethod("getTemplateGameTime", int.class).getReturnType() == com.lineage.server.templates.L1NpcChat.class ? 1 : 0, 1);
		check("all", NpcChatStorage.class.getDeclaredMethod("all").getReturnType() == java.util.Collection.class ? 1 : 0, 1);
		check("allGameTime", NpcChatStorage.class.getDeclaredMethod("getAllGameTime").getReturnType() == com.lineage.server.templates.L1NpcChat[].class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("NpcChatStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("NpcChatStorageInterfaceTest PASS");
	}
}
