package com.lineage.server.model;

import com.lineage.server.serverpackets.OpcodesServer;

/**
 * Pc 封包出口小介面（實體拆解第一百二十八輪定義，
 * 參照端小介面第一群：封包出口，fan-in 掃描居首的
 * pc.sendPackets 4,015 處）。本輪只定義介面並讓
 * L1PcInstance 實作之，不改任何呼叫點；後續輪次再
 * 逐群把參照端宣告改為本介面型別。五個方法與
 * L1PcInstance 既有公開方法簽名逐字一致：單體、
 * 單體+可見範圍、單體+範圍 8/10/指定範圍。
 */
public interface PcPacketOutlet {

	/** 發送單體封包。 */
	void sendPackets(OpcodesServer packet);

	/** 發送單體封包與可見範圍封包。 */
	void sendPacketsAll(OpcodesServer packet);

	/** 發送單體封包與指定範圍封包（範圍 8）。 */
	void sendPacketsX8(OpcodesServer packet);

	/** 發送單體封包與指定範圍封包（範圍 10）。 */
	void sendPacketsX10(OpcodesServer packet);

	/** 發送單體封包與可見指定範圍封包。 */
	void sendPacketsXR(OpcodesServer packet, int r);
}
