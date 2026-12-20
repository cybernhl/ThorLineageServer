package com.lineage;

import java.lang.reflect.Method;

import com.lineage.data.item_etcitem.Card;
import com.lineage.data.item_etcitem.Clan_Letter;
import com.lineage.data.item_etcitem.Letter;
import com.lineage.server.model.PcPacketOutlet;
import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * PcPacketOutletLetterSwitchTest 參照端小群切換邊界測試
 * （無 DB/server，CI 直接執行）：信件三類 sendLetter
 * 首參數已切 PcPacketOutlet、呼叫端 L1PcInstance 仍可
 * 傳入（實作介面），行為等價。
 */
public class PcPacketOutletLetterSwitchTest {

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

	private static Class<?> sendLetterFirstParam(final Class<?> cls)
			throws Exception {
		final Method m = cls.getDeclaredMethod("sendLetter",
				PcPacketOutlet.class, String.class, L1ItemInstance.class,
				boolean.class);
		return m.getParameterTypes()[0];
	}

	public static void main(final String[] args) throws Exception {
		check("cardParam", sendLetterFirstParam(Card.class) == PcPacketOutlet.class ? 1 : 0, 1);
		check("letterParam", sendLetterFirstParam(Letter.class) == PcPacketOutlet.class ? 1 : 0, 1);
		check("clanLetterParam", sendLetterFirstParam(Clan_Letter.class) == PcPacketOutlet.class ? 1 : 0, 1);
		check("pcImplementsOutlet",
				PcPacketOutlet.class.isAssignableFrom(L1PcInstance.class) ? 1 : 0, 1);
		check("outletIsInterface", PcPacketOutlet.class.isInterface() ? 1 : 0, 1);
		check("outletMethodCount", PcPacketOutlet.class.getMethods().length, 5);

		if (failures > 0) {
			System.out.println("PcPacketOutletLetterSwitchTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcPacketOutletLetterSwitchTest PASS");
	}
}
