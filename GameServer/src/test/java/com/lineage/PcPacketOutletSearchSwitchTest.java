package com.lineage;

import java.lang.reflect.Method;

import com.lineage.server.command.executor.L1Search;
import com.lineage.server.model.PcPacketOutlet;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * PcPacketOutletSearchSwitchTest 參照端小群切換邊界測試（無 DB/server，CI 直接執行）：L1Search private find_object 兩 overload 首參數已切 PcPacketOutlet（本體只呼叫 sendPackets），呼叫點不動、private 方法外部介面零改動。
 */
public class PcPacketOutletSearchSwitchTest {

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
		final Method a = L1Search.class.getDeclaredMethod("find_object", PcPacketOutlet.class, String.class, String.class);
		check("findObjectType", a.getParameterTypes()[0] == PcPacketOutlet.class ? 1 : 0, 1);
		final Method b = L1Search.class.getDeclaredMethod("find_object", PcPacketOutlet.class, String.class);
		check("findObjectName", b.getParameterTypes()[0] == PcPacketOutlet.class ? 1 : 0, 1);
		check("pcImplementsOutlet", PcPacketOutlet.class.isAssignableFrom(L1PcInstance.class) ? 1 : 0, 1);
		boolean oldGone = false;
		try {
			L1Search.class.getDeclaredMethod("find_object", L1PcInstance.class, String.class);
		} catch (final NoSuchMethodException e) {
			oldGone = true;
		}
		check("oldSignatureGone", oldGone ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("PcPacketOutletSearchSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcPacketOutletSearchSwitchTest PASS");
	}
}
