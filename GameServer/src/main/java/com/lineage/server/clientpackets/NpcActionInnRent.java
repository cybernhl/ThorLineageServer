package com.lineage.server.clientpackets;

import java.sql.Timestamp;
import java.util.Calendar;

import com.lineage.server.datatables.InnTable;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_HowManyKey;
import com.lineage.server.templates.L1Inn;

/**
 * 旅館租房/租會議廳 handler（實體拆解第一百四十四輪
 * 自 C_NPCAction 主鏈抽出）：room/hall 兩段掃描 16 格
 * 逐字搬移（已租判定、空房計數 room 只計一般房、
 * hall 只計會議室的不對稱保留）；結尾判定抽純函式
 * rentOutcome（inn15/inn5/滿房 inn6/inn16/canRent/
 * 無動作 null，門檻 room 12、hall 4 含等號）。
 * 主鏈分派順序不變。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionInnRent {

	private NpcActionInnRent() {
	}

	/** 租用結尾判定，順序同原 if-else 鏈。 */
	public static String rentOutcome(final boolean isRent,
			final boolean isHall, final int roomCount,
			final boolean canRent, final boolean hallMode) {
		if (isRent) {
			return isHall ? "inn15" : "inn5";
		} else if (roomCount >= (hallMode ? 4 : 12)) {
			return hallMode ? "inn16" : "inn6";
		} else if (canRent) {
			return "canRent";
		}
		return null;
	}

	public static void room(final L1PcInstance pc,
			final L1NpcInstance npc, final NpcActionContext ctx) {
		// npc 由主鏈傳入
		int npcId = npc.getNpcTemplate().get_npcId();
		boolean canRent = false;
		boolean findRoom = false;
		boolean isRent = false;
		boolean isHall = false;
		int roomNumber = 0;
		byte roomCount = 0;
		for (int i = 0; i < 16; i++) {
			L1Inn inn = InnTable.getInstance().getTemplate(npcId, i);
			if (inn != null) { // 此旅館NPC資訊不為空值
				Timestamp dueTime = inn.getDueTime();
				Calendar cal = Calendar.getInstance();
				long checkDueTime = (cal.getTimeInMillis() - dueTime.getTime()) / 1000;
				if (inn.getLodgerId() == pc.getId() && checkDueTime < 0) { // 出租時間未到的房間租用人判斷
					if (inn.isHall()) { // 租用的是會議室
						isHall = true;
					}
					isRent = true; // 已租用
					break;
				} else if (!findRoom && !isRent) { // 未租用且尚未找到可租用的房間
					if (checkDueTime >= 0) { // 租用時間已到
						canRent = true;
						findRoom = true;
						roomNumber = inn.getRoomNumber();
					} else { // 計算出租時間未到的數量
						if (!inn.isHall()) { // 一般房間
							roomCount++;
						}
					}
				}
			}
		}

		final String outcome = rentOutcome(isRent, isHall, roomCount,
				canRent, false);
		if ("canRent".equals(outcome)) {
			pc.setInnRoomNumber(roomNumber);
			pc.setHall(false);
			pc.sendPackets(new S_HowManyKey(npc, 300, 1, 8, "inn2"));
		} else if (outcome != null) {
			ctx.htmlid = outcome;
		}
	}

	public static void hall(final L1PcInstance pc,
			final L1NpcInstance npc, final NpcActionContext ctx) {
		if (pc.isCrown()) {
			// npc 由主鏈傳入
			int npcId = npc.getNpcTemplate().get_npcId();
			boolean canRent = false;
			boolean findRoom = false;
			boolean isRent = false;
			boolean isHall = false;
			int roomNumber = 0;
			byte roomCount = 0;
			for (int i = 0; i < 16; i++) {
				L1Inn inn = InnTable.getInstance().getTemplate(npcId, i);
				if (inn != null) { // 此旅館NPC資訊不為空值
					Timestamp dueTime = inn.getDueTime();
					Calendar cal = Calendar.getInstance();
					long checkDueTime = (cal.getTimeInMillis() - dueTime.getTime()) / 1000;
					if (inn.getLodgerId() == pc.getId() && checkDueTime < 0) { // 出租時間未到的房間租用人判斷
						if (inn.isHall()) { // 租用的是會議室
							isHall = true;
						}
						isRent = true; // 已租用
						break;
					} else if (!findRoom && !isRent) { // 未租用且尚未找到可租用的房間
						if (checkDueTime >= 0) { // 租用時間已到
							canRent = true;
							findRoom = true;
							roomNumber = inn.getRoomNumber();
						} else { // 計算出租時間未到的數量
							if (inn.isHall()) { // 會議室
								roomCount++;
							}
						}
					}
				}
			}

			final String outcome = rentOutcome(isRent, isHall,
					roomCount, canRent, true);
			if ("canRent".equals(outcome)) {
				pc.setInnRoomNumber(roomNumber);
				pc.setHall(true);
				pc.sendPackets(new S_HowManyKey(npc, 300, 1, 8, "inn12"));
			} else if (outcome != null) {
				ctx.htmlid = outcome;
			}
		} else {
			// 王子和公主才能租用會議廳。
			ctx.htmlid = "inn10";
		}
	}
}
