package com.lineage;

import java.util.Arrays;
import java.util.Random;

import com.lineage.network.ChainedXorPacketCodec;
import com.lineage.network.PacketCodec;

/**
 * PacketCodec 邊界測試（階段 H-2，無 DB/server，CI 直接執行）：
 * encrypt/decrypt 往返、固定向量（原 Mina encoder 演算法模擬產出）、
 * frame 框格式、dummy 門檻、packet_crypt 遮罩往返。
 */
public class PacketCodecTest {

	private static int failures = 0;

	private static void check(final String name, final boolean ok) {
		if (!ok) {
			failures++;
			System.out.println("FAIL " + name);
		} else {
			System.out.println("ok " + name);
		}
	}

	public static void main(final String[] args) {
		PacketCodec codec = new ChainedXorPacketCodec();

		// 固定向量：payload 0..31、offset 0（防演算法搬移抄錯）
		byte[] vec = new byte[32];
		for (int i = 0; i < vec.length; i++) {
			vec[i] = (byte) i;
		}
		long next = codec.encrypt(vec, 0L);
		byte[] expected = { 0, 1, 3, 0, 4, 1, 7, 0, 8, 1, 11, 0, 12, 1, 15, 0,
				16, 1, 19, 0, 20, 1, 23, 0, 24, 1, 27, 0, 28, 1, 31, 0 };
		check("fixedVector offset0 len32", Arrays.equals(vec, expected) && next == 32L);
		check("fixedVector decrypt restores",
				codec.decrypt(vec, 0L) == 32L && vec[31] == 31 && vec[17] == 17);

		// 往返：多種 offset x 長度（含 8/16/24 邊界與跨 256 門檻）
		long[] offsets = { 0L, 8L, 16L, 38L, 112L, 256L, 1000L, 65536L, 1L << 24 };
		int[] lengths = { 8, 16, 24, 32, 40, 64, 1440 };
		Random rnd = new Random(42L);
		boolean roundTrip = true;
		for (long offset : offsets) {
			for (int length : lengths) {
				byte[] plain = new byte[length];
				rnd.nextBytes(plain);
				byte[] data = plain.clone();
				long encNext = codec.encrypt(data, offset);
				long decNext = codec.decrypt(data, offset);
				if (encNext != offset + length || decNext != offset + length
						|| !Arrays.equals(data, plain)) {
					roundTrip = false;
					System.out.println("FAIL roundTrip offset=" + offset + " len=" + length);
				}
			}
		}
		check("roundTrip offsets x lengths", roundTrip);

		// 連續封包鏈：位移逐包累計，解密端同序還原
		boolean chain = true;
		long send = 0L;
		long recv = 0L;
		byte[][] plains = new byte[5][];
		byte[][] wires = new byte[5][];
		for (int i = 0; i < plains.length; i++) {
			plains[i] = new byte[8 * (i + 1)];
			rnd.nextBytes(plains[i]);
			wires[i] = plains[i].clone();
			send = codec.encrypt(wires[i], send);
		}
		for (int i = 0; i < wires.length; i++) {
			recv = codec.decrypt(wires[i], recv);
			if (!Arrays.equals(wires[i], plains[i])) {
				chain = false;
			}
		}
		check("chained packets", chain && send == recv && send == 120L);

		// frame：uint16le 總長前綴
		byte[] framed = codec.frame(new byte[32]);
		check("frame len34", framed.length == 34 && framed[0] == 34 && framed[1] == 0);
		byte[] framedBig = codec.frame(new byte[300]);
		check("frame len302 le", framedBig.length == 302
				&& (framedBig[0] & 0xff) == (302 & 0xff)
				&& (framedBig[1] & 0xff) == (302 >> 8 & 0xff));

		// dummy 門檻：命中回 8 byte opcode 51，未命中 null
		int[][] table = { { 50, 8 }, { 42, 16 }, { 34, 24 }, { 111, 32 }, { 26, 32 },
				{ 28, 38 }, { 18, 40 }, { 10, 48 }, { 122, 64 }, { 106, 80 },
				{ 98, 88 }, { 74, 112 } };
		boolean dummyOk = true;
		for (int[] row : table) {
			byte[] dummy = codec.dummyPayloadBefore(row[0], row[1]);
			byte[] dummyWrapped = codec.dummyPayloadBefore(row[0], row[1] + 256L);
			byte[] miss = codec.dummyPayloadBefore(row[0], row[1] + 1L);
			if (dummy == null || dummy.length != 8 || dummy[0] != 51
					|| dummyWrapped == null || miss != null) {
				dummyOk = false;
				System.out.println("FAIL dummy opcode=" + row[0] + " pos=" + row[1]);
			}
		}
		check("dummy table", dummyOk);
		check("dummy non-table opcode", codec.dummyPayloadBefore(0, 8L) == null
				&& codec.dummyPayloadBefore(51, 8L) == null);

		// packet_crypt 遮罩往返（XOR 自反）
		byte[] masked = new byte[40];
		rnd.nextBytes(masked);
		byte[] maskedCopy = masked.clone();
		codec.unmaskPayload(maskedCopy);
		boolean changed = !Arrays.equals(maskedCopy, masked);
		codec.unmaskPayload(maskedCopy);
		check("packetCrypt payload mask roundTrip",
				changed && Arrays.equals(maskedCopy, masked));
		check("packetCrypt length mask roundTrip",
				codec.unmaskLengthByte(codec.unmaskLengthByte(0x22, 0), 0) == 0x22
						&& codec.unmaskLengthByte(codec.unmaskLengthByte(0x00, 1), 1) == 0x00);

		if (failures > 0) {
			System.out.println("PacketCodecTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PacketCodecTest PASS");
	}
}
