package com.lineage;

import com.lineage.server.datatables.MapsTable;
import com.lineage.server.datatables.storage.MapsStorage;

/**
 * MapsStorageInterfaceTest singleton 介面邊界測試：MapsTable 實作 MapsStorage、get 入口不變、Clan_Teleprot 首切（GameServer load 未切）（無 DB/server，CI 直接執行）。
 */
public class MapsStorageInterfaceTest {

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
		check("implements", MapsStorage.class.isAssignableFrom(MapsTable.class) ? 1 : 0, 1);
		check("getReturn", MapsTable.class.getDeclaredMethod("get").getReturnType() == MapsTable.class ? 1 : 0, 1);
		check("load", MapsStorage.class.getDeclaredMethod("load").getReturnType() == void.class ? 1 : 0, 1);
		check("getMaps", MapsStorage.class.getDeclaredMethod("getMaps").getReturnType() == java.util.Map.class ? 1 : 0, 1);
		check("getMapName", MapsStorage.class.getDeclaredMethod("getMapName", int.class).getReturnType() == String.class ? 1 : 0, 1);
		check("getStartX", MapsStorage.class.getDeclaredMethod("getStartX", int.class).getReturnType() == int.class ? 1 : 0, 1);
		check("getEndX", MapsStorage.class.getDeclaredMethod("getEndX", int.class).getReturnType() == int.class ? 1 : 0, 1);
		check("getStartY", MapsStorage.class.getDeclaredMethod("getStartY", int.class).getReturnType() == int.class ? 1 : 0, 1);
		check("getEndY", MapsStorage.class.getDeclaredMethod("getEndY", int.class).getReturnType() == int.class ? 1 : 0, 1);
		check("getMonsterAmount", MapsStorage.class.getDeclaredMethod("getMonsterAmount", int.class).getReturnType() == double.class ? 1 : 0, 1);
		check("getDropRate", MapsStorage.class.getDeclaredMethod("getDropRate", int.class).getReturnType() == double.class ? 1 : 0, 1);
		check("isUnderwater", MapsStorage.class.getDeclaredMethod("isUnderwater", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("isMarkable", MapsStorage.class.getDeclaredMethod("isMarkable", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("isTeleportable", MapsStorage.class.getDeclaredMethod("isTeleportable", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("isEscapable", MapsStorage.class.getDeclaredMethod("isEscapable", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("isUseResurrection", MapsStorage.class.getDeclaredMethod("isUseResurrection", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("isUsePainwand", MapsStorage.class.getDeclaredMethod("isUsePainwand", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("isEnabledDeathPenalty", MapsStorage.class.getDeclaredMethod("isEnabledDeathPenalty", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("isTakePets", MapsStorage.class.getDeclaredMethod("isTakePets", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("isRecallPets", MapsStorage.class.getDeclaredMethod("isRecallPets", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("isUsableItem", MapsStorage.class.getDeclaredMethod("isUsableItem", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("isUsableSkill", MapsStorage.class.getDeclaredMethod("isUsableSkill", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("isBot", MapsStorage.class.getDeclaredMethod("isBot", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("isBotItem", MapsStorage.class.getDeclaredMethod("isBotItem", int.class).getReturnType() == boolean.class ? 1 : 0, 1);
		check("getTemplate", MapsStorage.class.getDeclaredMethod("getTemplate", int.class).getReturnType() == com.lineage.server.templates.MapData.class ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("MapsStorageInterfaceTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("MapsStorageInterfaceTest PASS");
	}
}
