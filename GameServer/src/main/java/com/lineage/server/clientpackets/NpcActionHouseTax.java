package com.lineage.server.clientpackets;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.TimeZone;

import com.lineage.config.Config;
import com.lineage.config.ConfigAlt;
import com.lineage.config.ConfigOther;
import com.lineage.server.datatables.lock.HouseReading;
import com.lineage.server.model.L1Clan;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.item.L1ItemId;
import com.lineage.server.serverpackets.S_ServerMessage;
import com.lineage.server.templates.L1House;
import com.lineage.server.world.World;
import com.lineage.server.world.WorldClan;

/**
 * 血盟小屋稅金 handler（實體拆解第一百三十五輪自
 * C_NPCAction 抽出）：盟有小屋且對話 NPC 為 keeper
 * 時收 CLAN_HOUSE_TAXES 金幣、稅期延後
 * HOUSE_TAX_INTERVAL 天並寫回 DB、全服廣播；金幣
 * 不足送訊息 189。稅期計算抽純函式 taxDeadline
 * 供特徵測試鎖定（加天數後分/秒歸零、時保留、
 * 毫秒不動怪癖逐字保留）。主鏈分派位置不變，只換
 * 呼叫目標。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionHouseTax {

	private NpcActionHouseTax() {
	}

	/** 稅期：base 加 intervalDays 天，分/秒歸零。 */
	public static Calendar taxDeadline(final Calendar base,
			final int intervalDays) {
		base.add(Calendar.DATE, intervalDays);
		base.set(Calendar.MINUTE, 0);
		base.set(Calendar.SECOND, 0);
		return base;
	}

	public static void payFee(final L1PcInstance pc, final L1NpcInstance npc) {
		final L1Clan clan = WorldClan.get().getClan(pc.getClanname());
		if (clan != null) {
			final int houseId = clan.getHouseId();
			if (houseId != 0) {
				final L1House house = HouseReading.get().getHouseTable(houseId);
				final int keeperId = house.getKeeperId();
				if (npc.getNpcTemplate().get_npcId() == keeperId) {
					long money = ConfigOther.CLAN_HOUSE_TAXES;
					if (pc.getInventory().checkItem(L1ItemId.ADENA, money)) {
						pc.getInventory().consumeItem(L1ItemId.ADENA, money);
						final TimeZone tz = TimeZone
								.getTimeZone(Config.TIME_ZONE);
						final Calendar cal = taxDeadline(
								Calendar.getInstance(tz),
								ConfigAlt.HOUSE_TAX_INTERVAL);
						house.setTaxDeadline(cal);
						SimpleDateFormat format1 = new SimpleDateFormat("yyyy-MM-dd");
						String formatted = format1.format(cal.getTime());
						pc.sendPackets(new S_ServerMessage(String.format("成功支付稅金 %,d 元，下次支付日期 『%s』", money, formatted)));
						World.get().broadcastPacketToAll(new S_ServerMessage(String.format("血盟『%s』成功支付稅金 %,d 元", clan.getClanName(), money)));
						HouseReading.get().updateHouse(house); // DB書迂
					} else {
						pc.sendPackets(new S_ServerMessage(189)); // 189
																	// \f1金幣不足。
					}
				}
			}
		}
	}


}
