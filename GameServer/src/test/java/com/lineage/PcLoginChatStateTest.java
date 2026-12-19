package com.lineage;

import com.lineage.server.model.PcLoginChatState;

/** PcLoginChatState 登入/大聲公邊界測試（無 DB/server，CI 直接執行）。 */
public class PcLoginChatStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	private static void checkBool(final String name, final boolean actual, final boolean expected) {
		check(name, actual ? 1 : 0, expected ? 1 : 0);
	}

	public static void main(final String[] args) {
		final PcLoginChatState s = new PcLoginChatState();

		checkBool("initLoginToServer", s.isLoginToServer(), false);
		checkBool("initBigChat", s.isBigChat(), false);

		s.setLoginToServer(true);
		checkBool("loginSet", s.isLoginToServer(), true);
		s.setLoginToServer(false);
		checkBool("loginClear", s.isLoginToServer(), false);

		s.setBigChat(true);
		checkBool("bigChatSet", s.isBigChat(), true);
		s.setBigChat(false);
		checkBool("bigChatClear", s.isBigChat(), false);

		s.setLoginToServer(true);
		checkBool("loginIndependent", s.isLoginToServer(), true);
		checkBool("bigChatIndependent", s.isBigChat(), false);

		final PcLoginChatState other = new PcLoginChatState();
		checkBool("instanceIndependent", other.isLoginToServer(), false);


		if (failures > 0) {
			System.out.println("PcLoginChatStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcLoginChatStateTest PASS");
	}
}
