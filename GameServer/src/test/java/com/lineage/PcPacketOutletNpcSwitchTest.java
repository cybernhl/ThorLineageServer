package com.lineage;

import java.lang.reflect.Method;

import com.lineage.data.npc.gam.Npc_Gambling;
import com.lineage.data.npc.quest.Npc_Dspy;
import com.lineage.server.model.PcPacketOutlet;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * PcPacketOutletNpcSwitchTest 參照端小群切換邊界測試（無 DB/server，CI 直接執行）：Npc_Gambling reading 與 Npc_Dspy spawnAssassin 首參數已切 PcPacketOutlet（只呼叫 sendPackets/sendPacketsX8），呼叫點不動、private 方法外部介面零改動。
 */
public class PcPacketOutletNpcSwitchTest {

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
		final Method r = Npc_Gambling.class.getDeclaredMethod("reading", PcPacketOutlet.class, L1NpcInstance.class);
		check("reading", r.getParameterTypes()[0] == PcPacketOutlet.class ? 1 : 0, 1);
		final Method s = Npc_Dspy.class.getDeclaredMethod("spawnAssassin", PcPacketOutlet.class, L1NpcInstance.class);
		check("spawnAssassin", s.getParameterTypes()[0] == PcPacketOutlet.class ? 1 : 0, 1);
		check("pcImplementsOutlet", PcPacketOutlet.class.isAssignableFrom(L1PcInstance.class) ? 1 : 0, 1);
		boolean oldGone = false;
		try {
			Npc_Dspy.class.getDeclaredMethod("spawnAssassin", L1PcInstance.class, L1NpcInstance.class);
		} catch (final NoSuchMethodException e) {
			oldGone = true;
		}
		check("oldSignatureGone", oldGone ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("PcPacketOutletNpcSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcPacketOutletNpcSwitchTest PASS");
	}
}
