package com.lineage.network;

/**
 * 封包 codec 邊界（階段 H-2，見 docs/Network_Boundary_Assessment.md）。
 *
 * 傳輸層中立的純 byte[] 邏輯：不依賴 Mina/netty，也不讀寫
 * ClientExecutor。累計位移（該方向已傳 payload 位元組數）由呼叫端
 * 保存並傳入，方法回傳新的累計值。Mina encoder/decoder 是目前的
 * adapter；未來換傳輸層只需重寫薄 adapter，本介面不變。
 */
public interface PacketCodec {

	/**
	 * 本包送出前是否需先送 dummy 封包。命中門檻時回傳 dummy payload
	 * （8 byte，opcode 51），否則回傳 null。dummy 需經 encrypt＋frame
	 * 送出並累計位移，與一般封包相同。
	 */
	byte[] dummyPayloadBefore(int opcode, long sendOffset);

	/**
	 * 就地加密 payload（鏈式 XOR，位移為累計送出位元組數）。
	 *
	 * @return 新的累計送出位移（sendOffset + payload.length）
	 */
	long encrypt(byte[] payload, long sendOffset);

	/**
	 * 就地解密 payload（encrypt 的反函數）。
	 *
	 * @return 新的累計接收位移（recvOffset + payload.length）
	 */
	long decrypt(byte[] payload, long recvOffset);

	/** uint16le 總長（含 2 byte 長度本身）前綴＋payload 的完整 wire frame。 */
	byte[] frame(byte[] payload);

	/**
	 * packet_crypt 模式下長度 byte 的解遮罩（index 0/1 對應長度低/高 byte）。
	 * XOR 自反，遮罩與解遮罩同一運算。
	 */
	int unmaskLengthByte(int b, int index);

	/** packet_crypt 模式下 payload 就地解遮罩（XOR 自反）。 */
	void unmaskPayload(byte[] payload);
}
