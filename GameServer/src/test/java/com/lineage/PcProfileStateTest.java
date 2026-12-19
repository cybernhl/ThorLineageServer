package com.lineage;

import com.lineage.server.model.PcProfileState;

/** PcProfileState 人物檔案雜項狀態邊界測試（無 DB/server，CI 直接執行）。 */
public class PcProfileStateTest {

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
		final PcProfileState s = new PcProfileState();

		check("initElfAttr", s.getElfAttr(), 0);
		check("initExpRes", s.getExpRes(), 0);
		check("initPartnerId", s.getPartnerId(), 0);
		check("initOnlineStatus", s.getOnlineStatus(), 0);
		check("initHomeTownId", s.getHomeTownId(), 0);
		check("initContribution", s.getContribution(), 0);
		check("initHellTime", s.getHellTime(), 0);
		check("initBanned", s.isBanned(), false);
		check("initFood", s.get_food(), 0);

		s.setElfAttr(3);
		s.setExpRes(2);
		s.setPartnerId(999);
		s.setOnlineStatus(1);
		s.setHomeTownId(4);
		s.setContribution(100);
		s.setHellTime(60);
		s.setBanned(true);
		check("elfAttr", s.getElfAttr(), 3);
		check("expRes", s.getExpRes(), 2);
		check("partnerId", s.getPartnerId(), 999);
		check("onlineStatus", s.getOnlineStatus(), 1);
		check("homeTownId", s.getHomeTownId(), 4);
		check("contribution", s.getContribution(), 100);
		check("hellTime", s.getHellTime(), 60);
		check("banned", s.isBanned(), true);

		// addContribution 累加、負值照扣
		s.addContribution(50);
		check("contributionAdd", s.getContribution(), 150);
		s.addContribution(-200);
		check("contributionNegative", s.getContribution(), -50);

		// set_food 只夾上限 225、不夾下限
		s.set_food(225);
		check("food225", s.get_food(), 225);
		s.set_food(226);
		check("foodClamp226", s.get_food(), 225);
		s.set_food(10000);
		check("foodClampBig", s.get_food(), 225);
		s.set_food(-10);
		check("foodNegativeRaw", s.get_food(), -10);
		s.set_food(0);
		check("foodZero", s.get_food(), 0);

		// 其餘原值存取無夾取、欄位獨立
		s.setElfAttr(-1);
		check("elfAttrNegative", s.getElfAttr(), -1);
		check("expResIndependent", s.getExpRes(), 2);
		s.setBanned(false);
		check("bannedOff", s.isBanned(), false);
		check("hellTimeIndependent", s.getHellTime(), 60);

		if (failures > 0) {
			System.out.println("PcProfileStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcProfileStateTest PASS");
	}
}
