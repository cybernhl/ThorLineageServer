package com.lineage;

import com.lineage.server.model.CharacterSpeedGfxState;

/** CharacterSpeedGfxStateTest character speed/gfx/light邊界測試（無 DB/server，CI 直接執行）。 */
public class CharacterSpeedGfxStateTest {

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
		final CharacterSpeedGfxState s = new CharacterSpeedGfxState();

		check("initMoveSpeed", s.getMoveSpeed(), 0);
		check("initBraveSpeed", s.getBraveSpeed(), 0);
		check("initTempCharGfx", s.getTempCharGfx(), 0);
		check("initGfxId", s.getGfxId(), 0);
		check("initChaLight", s.getChaLightSize(), 0);
		check("initOwnLight", s.getOwnLightSize(), 0);
		s.setMoveSpeed(2);
		check("moveSpeed2", s.getMoveSpeed(), 2);
		s.setMoveSpeed(99);
		check("moveSpeedNoClamp", s.getMoveSpeed(), 99);
		s.setBraveSpeed(5);
		check("braveSpeed5", s.getBraveSpeed(), 5);
		s.setTempCharGfx(1234);
		check("tempCharGfx", s.getTempCharGfx(), 1234);
		s.setGfxId(5678);
		check("gfxId", s.getGfxId(), 5678);
		s.setChaLightSize(14);
		check("chaLight14", s.getChaLightSize(), 14);
		s.setChaLightSize(99);
		check("chaLightRawNoClamp", s.getChaLightSize(), 99);
		s.setOwnLightSize(-3);
		check("ownLightRawNegative", s.getOwnLightSize(), -3);

		final CharacterSpeedGfxState other = new CharacterSpeedGfxState();
		check("independenceMove", other.getMoveSpeed(), 0);
		check("independenceGfx", other.getGfxId(), 0);


		if (failures > 0) {
			System.out.println("CharacterSpeedGfxStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("CharacterSpeedGfxStateTest PASS");
	}
}
