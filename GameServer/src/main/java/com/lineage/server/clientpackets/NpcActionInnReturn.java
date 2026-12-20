package com.lineage.server.clientpackets;

import java.sql.Timestamp;
import java.util.Calendar;

import com.lineage.server.datatables.InnKeyTable;
import com.lineage.server.datatables.InnTable;
import com.lineage.server.model.L1Teleport;
import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.item.L1ItemId;
import com.lineage.server.templates.L1Inn;

/**
 * 旅館退租/進入 handler（實體拆解第一百四十五輪自
 * C_NPCAction 主鏈抽出）：return 退租退款（未到期
 * +60、鑰匙每把 +20、DB 更新與刪鑰匙順序）與
 * enter 持鑰匙傳送逐字搬移；八個旅館 NPC 傳送座標
 * 表抽純函式 innEnterData（未知 npcId 回 null，原
 * data 為 null 時後續 data[0] NPE 怪癖保留）。
 * 主鏈分派順序不變。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionInnReturn {

	private NpcActionInnReturn() {
	}

	/** 旅館進入座標：房間 xyz + 會議室 xyz，未知回 null。 */
	public static int[] innEnterData(final int npcId) {
		switch (npcId) {
		case 70012:
			return new int[] { 32745, 32803, 16384, 32743, 32808, 16896 };
		case 70019:
			return new int[] { 32743, 32803, 17408, 32744, 32807, 17920 };
		case 70031:
			return new int[] { 32744, 32803, 18432, 32744, 32807, 18944 };
		case 70065:
			return new int[] { 32744, 32803, 19456, 32744, 32807, 19968 };
		case 70070:
			return new int[] { 32744, 32803, 20480, 32744, 32807, 20992 };
		case 70075:
			return new int[] { 32744, 32803, 21504, 32744, 32807, 22016 };
		case 70084:
			return new int[] { 32744, 32803, 22528, 32744, 32807, 23040 };
		case 70096:
			return new int[] { 32744, 32803, 23552, 32744, 32807, 24064 };
		default:
			return null;
		}
	}

	public static void returnRoom(final L1PcInstance pc,
			final L1NpcInstance npc, final NpcActionContext ctx) {
		// npc 由主鏈傳入
		int npcId = npc.getNpcTemplate().get_npcId();
		int price = 0;
		boolean isBreak = false;
		// 退租判斷
		for (int i = 0; i < 16; i++) {
			L1Inn inn = InnTable.getInstance().getTemplate(npcId, i);
			if (inn != null) { // 此旅館NPC房間資訊不為空值
				if (inn.getLodgerId() == pc.getId()) { // 欲退租的租用人
					Timestamp dueTime = inn.getDueTime();
					if (dueTime != null) { // 時間不為空值
						Calendar cal = Calendar.getInstance();
						if (((cal.getTimeInMillis() - dueTime.getTime()) / 1000) < 0) { // 租用時間未到
							isBreak = true;
							price += 60; // 退 20%租金
						}
					}
					Timestamp ts = new Timestamp(System.currentTimeMillis()); // 目前時間
					inn.setDueTime(ts); // 退租時間
					inn.setLodgerId(0); // 租用人
					inn.setKeyId(0); // 旅館鑰匙
					inn.setHall(false);
					// DB更新
					InnTable.getInstance().updateInn(inn);
					break;
				}
			}
		}
		// 刪除鑰匙判斷
		for (L1ItemInstance item : pc.getInventory().getItems()) {
			if (item.getInnNpcId() == npcId) { // 鑰匙與退租的NPC相符
				price += 20 * item.getCount(); // 鑰匙的價錢 20 * 鑰匙數量
				InnKeyTable.DeleteKey(item); // 刪除鑰匙紀錄
				pc.getInventory().removeItem(item); // 刪除鑰匙
				isBreak = true;
			}
		}

		if (isBreak) {
			ctx.htmldata = new String[] { npc.getName(), String.valueOf(price) };
			ctx.htmlid = "inn20";
			pc.getInventory().storeItem(L1ItemId.ADENA, price); // 取得金幣
		} else {
			ctx.htmlid = "";
		}
	}

	public static void enter(final L1PcInstance pc,
			final L1NpcInstance npc, final NpcActionContext ctx) {
		// npc 由主鏈傳入
		int npcId = npc.getNpcTemplate().get_npcId();

		for (L1ItemInstance item : pc.getInventory().getItems()) {
			if (item.getInnNpcId() == npcId) { // 鑰匙與NPC相符
				for (int i = 0; i < 16; i++) {
					L1Inn inn = InnTable.getInstance().getTemplate(npcId, i);
					if (inn.getKeyId() == item.getKeyId()) {
						Timestamp dueTime = item.getDueTime();
						if (dueTime != null) { // 時間不為空值
							Calendar cal = Calendar.getInstance();
							if (((cal.getTimeInMillis() - dueTime.getTime()) / 1000) < 0) { // 鑰匙租用時間未到
								int[] data = innEnterData(npcId);
								pc.setInnKeyId(item.getKeyId()); // 登入鑰匙編號
								if (!item.checkRoomOrHall()) { // 房間
									L1Teleport.teleport(pc, data[0], data[1], (short) data[2], 6, false);
								} else { // 會議室
									L1Teleport.teleport(pc, data[3], data[4], (short) data[5], 6, false);
									break;
								}
							}
						}
					}
				}
			}
		}
	}
}
