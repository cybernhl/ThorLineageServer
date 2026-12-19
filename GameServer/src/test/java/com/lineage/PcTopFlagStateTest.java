package com.lineage;

import com.lineage.server.model.PcTopFlagState;

/** PcTopFlagState 頂部旗標組邊界測試（無 DB/server，CI 直接執行）。 */
public class PcTopFlagStateTest {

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
		final PcTopFlagState s = new PcTopFlagState();

		check("initIsKill", s.is_isKill(), false);
		check("initCharSelect", s.isCharSelect(), false);
		check("initMoveErrorCount", s.getMoveErrorCount(), 0);
		check("initMoveStatus", s.isMoveStatus(), false);
		check("initShopObjectId", s.getShopObjectId(), -1);
		check("initFV", s.isFV(), false);
		check("initDropPartyMsg", s.isDropPartyMsg(), false);
		check("initSuperFlyRing", s.isSuprtFlyRing(), false);

		s.set_isKill(true);
		check("isKillSet", s.is_isKill(), true);
		s.setMoveErrorCount(7);
		check("moveErrorCountSet", s.getMoveErrorCount(), 7);
		s.setMoveErrorCount(-1);
		check("moveErrorCountNegativeNoClamp", s.getMoveErrorCount(), -1);
		s.setMoveStatus(true);
		check("moveStatusSet", s.isMoveStatus(), true);
		s.setShopObjectId(12345);
		check("shopObjectIdSet", s.getShopObjectId(), 12345);
		s.setFV(true);
		check("fvSet", s.isFV(), true);
		s.setSuperFlyRing(true);
		check("superFlyRingSet", s.isSuprtFlyRing(), true);

		// toggle：false -> true -> false
		check("toggleDropPartyMsgFirst", s.toggleDropPartyMsg(), true);
		check("dropPartyMsgAfterFirst", s.isDropPartyMsg(), true);
		check("toggleDropPartyMsgSecond", s.toggleDropPartyMsg(), false);
		check("dropPartyMsgAfterSecond", s.isDropPartyMsg(), false);

		// 技能封包間隔：初始 tick=0
		check("skillTick149Blocked", s.checkUseSkillPacketTick(149), false);
		check("skillTick150Pass", s.checkUseSkillPacketTick(150), true);
		check("skillTick299Blocked", s.checkUseSkillPacketTick(299), false);
		check("skillTick300Pass", s.checkUseSkillPacketTick(300), true);
		// 被擋時不更新：300 通過後 449 擋、450 過（若擋時有更新 450-449<150 會擋）
		check("skillTick449Blocked", s.checkUseSkillPacketTick(449), false);
		check("skillTick450PassNoUpdateOnBlock", s.checkUseSkillPacketTick(450), true);

		final PcTopFlagState other = new PcTopFlagState();
		check("instanceIndependentKill", other.is_isKill(), false);
		check("instanceIndependentShop", other.getShopObjectId(), -1);

		if (failures > 0) {
			System.out.println("PcTopFlagStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcTopFlagStateTest PASS");
	}
}
