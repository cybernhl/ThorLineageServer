package com.lineage;

import com.lineage.echo.ClientExecutor;
import com.lineage.server.model.PcPacketOutlet;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.OpcodesServer;

/** PcPacketOutletTest Pc 封包出口介面邊界測試（無 DB/server，CI 直接執行）。 */
public class PcPacketOutletTest {

	private static int failures = 0;

	private static void check(final String name, final boolean actual,
			final boolean expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected
					+ " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	private static final class FakePacket implements OpcodesServer {
		@Override
		public OpcodesServer init(final ClientExecutor c) {
			return this;
		}

		@Override
		public OpcodesServer init(final L1PcInstance pc) {
			return this;
		}
	}

	private static final class FakeOutlet implements PcPacketOutlet {
		int single;
		int all;
		int x8;
		int x10;
		int xr;
		int xrRange;
		OpcodesServer last;

		@Override
		public void sendPackets(final OpcodesServer packet) {
			this.single++;
			this.last = packet;
		}

		@Override
		public void sendPacketsAll(final OpcodesServer packet) {
			this.all++;
			this.last = packet;
		}

		@Override
		public void sendPacketsX8(final OpcodesServer packet) {
			this.x8++;
			this.last = packet;
		}

		@Override
		public void sendPacketsX10(final OpcodesServer packet) {
			this.x10++;
			this.last = packet;
		}

		@Override
		public void sendPacketsXR(final OpcodesServer packet,
				final int r) {
			this.xr++;
			this.xrRange = r;
			this.last = packet;
		}
	}

	public static void main(final String[] args) {
		// L1PcInstance 可指派給介面（實作關係成立）
		check("pcImplementsOutlet",
				PcPacketOutlet.class.isAssignableFrom(L1PcInstance.class),
				true);
		check("outletIsInterface", PcPacketOutlet.class.isInterface(), true);
		check("outletMethodCount",
				PcPacketOutlet.class.getDeclaredMethods().length == 5, true);

		final FakeOutlet outlet = new FakeOutlet();
		final FakePacket packet = new FakePacket();
		outlet.sendPackets(packet);
		outlet.sendPacketsAll(packet);
		outlet.sendPacketsX8(packet);
		outlet.sendPacketsX10(packet);
		outlet.sendPacketsXR(packet, 12);
		check("singleCalled", outlet.single == 1, true);
		check("allCalled", outlet.all == 1, true);
		check("x8Called", outlet.x8 == 1, true);
		check("x10Called", outlet.x10 == 1, true);
		check("xrCalled", outlet.xr == 1, true);
		check("xrRange", outlet.xrRange == 12, true);
		check("lastPacketIdentity", outlet.last == packet, true);

		// 無連線 Pc 經介面送包不拋例外（_out null 走 pool 路徑）
		final PcPacketOutlet pc = new L1PcInstance(null);
		boolean threw = false;
		try {
			pc.sendPackets(new FakePacket());
			pc.sendPacketsAll(new FakePacket());
			pc.sendPacketsX8(new FakePacket());
			pc.sendPacketsX10(new FakePacket());
			pc.sendPacketsXR(new FakePacket(), 8);
		} catch (final Exception e) {
			threw = true;
		}
		check("pcNoConnectionNoThrow", threw, false);

		if (failures > 0) {
			System.out.println("PcPacketOutletTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcPacketOutletTest PASS");
	}
}
