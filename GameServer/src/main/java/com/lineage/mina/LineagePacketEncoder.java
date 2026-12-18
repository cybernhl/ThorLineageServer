package com.lineage.mina;

import com.lineage.echo.ClientExecutor;
import com.lineage.network.ChainedXorPacketCodec;
import com.lineage.network.PacketCodec;
import com.lineage.server.WriteLogTxt;
import com.lineage.server.serverpackets.ServerBasePacket;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.mina.core.buffer.IoBuffer;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.filter.codec.ProtocolEncoder;
import org.apache.mina.filter.codec.ProtocolEncoderOutput;

/**
 * Mina adapter（階段 H-2）：封包 codec 邏輯在
 * com.lineage.network.PacketCodec，本類只負責 Mina session／
 * ClientExecutor 計數器與 IoBuffer 寫出，行為與抽介面前相同。
 */
public class LineagePacketEncoder implements ProtocolEncoder {

	private static final Log _log = LogFactory
			.getLog(LineagePacketEncoder.class);

	private final PacketCodec codec = new ChainedXorPacketCodec();

	public void encode(IoSession session, Object message,
			ProtocolEncoderOutput out) throws Exception {
		try {
			if (session.isClosing()) {
				System.out.println("客戶端連接已關閉停止數據發送。");
				return;
			}
			if (message != null) {
				ClientExecutor client = (ClientExecutor) session.getAttribute(ClientExecutor.CLIENT_KEY);
				if (client != null) {
					if (message instanceof ServerBasePacket) {
						ServerBasePacket bp = (ServerBasePacket) message;
						if (client.getActiveChar() != null && client.getActiveChar().getId() == 917282931) {
							WriteLogTxt.NormalLog(client.getActiveChar().getName() + "的封包監聽.txt", bp.getType());
						}
						byte[] d = bp.getBytes();
						if (d.length > 0) {
							byte[] dummy = codec.dummyPayloadBefore(d[0] & 0xFF,
									client.getPacketSendSize());
							if (dummy != null) {
								client.setPakcetSendSize(codec.encrypt(dummy,
										client.getPacketSendSize()));
								out.write(IoBuffer.wrap(codec.frame(dummy)));
							}
							client.setPakcetSendSize(codec.encrypt(d,
									client.getPacketSendSize()));
							out.write(IoBuffer.wrap(codec.frame(d)));
						}
					} else {
						out.write(message);
					}
				} else {
					System.out.println("客戶端連接為空的數據連接。");
					out.write(message);
				}
			}
		} catch (Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
	}

	public void dispose(IoSession client) throws Exception {

	}
}
