package com.lineage;

import com.lineage.server.model.PcDmgblState;

/** PcDmgblStateTest 武器加成攻擊倍率邊界測試（無 DB/server，CI 直接執行）。 */
public class PcDmgblStateTest {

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
		final PcDmgblState s = new PcDmgblState();

		check("initDmgbl", Double.doubleToLongBits(s.getdmgbl()), Double.doubleToLongBits(1.0D));
		s.setdmgbl(2.5D);
		check("setDmgbl", Double.doubleToLongBits(s.getdmgbl()), Double.doubleToLongBits(2.5D));
		s.setdmgbl(0.0D);
		check("zeroDmgbl", Double.doubleToLongBits(s.getdmgbl()), Double.doubleToLongBits(0.0D));
		s.setdmgbl(-1.5D);
		check("negativeDmgblRaw", Double.doubleToLongBits(s.getdmgbl()), Double.doubleToLongBits(-1.5D));
		s.setdmgbl(1.0D);
		check("resetDmgbl", Double.doubleToLongBits(s.getdmgbl()), Double.doubleToLongBits(1.0D));

		final PcDmgblState other = new PcDmgblState();
		check("instanceIndependent", Double.doubleToLongBits(other.getdmgbl()), Double.doubleToLongBits(1.0D));


		if (failures > 0) {
			System.out.println("PcDmgblStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcDmgblStateTest PASS");
	}
}
