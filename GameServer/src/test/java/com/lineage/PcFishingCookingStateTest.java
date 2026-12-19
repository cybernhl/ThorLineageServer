package com.lineage;

import com.lineage.server.model.PcFishingCookingState;

/** PcFishingCookingState 釣魚/料理狀態邊界測試（無 DB/server，CI 直接執行）。 */
public class PcFishingCookingStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	private static void check(final String name, final boolean actual, final boolean expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcFishingCookingState s = new PcFishingCookingState();

		check("initFishing", s.isFishing(), false);
		check("initFishX", s.get_fishX(), -1);
		check("initFishY", s.get_fishY(), -1);
		check("initCooking", s.getCookingId(), 0);
		check("initDessert", s.getDessertId(), 0);

		s.setFishing(true, 100, 200);
		check("fishingOn", s.isFishing(), true);
		check("fishX", s.get_fishX(), 100);
		check("fishY", s.get_fishY(), 200);

		// flag=false 座標照寫、不歸 -1（既有行為鎖定）
		s.setFishing(false, 300, 400);
		check("fishingOff", s.isFishing(), false);
		check("fishXAfterOff", s.get_fishX(), 300);
		check("fishYAfterOff", s.get_fishY(), 400);

		s.setCookingId(7);
		s.setDessertId(9);
		check("cooking", s.getCookingId(), 7);
		check("dessert", s.getDessertId(), 9);
		// 原值存取無夾取：負值照收，兩欄獨立
		s.setCookingId(-1);
		check("cookingNegative", s.getCookingId(), -1);
		check("dessertIndependent", s.getDessertId(), 9);
		s.setDessertId(0);
		check("dessertReset", s.getDessertId(), 0);
		check("cookingIndependent", s.getCookingId(), -1);

		if (failures > 0) {
			System.out.println("PcFishingCookingStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcFishingCookingStateTest PASS");
	}
}
