package com.lineage;

import com.lineage.server.model.PcDamageRecordState;

/** PcDamageRecordState Boss/PVP 傷害紀錄邊界測試（無 DB/server，CI 直接執行）。 */
public class PcDamageRecordStateTest {

	private static int failures = 0;

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcDamageRecordState s = new PcDamageRecordState();

		check("initBossDmg", s.getBossDmg(), 0);
		check("initPvpDmg", s.getPVPDmg(), 0);

		// addBossDmg 名 add 實賦值：第二次覆蓋不累加
		s.addBossDmg(100);
		check("bossDmgSet", s.getBossDmg(), 100);
		s.addBossDmg(30);
		check("bossDmgOverwriteNotAdd", s.getBossDmg(), 30);
		s.addBossDmg(0);
		check("bossDmgResetByZero", s.getBossDmg(), 0);

		// addPVPDmg 累加
		s.addPVPDmg(100);
		check("pvpDmgAdd1", s.getPVPDmg(), 100);
		s.addPVPDmg(30);
		check("pvpDmgAccumulates", s.getPVPDmg(), 130);
		s.addPVPDmg(-130);
		check("pvpDmgNegativeAdd", s.getPVPDmg(), 0);

		check("bossIndependent", s.getBossDmg(), 0);
		final PcDamageRecordState other = new PcDamageRecordState();
		other.addPVPDmg(7);
		check("instanceIndependent", s.getPVPDmg(), 0);

		if (failures > 0) {
			System.out.println("PcDamageRecordStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcDamageRecordStateTest PASS");
	}
}
