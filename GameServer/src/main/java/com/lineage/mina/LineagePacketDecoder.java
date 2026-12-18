package com.lineage.mina;

import com.lineage.config.ConfigOther;
import com.lineage.echo.ClientExecutor;
import com.lineage.network.ChainedXorPacketCodec;
import com.lineage.network.PacketCodec;
import org.apache.mina.core.buffer.IoBuffer;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.filter.codec.CumulativeProtocolDecoder;
import org.apache.mina.filter.codec.ProtocolDecoderOutput;

/**
 * Mina adapter（階段 H-2）：封包 codec 邏輯在
 * com.lineage.network.PacketCodec，本類只負責 Mina 累積拆框、
 * 長度防護與 ClientExecutor 計數器，行為與抽介面前相同。
 */
public class LineagePacketDecoder extends CumulativeProtocolDecoder {

	private final PacketCodec codec = new ChainedXorPacketCodec();

	@Override
	protected boolean doDecode(IoSession session, IoBuffer in, ProtocolDecoderOutput out) throws Exception {
		ClientExecutor client = (ClientExecutor) session.getAttribute(ClientExecutor.CLIENT_KEY);
		if (!session.isClosing() && client!=null) {
			// TCP may deliver the 2 length bytes in separate segments;
			// wait for both instead of underflowing (which surfaced as
			// exceptionCaught closing the session, found by the stage
			// F flow test as random mid-flow disconnects).
			if (in.remaining() < 2) {
				return false;
			}
			in.mark();
			byte hiByte = !ConfigOther.packet_crypt ? in.get() : (byte) codec.unmaskLengthByte(in.get(), 0);
			byte loByte = !ConfigOther.packet_crypt ? in.get() : (byte) codec.unmaskLengthByte(in.get(), 1);

			int dataLength = hiByte & 0xff;
			dataLength |= loByte << 8 & 0xff00;

			dataLength -= 2;
			if (dataLength > 1440) {
				System.out.println("長度大於1440");
				client.kick();
				return true;
			}

			if (dataLength <= 0) {
				System.out.println("長度為負數或者0");
				client.kick();
				return true;
			}

			byte[] data = new byte[dataLength];
			if (in.remaining() < dataLength) {
				in.reset();
				System.out.println("in.remaining() < size");
				return false;
			}

			in.get(data, 0, dataLength);
			if (ConfigOther.packet_crypt) {
				codec.unmaskPayload(data);
			}
			client.setPacketSize(codec.decrypt(data, client.getPacketSize()));
			out.write(data);
			return true;
		}
		return false;
	}

	public void dispose(IoSession client) throws Exception {

	}

	public void finishDecode(IoSession client, ProtocolDecoderOutput output)
			throws Exception {

	}
}
