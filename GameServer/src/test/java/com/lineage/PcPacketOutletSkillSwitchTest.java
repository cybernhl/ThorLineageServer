package com.lineage;

import java.lang.reflect.Method;

import com.lineage.server.model.PcPacketOutlet;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.skill.L1SkillStop;
import com.lineage.server.model.skill.L1SkillUse;

/**
 * PcPacketOutletSkillSwitchTest 參照端小群切換邊界測試
 * （無 DB/server，CI 直接執行）：技能訊息兩方法首參數
 * 已切 PcPacketOutlet，呼叫端 L1PcInstance 行為等價。
 * sendIcon 因 S_Dexup/S_Strup 建構子需 L1PcInstance 未切。
 */
public class PcPacketOutletSkillSwitchTest {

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
		final Method stop = L1SkillStop.class.getDeclaredMethod(
				"sendStopMessage", PcPacketOutlet.class, int.class);
		check("stopParam", stop.getParameterTypes()[0] == PcPacketOutlet.class ? 1 : 0, 1);
		final Method happen = L1SkillUse.class.getDeclaredMethod(
				"sendHappenMessage", PcPacketOutlet.class);
		check("happenParam", happen.getParameterTypes()[0] == PcPacketOutlet.class ? 1 : 0, 1);
		check("pcImplementsOutlet",
				PcPacketOutlet.class.isAssignableFrom(L1PcInstance.class) ? 1 : 0, 1);
		check("outletMethodCount", PcPacketOutlet.class.getMethods().length, 5);
		boolean oldGone = false;
		try {
			L1SkillUse.class.getDeclaredMethod("sendHappenMessage",
					L1PcInstance.class);
		} catch (final NoSuchMethodException e) {
			oldGone = true;
		}
		check("oldSignatureGone", oldGone ? 1 : 0, 1);
		if (failures > 0) {
			System.out.println("PcPacketOutletSkillSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcPacketOutletSkillSwitchTest PASS");
	}
}
