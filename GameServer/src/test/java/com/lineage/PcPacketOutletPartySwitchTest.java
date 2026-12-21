package com.lineage;

import java.lang.reflect.Method;

import com.lineage.server.model.L1ChatParty;
import com.lineage.server.model.L1Party;
import com.lineage.server.model.PcPacketOutlet;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * PcPacketOutletPartySwitchTest 參照端小群切換邊界測試
 * （無 DB/server，CI 直接執行）：L1Party/L1ChatParty
 * sendLeftMessage 首參數已切 PcPacketOutlet（只用
 * sendPackets），left 仍 L1PcInstance（getName）；
 * 呼叫端行為等價、舊簽名已移除。
 */
public class PcPacketOutletPartySwitchTest {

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
		final Method party = L1Party.class.getDeclaredMethod(
				"sendLeftMessage", PcPacketOutlet.class,
				L1PcInstance.class);
		check("partyParam",
				party.getParameterTypes()[0] == PcPacketOutlet.class ? 1 : 0,
				1);
		final Method chat = L1ChatParty.class.getDeclaredMethod(
				"sendLeftMessage", PcPacketOutlet.class,
				L1PcInstance.class);
		check("chatParam",
				chat.getParameterTypes()[0] == PcPacketOutlet.class ? 1 : 0,
				1);
		check("pcImplementsOutlet",
				PcPacketOutlet.class.isAssignableFrom(L1PcInstance.class)
						? 1 : 0, 1);
		boolean oldGone = false;
		try {
			L1Party.class.getDeclaredMethod("sendLeftMessage",
					L1PcInstance.class, L1PcInstance.class);
		} catch (final NoSuchMethodException e) {
			oldGone = true;
		}
		check("oldSignatureGone", oldGone ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println(
					"PcPacketOutletPartySwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcPacketOutletPartySwitchTest PASS");
	}
}
