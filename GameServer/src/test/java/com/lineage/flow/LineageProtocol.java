package com.lineage.flow;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.Charset;

/**
 * Minimal client-side codec for the Mina wire protocol, used by the
 * connection probe and the game-flow test chain (stage E/F). No server
 * classes are referenced so the probe can be compiled standalone with
 * javac in CI smoke and run against the bundle runtime.
 *
 * Wire format (com.lineage.mina.LineagePacketEncoder/Decoder):
 *   frame = uint16le(totalLength incl. the 2 length bytes) + payload
 *   payload is padded to a multiple of 8 by ServerBasePacket.getBytes();
 *   the client side pads the same way here.
 *
 * Payload obfuscation is a chained XOR keyed by the cumulative payload
 * byte count of the direction (ClientExecutor.packet_size /
 * packet_send_size, both starting at 0 per connection). It is NOT the
 * Blowfish com.lineage.echo.encryptions.Encryption, which the Mina path
 * never calls. The two directions are exact inverses of each other:
 * client encrypt == LineagePacketEncoder.encrypt and client decrypt ==
 * LineagePacketDecoder.decrypt (verified by round-trip simulation of
 * both Java algorithms over random payloads and cumulative offsets).
 *
 * packet_crypt (ConfigOther) adds a fixed XOR table on top in the
 * decoder only; the shipped config has it false and this codec assumes
 * false. If it is ever enabled the probe will fail loudly on the
 * initial-packet check instead of silently passing.
 */
public final class LineageProtocol {

    /** Client string encoding: Config.CLIENT_LANGUAGE=3 -> BIG5. */
    public static final Charset CLIENT_CHARSET = Charset.forName("BIG5");

    private LineageProtocol() {
    }

    private static byte[] sizeBytes(long cumulative) {
        byte[] data = new byte[4];
        data[0] |= cumulative & 255L;
        data[1] |= cumulative >> 8 & 255L;
        data[2] |= cumulative >> 16 & 255L;
        data[3] |= cumulative >> 24 & 255L;
        return data;
    }

    /**
     * Client -> server encryption; byte-for-byte the algorithm of
     * LineagePacketEncoder.encrypt with the client's cumulative sent
     * payload size as the key stream offset.
     */
    public static byte[] encryptClient(byte[] plain, long cumulativeSent) {
        byte[] data = plain.clone();
        int size = data.length;
        byte[] sizeTemp = sizeBytes(cumulativeSent);
        byte[] temp = data.clone();
        int idx = sizeTemp[0];
        for (int i = 0; i < size; i++) {
            if (i > 0 && i % 8 == 0) {
                for (int j = 0; j < i; j++) {
                    data[i] ^= temp[j];
                }
                if (i % 16 == 0) {
                    for (byte st : sizeTemp) {
                        data[i] ^= st;
                    }
                }
                for (int j = 1; j < 4; j++) {
                    data[i] ^= sizeTemp[j];
                }
                for (int j = 1; j < 4; j++) {
                    if (i + j < size) {
                        data[i + j] ^= sizeTemp[j];
                    }
                }
            } else {
                data[i] ^= idx;
                if (i == 0) {
                    for (int j = 1; j < 4; j++) {
                        if (i + j < size) {
                            data[i + j] ^= sizeTemp[j];
                        }
                    }
                }
            }
            idx = data[i];
        }
        return data;
    }

    /**
     * Server -> client decryption; byte-for-byte the algorithm of
     * LineagePacketDecoder.decrypt with the client's cumulative
     * received payload size as the key stream offset.
     */
    public static byte[] decryptServer(byte[] cipher, long cumulativeReceived) {
        byte[] data = cipher.clone();
        int size = data.length;
        byte[] sizeTemp = sizeBytes(cumulativeReceived);
        byte[] temp = data.clone();
        int idx = sizeTemp[0];
        for (int i = 0; i < size; i++) {
            if (i > 0 && i % 8 == 0) {
                for (int j = 0; j < i; j++) {
                    data[i] ^= data[j];
                }
                if (i % 16 == 0) {
                    for (byte st : sizeTemp) {
                        data[i] ^= st;
                    }
                }
                for (int j = 1; j < 4; j++) {
                    data[i] ^= sizeTemp[j];
                }
                for (int j = 1; j < 4; j++) {
                    if (i + j < size) {
                        data[i + j] ^= sizeTemp[j];
                    }
                }
            } else {
                data[i] ^= idx;
                if (i == 0) {
                    for (int j = 1; j < 4; j++) {
                        if (i + j < size) {
                            data[i + j] ^= sizeTemp[j];
                        }
                    }
                }
            }
            idx = temp[i];
        }
        return data;
    }

    /** Pad payload with zeros to a multiple of 8, like getBytes(). */
    public static byte[] pad8(byte[] payload) {
        int padding = payload.length % 8;
        if (padding == 0) {
            return payload;
        }
        byte[] padded = new byte[payload.length + (8 - padding)];
        System.arraycopy(payload, 0, padded, 0, payload.length);
        return padded;
    }

    /** Tiny packet builder mirroring ServerBasePacket writeC/writeS. */
    public static final class PacketWriter {
        private final ByteArrayOutputStream out = new ByteArrayOutputStream();

        public PacketWriter writeC(int value) {
            out.write(value & 0xff);
            return this;
        }

        public PacketWriter writeH(int value) {
            out.write(value & 0xff);
            out.write((value >> 8) & 0xff);
            return this;
        }

        public PacketWriter writeD(int value) {
            out.write(value & 0xff);
            out.write((value >> 8) & 0xff);
            out.write((value >> 16) & 0xff);
            out.write((value >> 24) & 0xff);
            return this;
        }

        public PacketWriter writeS(String text) {
            byte[] bytes = text.getBytes(CLIENT_CHARSET);
            out.write(bytes, 0, bytes.length);
            out.write(0);
            return this;
        }

        public byte[] bytes() {
            return out.toByteArray();
        }
    }

    /** One connection: framing plus per-direction cumulative offsets. */
    public static final class Session implements AutoCloseable {
        private final Socket socket;
        private final InputStream in;
        private final OutputStream out;
        private long sentPayload = 0;
        private long receivedPayload = 0;
        private int lastWireLength = -1;

        public Session(String host, int port, int timeoutMillis) throws IOException {
            socket = new Socket(host, port);
            socket.setSoTimeout(timeoutMillis);
            socket.setTcpNoDelay(true);
            in = socket.getInputStream();
            out = socket.getOutputStream();
        }

        public void setReadTimeout(int timeoutMillis) throws IOException {
            socket.setSoTimeout(timeoutMillis);
        }

        /** Wire length (incl. 2 length bytes) of the last frame read. */
        public int lastWireLength() {
            return lastWireLength;
        }

        /**
         * Read one frame and return the decrypted payload.
         * Returns null on clean EOF before a new frame starts.
         */
        public byte[] readPacket() throws IOException {
            int lo = in.read();
            if (lo < 0) {
                return null;
            }
            int hi = in.read();
            if (hi < 0) {
                throw new IOException("EOF inside frame length");
            }
            int wireLength = (lo & 0xff) | ((hi & 0xff) << 8);
            lastWireLength = wireLength;
            int payloadLength = wireLength - 2;
            if (payloadLength <= 0 || payloadLength > 65535) {
                throw new IOException("implausible frame wire length " + wireLength);
            }
            byte[] cipher = new byte[payloadLength];
            int read = 0;
            while (read < payloadLength) {
                int n = in.read(cipher, read, payloadLength - read);
                if (n < 0) {
                    throw new IOException("EOF inside frame payload at " + read
                            + "/" + payloadLength);
                }
                read += n;
            }
            byte[] plain = decryptServer(cipher, receivedPayload);
            receivedPayload += payloadLength;
            return plain;
        }

        /** Encrypt (padded to 8) and send one client packet. */
        public void sendPacket(byte[] plainPayload) throws IOException {
            byte[] padded = pad8(plainPayload);
            byte[] cipher = encryptClient(padded, sentPayload);
            sentPayload += padded.length;
            int wireLength = cipher.length + 2;
            // Single write for the whole frame: separate writes for
            // the length bytes can arrive as 1-byte TCP segments,
            // which the server decoder historically did not survive
            // (see LineagePacketDecoder remaining<2 guard).
            byte[] frame = new byte[wireLength];
            frame[0] = (byte) (wireLength & 0xff);
            frame[1] = (byte) (wireLength >> 8 & 0xff);
            System.arraycopy(cipher, 0, frame, 2, cipher.length);
            out.write(frame);
            out.flush();
        }

        @Override
        public void close() {
            try {
                socket.close();
            } catch (IOException ignored) {
                // closing a probe socket; nothing useful to report
            }
        }
    }

    public static int opcode(byte[] packet) {
        return packet.length == 0 ? -1 : packet[0] & 0xff;
    }

    public static int readD(byte[] packet, int offset) {
        return (packet[offset] & 0xff)
                | ((packet[offset + 1] & 0xff) << 8)
                | ((packet[offset + 2] & 0xff) << 16)
                | ((packet[offset + 3] & 0xff) << 24);
    }

    public static String hex(byte[] data, int maxBytes) {
        StringBuilder sb = new StringBuilder();
        int n = Math.min(data.length, maxBytes);
        for (int i = 0; i < n; i++) {
            sb.append(String.format("%02x", data[i] & 0xff));
        }
        if (data.length > n) {
            sb.append("...");
        }
        return sb.toString();
    }
}
