package com.lineage.flow;

import java.io.IOException;

/**
 * Connection probe (stage E, tag 0.0.f): proves a real client-style
 * TCP connection to port 2060 gets the initial S_ServerVersion packet
 * and that encrypted client packets round-trip through the Mina codec
 * and packet dispatch. Run by CI smoke after the port is listening;
 * can also be run manually against a local server.
 *
 * Steps (each prints one PROBE-RESULT line, exit 1 on first failure):
 *   initial    - server pushes S_ServerVersion on sessionOpened:
 *                wire length 34 (2 + 32 padded payload), opcode 0,
 *                login-allowed byte 0, version dwords matching
 *                com.lineage.config.Config (SVer/CVer/AVer/NVer).
 *   newcharwin - send C_NewCharWin (67, type=1 knight), expect
 *                S_CreateDice (72) whose six stats sum to 75. Needs no
 *                account, so it isolates codec+dispatch from DB state.
 *   authlogin  - send C_AuthLogin (1) with a password containing a
 *                space (rejected by C_AuthLogin's charset check before
 *                any DB access), expect S_LoginResult (2) reason 0x0a
 *                EVENT_PASS_CHECK. Proves the login packet path
 *                answers without creating or touching any account.
 *
 * Usage: ConnectionProbe [host] [port]
 */
public final class ConnectionProbe {

    // Opcodes (OpcodesClient / OpcodesServer, 182 values)
    private static final int C_NEWCHARWIN = 67;
    private static final int C_LOGINPACKET = 1;
    private static final int S_SERVERVERSION = 0;
    private static final int S_LOGINRESULT = 2;
    private static final int S_OWNCHARSTATUS2 = 72; // S_CreateDice reuses it
    private static final int EVENT_PASS_CHECK = 0x0a;

    // Config.java compile-time version constants carried by
    // S_ServerVersion; a mismatch means the runtime is not this code.
    private static final int EXPECT_SVER = 0x000112a9;
    private static final int EXPECT_CVER = 0x0000eb93;
    private static final int EXPECT_AVER = 0x000a12a2;
    private static final int EXPECT_NVER = 0x000112b0;

    private ConnectionProbe() {
    }

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 2060;
        String step = "connect";
        try (LineageProtocol.Session session = connectWithRetry(host, port)) {
            step = "initial";
            byte[] initial = requirePacket(session, step);
            checkInitial(session, initial);

            step = "newcharwin";
            session.sendPacket(new LineageProtocol.PacketWriter()
                    .writeC(C_NEWCHARWIN).writeC(1).bytes());
            byte[] dice = requirePacket(session, step);
            checkDice(dice);

            step = "authlogin";
            session.sendPacket(new LineageProtocol.PacketWriter()
                    .writeC(C_LOGINPACKET)
                    .writeS("probeuser")
                    .writeS("bad pass")
                    .bytes());
            byte[] loginResult = requirePacket(session, step);
            checkLoginResult(loginResult);

            System.out.println("PROBE-SUMMARY result=PASS host=" + host + " port=" + port);
        } catch (Exception e) {
            System.out.println("PROBE-RESULT step=" + step + " status=FAIL error="
                    + e.getClass().getSimpleName() + ": " + e.getMessage());
            System.out.println("PROBE-SUMMARY result=FAIL step=" + step);
            System.exit(1);
        }
    }

    private static LineageProtocol.Session connectWithRetry(String host, int port)
            throws IOException, InterruptedException {
        IOException last = null;
        for (int attempt = 1; attempt <= 12; attempt++) {
            try {
                LineageProtocol.Session session =
                        new LineageProtocol.Session(host, port, 10000);
                System.out.println("PROBE-RESULT step=connect status=PASS attempt=" + attempt);
                return session;
            } catch (IOException e) {
                last = e;
                Thread.sleep(2500);
            }
        }
        throw last;
    }

    private static byte[] requirePacket(LineageProtocol.Session session, String step)
            throws IOException {
        byte[] packet = session.readPacket();
        if (packet == null) {
            throw new IOException("server closed connection at step " + step);
        }
        return packet;
    }

    private static void checkInitial(LineageProtocol.Session session, byte[] p) {
        int wire = session.lastWireLength();
        int opcode = LineageProtocol.opcode(p);
        if (wire != 34 || p.length != 32 || opcode != S_SERVERVERSION) {
            throw new IllegalStateException("initial packet wire=" + wire
                    + " payload=" + p.length + " opcode=" + opcode
                    + " hex=" + LineageProtocol.hex(p, 32));
        }
        int loginAllowed = p[1] & 0xff;
        int sver = LineageProtocol.readD(p, 3);
        int cver = LineageProtocol.readD(p, 7);
        int aver = LineageProtocol.readD(p, 11);
        int nver = LineageProtocol.readD(p, 15);
        int language = p[25] & 0xff;
        if (loginAllowed != 0 || sver != EXPECT_SVER || cver != EXPECT_CVER
                || aver != EXPECT_AVER || nver != EXPECT_NVER) {
            throw new IllegalStateException("initial fields loginAllowed=" + loginAllowed
                    + " sver=" + Integer.toHexString(sver)
                    + " cver=" + Integer.toHexString(cver)
                    + " aver=" + Integer.toHexString(aver)
                    + " nver=" + Integer.toHexString(nver)
                    + " hex=" + LineageProtocol.hex(p, 32));
        }
        System.out.println("PROBE-RESULT step=initial status=PASS wire=34 payload=32"
                + " opcode=0 sver=" + Integer.toHexString(sver)
                + " language=" + language);
    }

    private static void checkDice(byte[] p) {
        int opcode = LineageProtocol.opcode(p);
        if (opcode != S_OWNCHARSTATUS2 || p.length < 7) {
            throw new IllegalStateException("dice opcode=" + opcode
                    + " len=" + p.length + " hex=" + LineageProtocol.hex(p, 16));
        }
        int sum = 0;
        StringBuilder stats = new StringBuilder();
        for (int i = 1; i <= 6; i++) {
            int v = p[i] & 0xff;
            sum += v;
            stats.append(i == 1 ? "" : "/").append(v);
        }
        if (sum != 75) {
            throw new IllegalStateException("dice stats sum=" + sum + " stats=" + stats);
        }
        System.out.println("PROBE-RESULT step=newcharwin status=PASS opcode=72 stats="
                + stats + " sum=75");
    }

    private static void checkLoginResult(byte[] p) {
        int opcode = LineageProtocol.opcode(p);
        int reason = p.length > 1 ? p[1] & 0xff : -1;
        if (opcode != S_LOGINRESULT || reason != EVENT_PASS_CHECK) {
            throw new IllegalStateException("loginresult opcode=" + opcode
                    + " reason=" + reason + " hex=" + LineageProtocol.hex(p, 16));
        }
        System.out.println("PROBE-RESULT step=authlogin status=PASS opcode=2 reason=10");
    }
}
