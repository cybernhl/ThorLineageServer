package com.lineage.flow;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.function.Predicate;

/**
 * Game-flow test chain (stage F, tag 0.0.g). See
 * docs/Game_Flow_Test_Plan.md for the protocol inventory and the
 * per-stage expectations per DB mode.
 *
 * Stages run in order on one connection; the first failure skips the
 * rest and the report names the stuck stage:
 *   a-init    server log: DataTables load lines, droplist 549, no
 *             ERROR lines (DB counts/orphans/seed are the a-db stage
 *             in tools/flow_db_check.py, run by CI before this)
 *   b-connect initial S_ServerVersion packet (wire 34, opcode 0)
 *   c-login   C_AuthLogin with the seeded test account ->
 *             S_LoginResult OK -> (S_CommonNews) -> C_CommonClick ->
 *             S_CharAmount with 0 characters
 *   d-create  C_NewCharWin dice (sum 75) -> C_CreateChar FlowHero ->
 *             S_CharCreateStatus OK + S_NewCharPacket
 *   e-list    C_CommonClick -> S_CharAmount 1 + S_CharPacks FlowHero
 *             (proves the character row really persisted; the create
 *             response alone does not, it is sent before the DB write)
 *   f-enter   C_LoginToServer FlowHero -> S_EnterGame, then collect
 *             until S_OwnCharStatus + S_MapID + S_OwnCharPack arrive
 *   g-chat    C_Chat type 0 normal channel -> own S_Chat echo with
 *             "FlowHero: FlowChatPing" (first in-game action stage)
 *   h-move    C_MoveChar one step from the f-enter S_OwnCharPack
 *             position; verified by a desynced second C_MoveChar
 *             whose error reply S_OwnCharPack carries the
 *             authoritative position
 *   i-attack  C_Attack with a nonexistent target id (empty swing):
 *             S_ChangeHeading to east + S_AttackPacketPc target 0
 *             prove attack dispatch; hit/damage on a real mob is
 *             not yet deterministic (see plan doc oracle notes)
 *
 * Both CI legs (mysql/sqlite) expect the full chain to PASS since
 * B3-1 removed the MySQL write dialect. --expect-fail-stage remains
 * available for a future known gap: failing exactly at that stage is
 * reported as EXPECTED-FAIL and exits 0, failing earlier still exits
 * 1, and passing everything prints UNEXPECTED-PASS so the expectation
 * gets updated. The test account/character only ever exist in the CI temp
 * DB; credentials here are fake test values, not operational ones.
 *
 * Usage: GameFlowTest [--host H] [--port P] [--log server.log]
 *                     [--mode mysql|sqlite] [--expect-fail-stage S]
 */
public final class GameFlowTest {

    private static final String TEST_ACCOUNT = "flowtest01";
    private static final String TEST_PASSWORD = "flowpass01";
    private static final String TEST_CHAR = "FlowHero";

    // Client opcodes (OpcodesClient)
    private static final int C_LOGINPACKET = 1;
    private static final int C_LOGINTOSERVER = 5;
    private static final int C_COMMONCLICK = 51;
    private static final int C_NEWCHARWIN = 67;
    private static final int C_NEWCHAR = 112;
    private static final int C_CHAT = 19;
    private static final int C_MOVECHAR = 10;
    private static final int C_ATTACK = 23;

    // Server opcodes (OpcodesServer)
    private static final int S_SERVERVERSION = 0;
    private static final int S_LOGINRESULT = 2; // also CharCreateStatus
    private static final int S_CHARAMOUNT = 3;
    private static final int S_CHARLIST = 4;
    private static final int S_NEWCHARPACK = 5;
    private static final int S_ENTERGAME = 7;
    private static final int S_CHARPACK = 11;
    private static final int S_OWNCHARSTATUS = 12;
    private static final int S_MAPID = 40;
    private static final int S_COMMONNEWS = 56;
    private static final int S_CREATEDICE = 72;
    private static final int S_NORMALCHAT = 19;
    private static final int S_CHANGEHEADING = 28;
    private static final int S_ATTACKPACKET = 35;

    private static final String[] STAGES =
            {"a-init", "b-connect", "c-login", "d-create", "e-list", "f-enter",
            "g-chat", "h-move", "i-attack"};

    private GameFlowTest() {
    }

    private static final class StageFailure extends Exception {
        final String stage;

        StageFailure(String stage, String message) {
            super(message);
            this.stage = stage;
        }
    }

    public static void main(String[] args) {
        String host = "127.0.0.1";
        int port = 2060;
        String logPath = null;
        String mode = "unknown";
        String expectFailStage = null;
        for (int i = 0; i + 1 < args.length; i += 2) {
            switch (args[i]) {
                case "--host": host = args[i + 1]; break;
                case "--port": port = Integer.parseInt(args[i + 1]); break;
                case "--log": logPath = args[i + 1]; break;
                case "--mode": mode = args[i + 1]; break;
                case "--expect-fail-stage": expectFailStage = args[i + 1]; break;
                default:
                    System.out.println("FLOW-SUMMARY result=FAIL stage=args error=unknown arg " + args[i]);
                    System.exit(2);
            }
        }

        String current = STAGES[0];
        try {
            current = "a-init";
            checkInitLog(logPath);

            try (LineageProtocol.Session session =
                         new LineageProtocol.Session(host, port, 10000)) {
                current = "b-connect";
                checkInitial(session);

                current = "c-login";
                login(session);

                current = "d-create";
                createChar(session);

                current = "e-list";
                charList(session);

                current = "f-enter";
                enterGame(session);

                current = "g-chat";
                chat(session);

                current = "h-move";
                move(session);

                current = "i-attack";
                attack(session);
            }
            if (expectFailStage != null) {
                System.out.println("FLOW-RESULT stage=" + expectFailStage
                        + " status=UNEXPECTED-PASS note=update-expectation-and-plan-doc");
            }
            System.out.println("FLOW-SUMMARY result=PASS mode=" + mode);
        } catch (StageFailure e) {
            reportFailure(e.stage, e.getMessage(), expectFailStage, mode);
        } catch (Exception e) {
            reportFailure(current,
                    e.getClass().getSimpleName() + ": " + e.getMessage(),
                    expectFailStage, mode);
        }
    }

    private static void reportFailure(String stage, String message,
                                      String expectFailStage, String mode) {
        boolean expected = stage.equals(expectFailStage);
        System.out.println("FLOW-RESULT stage=" + stage + " status="
                + (expected ? "EXPECTED-FAIL" : "FAIL") + " error=" + message);
        boolean past = false;
        for (String s : STAGES) {
            if (past) {
                System.out.println("FLOW-RESULT stage=" + s + " status=SKIP");
            }
            if (s.equals(stage)) {
                past = true;
            }
        }
        System.out.println("FLOW-SUMMARY result="
                + (expected ? "EXPECTED-FAIL" : "FAIL")
                + " stage=" + stage + " mode=" + mode);
        System.exit(expected ? 0 : 1);
    }

    private static void pass(String stage, String detail) {
        System.out.println("FLOW-RESULT stage=" + stage + " status=PASS " + detail);
    }

    // ---- a-init ----------------------------------------------------

    private static void checkInitLog(String logPath) throws Exception {
        if (logPath == null) {
            pass("a-init", "log=skipped-no-path");
            return;
        }
        List<String> lines = Files.readAllLines(Paths.get(logPath), StandardCharsets.UTF_8);
        long loadLines = lines.stream().filter(l -> l.contains("載入")).count();
        long errorLines = lines.stream().filter(l -> l.startsWith("ERROR")).count();
        boolean droplist549 = lines.stream()
                .anyMatch(l -> l.contains("載入掉落物品資料數量: 549"));
        if (loadLines < 100 || !droplist549 || errorLines != 0) {
            throw new StageFailure("a-init", "loadLines=" + loadLines
                    + " droplist549=" + droplist549 + " errorLines=" + errorLines);
        }
        pass("a-init", "loadLines=" + loadLines + " droplist=549 errorLines=0");
    }

    // ---- packet collection helpers ---------------------------------

    /**
     * Read packets until one matches, skipping others (dummy opcode-51
     * injections, HP/MP updates, broadcasts). Fails with the seen
     * opcode list so the stuck stage is diagnosable from CI annotations.
     */
    private static byte[] collectUntil(LineageProtocol.Session session, String stage,
                                       Predicate<byte[]> match, String what,
                                       int timeoutMillis) throws Exception {
        List<Integer> seen = new ArrayList<>();
        long deadline = System.currentTimeMillis() + timeoutMillis;
        while (true) {
            long remain = deadline - System.currentTimeMillis();
            if (remain <= 0) {
                throw new StageFailure(stage, "timeout waiting " + what + " seen=" + seen);
            }
            session.setReadTimeout((int) Math.max(remain, 1));
            byte[] packet;
            try {
                packet = session.readPacket();
            } catch (SocketTimeoutException e) {
                throw new StageFailure(stage, "timeout waiting " + what + " seen=" + seen);
            }
            if (packet == null) {
                throw new StageFailure(stage, "server closed connection waiting "
                        + what + " seen=" + seen);
            }
            seen.add(LineageProtocol.opcode(packet));
            if (match.test(packet)) {
                return packet;
            }
        }
    }

    private static String readStringAt(byte[] packet, int offset) {
        int end = offset;
        while (end < packet.length && packet[end] != 0) {
            end++;
        }
        return new String(packet, offset, end - offset, LineageProtocol.CLIENT_CHARSET);
    }

    // ---- b-connect ---------------------------------------------------

    private static void checkInitial(LineageProtocol.Session session) throws Exception {
        session.setReadTimeout(10000);
        byte[] p = session.readPacket();
        if (p == null) {
            throw new StageFailure("b-connect", "server closed connection");
        }
        int wire = session.lastWireLength();
        if (wire != 34 || LineageProtocol.opcode(p) != S_SERVERVERSION
                || (p[1] & 0xff) != 0) {
            throw new StageFailure("b-connect", "wire=" + wire + " opcode="
                    + LineageProtocol.opcode(p) + " hex=" + LineageProtocol.hex(p, 32));
        }
        pass("b-connect", "wire=34 opcode=0 sver="
                + Integer.toHexString(LineageProtocol.readD(p, 3)));
    }

    // ---- c-login -----------------------------------------------------

    private static void login(LineageProtocol.Session session) throws Exception {
        session.sendPacket(new LineageProtocol.PacketWriter()
                .writeC(C_LOGINPACKET).writeS(TEST_ACCOUNT).writeS(TEST_PASSWORD)
                .bytes());
        byte[] result = collectUntil(session, "c-login",
                p -> LineageProtocol.opcode(p) == S_LOGINRESULT,
                "S_LoginResult", 10000);
        int reason = result.length > 1 ? result[1] & 0xff : -1;
        if (reason != 0) {
            throw new StageFailure("c-login", "login reason=" + reason
                    + " (8=no-account 10=bad-password 22=in-use)");
        }
        // News=true: S_CommonNews arrives and the client must click
        // through (C_CommonClick) to get the character list.
        // News=false: server goes straight to the list. Handle both:
        // wait briefly for CharAmount, click if it does not come.
        boolean newsSeen = false;
        byte[] amount = null;
        long deadline = System.currentTimeMillis() + 3000;
        while (System.currentTimeMillis() < deadline && amount == null) {
            session.setReadTimeout((int) Math.max(
                    deadline - System.currentTimeMillis(), 1));
            try {
                byte[] p = session.readPacket();
                if (p == null) {
                    throw new StageFailure("c-login", "server closed after login OK");
                }
                if (LineageProtocol.opcode(p) == S_COMMONNEWS) {
                    newsSeen = true;
                } else if (LineageProtocol.opcode(p) == S_CHARAMOUNT) {
                    amount = p;
                }
            } catch (SocketTimeoutException e) {
                break;
            }
        }
        if (amount == null) {
            session.sendPacket(new LineageProtocol.PacketWriter()
                    .writeC(C_COMMONCLICK).bytes());
            amount = collectUntil(session, "c-login",
                    p -> LineageProtocol.opcode(p) == S_CHARAMOUNT,
                    "S_CharAmount after CommonClick", 10000);
        }
        int chars = amount[1] & 0xff;
        int max = amount[2] & 0xff;
        if (chars != 0 || max < 1) {
            throw new StageFailure("c-login", "charAmount=" + chars + " max=" + max
                    + " (fresh test account expects 0)");
        }
        pass("c-login", "account=" + TEST_ACCOUNT + " news=" + newsSeen
                + " charAmount=0 max=" + max);
    }

    // ---- d-create ----------------------------------------------------

    private static void createChar(LineageProtocol.Session session) throws Exception {
        session.sendPacket(new LineageProtocol.PacketWriter()
                .writeC(C_NEWCHARWIN).writeC(1).bytes());
        byte[] dice = collectUntil(session, "d-create",
                p -> LineageProtocol.opcode(p) == S_CREATEDICE,
                "S_CreateDice", 10000);
        int sum = 0;
        for (int i = 1; i <= 6; i++) {
            sum += dice[i] & 0xff;
        }
        if (sum != 75) {
            throw new StageFailure("d-create", "dice sum=" + sum);
        }
        // Knight (type 1), male, stats 17/13/15/9/12/9 = 75, each at
        // or above the knight originals 16/12/14/9/12/8.
        session.sendPacket(new LineageProtocol.PacketWriter()
                .writeC(C_NEWCHAR).writeS(TEST_CHAR)
                .writeC(1).writeC(0)
                .writeC(17).writeC(13).writeC(15)
                .writeC(9).writeC(12).writeC(9)
                .bytes());
        byte[] status = collectUntil(session, "d-create",
                p -> LineageProtocol.opcode(p) == S_LOGINRESULT,
                "S_CharCreateStatus", 10000);
        int reason = status.length > 1 ? status[1] & 0xff : -1;
        if (reason != 2) {
            throw new StageFailure("d-create", "create reason=" + reason
                    + " (2=ok 6=name-exists 9=invalid-name 21=amount/stats)");
        }
        byte[] pack = collectUntil(session, "d-create",
                p -> LineageProtocol.opcode(p) == S_NEWCHARPACK,
                "S_NewCharPacket", 10000);
        String name = readStringAt(pack, 1);
        if (!TEST_CHAR.equals(name)) {
            throw new StageFailure("d-create", "newCharPacket name=" + name);
        }
        pass("d-create", "char=" + TEST_CHAR + " type=1 diceSum=75");
    }

    // ---- e-list ------------------------------------------------------

    private static void charList(LineageProtocol.Session session) throws Exception {
        session.sendPacket(new LineageProtocol.PacketWriter()
                .writeC(C_COMMONCLICK).bytes());
        // Skip any stale CharAmount=0 left over from the login stage;
        // the amount that matters here is the post-create count.
        byte[] amount = collectUntil(session, "e-list",
                p -> LineageProtocol.opcode(p) == S_CHARAMOUNT && (p[1] & 0xff) >= 1,
                "S_CharAmount>=1", 10000);
        byte[] pack = collectUntil(session, "e-list",
                p -> LineageProtocol.opcode(p) == S_CHARLIST,
                "S_CharPacks (character row persisted?)", 10000);
        String name = readStringAt(pack, 1);
        if (!TEST_CHAR.equals(name)) {
            throw new StageFailure("e-list", "charPacks name=" + name);
        }
        pass("e-list", "charAmount=" + (amount[1] & 0xff) + " char=" + name);
    }

    // ---- f-enter -----------------------------------------------------

    private static void enterGame(LineageProtocol.Session session) throws Exception {
        session.sendPacket(new LineageProtocol.PacketWriter()
                .writeC(C_LOGINTOSERVER).writeS(TEST_CHAR).bytes());
        byte[] enter = collectUntil(session, "f-enter",
                p -> LineageProtocol.opcode(p) == S_ENTERGAME,
                "S_EnterGame", 15000);
        if ((enter[1] & 0xff) != 3) {
            throw new StageFailure("f-enter", "enterGame byte=" + (enter[1] & 0xff));
        }
        TreeSet<Integer> seen = new TreeSet<>();
        seen.add(S_ENTERGAME);
        int packets = 1;
        long deadline = System.currentTimeMillis() + 15000;
        while (!(seen.contains(S_OWNCHARSTATUS) && seen.contains(S_MAPID)
                && seen.contains(S_CHARPACK))) {
            long remain = deadline - System.currentTimeMillis();
            if (remain <= 0) {
                throw new StageFailure("f-enter", "enter packet set incomplete seen="
                        + seen + " packets=" + packets);
            }
            session.setReadTimeout((int) Math.max(remain, 1));
            byte[] p;
            try {
                p = session.readPacket();
            } catch (SocketTimeoutException e) {
                throw new StageFailure("f-enter", "timeout collecting enter packets seen="
                        + seen + " packets=" + packets);
            }
            if (p == null) {
                throw new StageFailure("f-enter", "server closed during enter seen=" + seen);
            }
            packets++;
            seen.add(LineageProtocol.opcode(p));
            captureOwnCharPack(p);
        }
        // Drain briefly to report the full enter burst size.
        session.setReadTimeout(2000);
        try {
            byte[] p;
            while ((p = session.readPacket()) != null) {
                packets++;
                seen.add(LineageProtocol.opcode(p));
                captureOwnCharPack(p);
            }
        } catch (IOException ignored) {
            // timeout (or close) ends the burst; counts already gathered
        }
        pass("f-enter", "char=" + TEST_CHAR + " packets=" + packets + " opcodes=" + seen);
    }

    // ---- g-chat ------------------------------------------------------

    private static void chat(LineageProtocol.Session session) throws Exception {
        // C_Chat: opcode, chatType 0 (normal channel), text. Server
        // echoes S_Chat to the speaker: opcode, 0, speaker id (dword),
        // "name: text". Collect until that exact echo arrives; other
        // in-game packets (weather, HP/MP, dummy 51) are skipped.
        session.sendPacket(new LineageProtocol.PacketWriter()
                .writeC(C_CHAT).writeC(0).writeS("FlowChatPing")
                .bytes());
        byte[] echo = collectUntil(session, "g-chat",
                p -> LineageProtocol.opcode(p) == S_NORMALCHAT
                        && (TEST_CHAR + ": FlowChatPing")
                                .equals(readStringAt(p, 6)),
                "S_Chat echo FlowHero: FlowChatPing", 10000);
        if ((echo[1] & 0xff) != 0) {
            throw new StageFailure("g-chat",
                    "chat type byte=" + (echo[1] & 0xff));
        }
        pass("g-chat", "echo=" + readStringAt(echo, 6));
    }

    // ---- h-move ------------------------------------------------------

    // Authoritative own position/id from the latest S_OwnCharPack
    // (opcode, x H, y H, id D, ...), captured during f-enter.
    private static int ownX = -1;
    private static int ownY = -1;
    private static int ownId = -1;

    private static void captureOwnCharPack(byte[] p) {
        // S_OwnCharPack and S_OtherCharPacks/NPC packs share opcode
        // 11 and the x/y/id prefix; only ours carries our name at
        // offset 21 (op,x,y,id,gfx,weapon,heading,light,speed,exp,
        // lawful). Capturing any charpack would adopt an NPC's
        // position/id and every move would desync.
        if (LineageProtocol.opcode(p) == S_CHARPACK && p.length > 21
                && TEST_CHAR.equals(readStringAt(p, 21))) {
            ownX = readH(p, 1);
            ownY = readH(p, 3);
            ownId = LineageProtocol.readD(p, 5);
        }
    }

    private static int readH(byte[] packet, int offset) {
        return (packet[offset] & 0xff)
                | ((packet[offset + 1] & 0xff) << 8);
    }

    private static void move(LineageProtocol.Session session) throws Exception {
        // C_MoveChar: opcode, current x H, current y H, heading C.
        // Server moves to (x+dx, y+dy); the S_MoveCharPacket
        // broadcast goes to visible players and may exclude self,
        // so the oracle is a deliberately desynced second
        // C_MoveChar (both coords wrong): that is an error and the
        // server replies S_OwnCharPack with the authoritative
        // position without moving. Own pack is identified by the
        // name field (opcode 11 is shared with other/NPC packs).
        if (ownId < 0) {
            throw new StageFailure("h-move", "no S_OwnCharPack captured in f-enter");
        }
        final int[] dx = {0, 1, 1, 1, 0, -1, -1, -1};
        final int[] dy = {-1, -1, 0, 1, 1, 1, 0, -1};
        final int[] order = {2, 6, 0, 4, 1, 3, 5, 7};
        final List<Integer> seenOpcodes = new ArrayList<>();
        final int startX = ownX;
        final int startY = ownY;
        for (int heading : order) {
            final int fromX = ownX;
            final int fromY = ownY;
            session.sendPacket(new LineageProtocol.PacketWriter()
                    .writeC(C_MOVECHAR).writeH(fromX).writeH(fromY)
                    .writeC(heading).bytes());
            Thread.sleep(400);
            session.sendPacket(new LineageProtocol.PacketWriter()
                    .writeC(C_MOVECHAR).writeH(fromX + 500)
                    .writeH(fromY + 500).writeC(0).bytes());
            boolean replied = false;
            long deadline = System.currentTimeMillis() + 10000;
            while (!replied && System.currentTimeMillis() < deadline) {
                session.setReadTimeout((int) Math.max(
                        deadline - System.currentTimeMillis(), 1));
                byte[] pkt;
                try {
                    pkt = session.readPacket();
                } catch (SocketTimeoutException e) {
                    break;
                }
                if (pkt == null) {
                    throw new StageFailure("h-move", "server closed seen="
                            + seenOpcodes);
                }
                seenOpcodes.add(LineageProtocol.opcode(pkt));
                if (LineageProtocol.opcode(pkt) == S_CHARPACK
                        && pkt.length > 21
                        && TEST_CHAR.equals(readStringAt(pkt, 21))) {
                    captureOwnCharPack(pkt);
                    replied = true;
                }
            }
            if (!replied) {
                throw new StageFailure("h-move",
                        "no S_OwnCharPack reply heading=" + heading
                                + " seen=" + seenOpcodes);
            }
            if (ownX == fromX + dx[heading] && ownY == fromY + dy[heading]) {
                pass("h-move", "from=" + startX + "," + startY
                        + " heading=" + heading
                        + " to=" + ownX + "," + ownY
                        + " seen=" + seenOpcodes);
                return;
            }
        }
        throw new StageFailure("h-move", "no heading moved from "
                + startX + "," + startY + " last=" + ownX + "," + ownY
                + " seen=" + seenOpcodes);
    }

    // ---- i-attack ----------------------------------------------------

    // Empty-swing oracle: C_Attack (targetId D, x H, y H) with a
    // nonexistent target takes the empty-attack branch, which sets
    // heading toward (x,y), replies S_ChangeHeading (opcode, id D,
    // heading C) to self and broadcasts S_AttackPacketPc (opcode,
    // action C, attacker id D, target id 0, ...) to self+visible.
    // Aiming one tile east must yield heading 2. This proves attack
    // dispatch and heading, NOT hit/damage: a real-mob oracle still
    // needs a deterministic spawn/target and hit randomness handling
    // (docs/Game_Flow_Test_Plan.md combat oracle evaluation).
    private static void attack(LineageProtocol.Session session) throws Exception {
        if (ownId < 0) {
            throw new StageFailure("i-attack", "no S_OwnCharPack captured in f-enter");
        }
        session.sendPacket(new LineageProtocol.PacketWriter()
                .writeC(C_ATTACK).writeD(0).writeH(ownX + 1).writeH(ownY)
                .bytes());
        boolean headingOk = false;
        boolean attackOk = false;
        final List<Integer> seenOpcodes = new ArrayList<>();
        long deadline = System.currentTimeMillis() + 10000;
        while (!(headingOk && attackOk)
                && System.currentTimeMillis() < deadline) {
            session.setReadTimeout((int) Math.max(
                    deadline - System.currentTimeMillis(), 1));
            byte[] pkt;
            try {
                pkt = session.readPacket();
            } catch (SocketTimeoutException e) {
                break;
            }
            if (pkt == null) {
                throw new StageFailure("i-attack",
                        "server closed seen=" + seenOpcodes);
            }
            seenOpcodes.add(LineageProtocol.opcode(pkt));
            if (LineageProtocol.opcode(pkt) == S_CHANGEHEADING
                    && pkt.length >= 6
                    && LineageProtocol.readD(pkt, 1) == ownId
                    && (pkt[5] & 0xff) == 2) {
                headingOk = true;
            }
            if (LineageProtocol.opcode(pkt) == S_ATTACKPACKET
                    && pkt.length >= 10
                    && LineageProtocol.readD(pkt, 2) == ownId
                    && LineageProtocol.readD(pkt, 6) == 0) {
                attackOk = true;
            }
        }
        if (!(headingOk && attackOk)) {
            throw new StageFailure("i-attack", "headingOk=" + headingOk
                    + " attackOk=" + attackOk + " seen=" + seenOpcodes);
        }
        pass("i-attack", "emptySwing heading=2 target=0 seen=" + seenOpcodes);
    }

}
