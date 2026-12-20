package com.lineage;

import java.lang.reflect.Method;

import com.lineage.server.clientpackets.C_LoginToServer;
import com.lineage.server.command.executor.L1SpawnCmd;
import com.lineage.server.command.executor.L1SpawnPetCmd;
import com.lineage.server.model.PcPacketOutlet;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * PcPacketOutletHelperSwitchTest 參照端小群切換邊界測試
 * （無 DB/server，CI 直接執行）：crown 與兩 sendErrorMessage
 * 首參數已切 PcPacketOutlet，呼叫端 L1PcInstance 行為等價。
 * showAnnouncements/cheatTalk 為 public 未切（外部介面）。
 */
public class PcPacketOutletHelperSwitchTest {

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
		final Method crown = C_LoginToServer.class.getDeclaredMethod(
				"crown", PcPacketOutlet.class);
		check("crownParam", crown.getParameterTypes()[0] == PcPacketOutlet.class ? 1 : 0, 1);
		final Method spawnErr = L1SpawnCmd.class.getDeclaredMethod(
				"sendErrorMessage", PcPacketOutlet.class, String.class);
		check("spawnErrParam", spawnErr.getParameterTypes()[0] == PcPacketOutlet.class ? 1 : 0, 1);
		final Method spawnPetErr = L1SpawnPetCmd.class.getDeclaredMethod(
				"sendErrorMessage", PcPacketOutlet.class, String.class);
		check("spawnPetErrParam", spawnPetErr.getParameterTypes()[0] == PcPacketOutlet.class ? 1 : 0, 1);
		check("pcImplementsOutlet",
				PcPacketOutlet.class.isAssignableFrom(L1PcInstance.class) ? 1 : 0, 1);
		boolean oldGone = false;
		try {
			C_LoginToServer.class.getDeclaredMethod("crown",
					L1PcInstance.class);
		} catch (final NoSuchMethodException e) {
			oldGone = true;
		}
		check("oldSignatureGone", oldGone ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("PcPacketOutletHelperSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcPacketOutletHelperSwitchTest PASS");
	}
}
