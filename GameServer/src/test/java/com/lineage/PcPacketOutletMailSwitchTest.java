package com.lineage;

import java.lang.reflect.Method;

import com.lineage.server.clientpackets.C_Mail;
import com.lineage.server.model.PcPacketOutlet;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * PcPacketOutletMailSwitchTest 參照端小群切換邊界測試（無 DB/server，CI 直接執行）：C_Mail private clientPackB/F/G 首參數已切 PcPacketOutlet（本體只呼叫 sendPackets），呼叫點不動、private 方法外部介面零改動。
 */
public class PcPacketOutletMailSwitchTest {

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
		final Method b = C_Mail.class.getDeclaredMethod("clientPackB", PcPacketOutlet.class, int.class, int.class);
		check("clientPackB", b.getParameterTypes()[0] == PcPacketOutlet.class ? 1 : 0, 1);
		final Method f = C_Mail.class.getDeclaredMethod("clientPackF", PcPacketOutlet.class, int.class, int.class);
		check("clientPackF", f.getParameterTypes()[0] == PcPacketOutlet.class ? 1 : 0, 1);
		final Method g = C_Mail.class.getDeclaredMethod("clientPackG", PcPacketOutlet.class, int.class, int.class);
		check("clientPackG", g.getParameterTypes()[0] == PcPacketOutlet.class ? 1 : 0, 1);
		check("pcImplementsOutlet", PcPacketOutlet.class.isAssignableFrom(L1PcInstance.class) ? 1 : 0, 1);
		boolean oldGone = false;
		try {
			C_Mail.class.getDeclaredMethod("clientPackB", L1PcInstance.class, int.class, int.class);
		} catch (final NoSuchMethodException e) {
			oldGone = true;
		}
		check("oldSignatureGone", oldGone ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("PcPacketOutletMailSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcPacketOutletMailSwitchTest PASS");
	}
}
