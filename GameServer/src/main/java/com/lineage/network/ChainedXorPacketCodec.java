package com.lineage.network;

/**
 * 線路協定的 codec 實作：uint16le 框＋鏈式 XOR＋dummy 注入＋
 * packet_crypt 遮罩。演算法自 com.lineage.mina.LineagePacketEncoder／
 * LineagePacketDecoder 原樣搬移（階段 H-2），行為不變；Blowfish
 * （echo.encryptions.Encryption）不在線路上，未被呼叫。
 *
 * dummy 門檻表的 opcode 為線路常數字面值，註解對照
 * com.lineage.server.serverpackets.OpcodesServer 常數名；不直接
 * import 是為了避免 network→serverpackets→echo→mina 的包循環。
 * 改 opcode 表時需同步檢查本表。
 */
public final class ChainedXorPacketCodec implements PacketCodec {

	private static final byte[] xorValue = new byte[] { (byte) 0x12, (byte) 0x8B, (byte) 0x67, (byte) 0x29,
			(byte) 0x50, (byte) 0x46, (byte) 0x17, (byte) 0xB9, (byte) 0x09, (byte) 0x24, (byte) 0x9E, (byte) 0xFC,
			(byte) 0xF0, (byte) 0x9E, (byte) 0xE4, (byte) 0x52 };

	@Override
	public byte[] dummyPayloadBefore(int opcode, long sendOffset) {
		long pos = sendOffset % 256L;
		boolean hit;
		switch (opcode) {
		case 50: // S_OPCODE_POISON
			hit = pos == 8L;
			break;
		case 42: // S_OPCODE_SHOWHTML
			hit = pos == 16L;
			break;
		case 34: // S_OPCODE_ATTRIBUTE
			hit = pos == 24L;
			break;
		case 111: // S_OPCODE_ITEMAMOUNT
		case 26:
			hit = pos == 32L;
			break;
		case 28: // S_OPCODE_CHANGEHEADING
			hit = pos == 38L;
			break;
		case 18: // S_OPCODE_MOVEOBJECT
			hit = pos == 40L;
			break;
		case 10: // S_OPCODE_CURSEBLIND
			hit = pos == 48L;
			break;
		case 122: // S_OPCODE_TRUETARGET
			hit = pos == 64L;
			break;
		case 106: // S_OPCODE_PINKNAME
			hit = pos == 80L;
			break;
		case 98: // S_OPCODE_SKILLBRAVE
			hit = pos == 88L;
			break;
		case 74: // S_OPCODE_SOUND
			hit = pos == 112L;
			break;
		default:
			hit = false;
			break;
		}
		if (!hit) {
			return null;
		}
		byte[] dummy = new byte[8];
		dummy[0] = 51;
		return dummy;
	}

	@Override
	public long encrypt(byte[] data, long sendOffset) {
		int size = data.length;
		byte[] size_temp = getByte(sendOffset);
		byte[] temp = data.clone();
		int idx = size_temp[0];
		for (int i = 0; i < size; i++) {
			if (i > 0 && i % 8 == 0) {
				for (int j = 0; j < i; j++)
					data[i] ^= temp[j];

				if (i % 16 == 0) {
					byte[] abyte0;
					int l = (abyte0 = size_temp).length;
					for (int k = 0; k < l; k++) {
						byte st = abyte0[k];
						data[i] ^= st;
					}

				}
				for (int j = 1; j < 4; j++)
					data[i] ^= size_temp[j];

				for (int j = 1; j < 4; j++)
					if (i + j < size)
						data[i + j] ^= size_temp[j];

			} else {
				data[i] ^= idx;
				if (i == 0) {
					for (int j = 1; j < 4; j++)
						if (i + j < size)
							data[i + j] ^= size_temp[j];

				}
			}
			idx = data[i];
		}

		return sendOffset + size;
	}

	@Override
	public long decrypt(byte[] data, long recvOffset) {
		int size = data.length;
		byte[] size_temp = getByte(recvOffset);
		byte[] temp = data.clone();
		int idx = size_temp[0];
		for (int i = 0; i < size; i++) {
			if (i > 0 && i % 8 == 0) {
				for (int j = 0; j < i; j++)
					data[i] ^= data[j];

				if (i % 16 == 0) {
					byte[] abyte0;
					int l = (abyte0 = size_temp).length;
					for (int k = 0; k < l; k++) {
						byte st = abyte0[k];
						data[i] ^= st;
					}

				}
				for (int j = 1; j < 4; j++)
					data[i] ^= size_temp[j];

				for (int j = 1; j < 4; j++)
					if (i + j < size)
						data[i + j] ^= size_temp[j];
			} else {
				data[i] ^= idx;
				if (i == 0) {
					for (int j = 1; j < 4; j++)
						if (i + j < size)
							data[i + j] ^= size_temp[j];

				}
			}
			idx = temp[i];
		}
		return recvOffset + size;
	}

	@Override
	public byte[] frame(byte[] payload) {
		int length = payload.length + 2;
		byte[] framed = new byte[length];
		framed[0] = (byte) (length & 0xff);
		framed[1] = (byte) (length >> 8 & 0xff);
		System.arraycopy(payload, 0, framed, 2, payload.length);
		return framed;
	}

	@Override
	public int unmaskLengthByte(int b, int index) {
		return b ^ xorValue[index];
	}

	@Override
	public void unmaskPayload(byte[] payload) {
		// 既有行為：表長 16 但只用前 10（(i+2)%10），原樣保留不修正。
		for (int i = 0; i < payload.length; i++) {
			payload[i] ^= xorValue[(i + 2) % 10];
		}
	}

	private byte[] getByte(long size) {
		byte[] data = new byte[4];
		data[0] |= size & 255L;
		data[1] |= size >> 8 & 255L;
		data[2] |= size >> 16 & 255L;
		data[3] |= size >> 24 & 255L;
		return data;
	}
}
