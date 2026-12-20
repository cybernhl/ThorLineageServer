package com.lineage.server.clientpackets;

import com.lineage.config.ConfigRate;
import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * karma 水晶主題 handler（實體拆解第一百二十三輪自
 * C_NPCAction 抽出，npcId 主題組第三組）：業的管理者
 * （80056，karma <= -10000000 才呼叫）給血晶欠片
 * 40718 並加 karma、巴洛古執政官側（80074，karma
 * >= 10000000 才呼叫）給靈魂水晶欠片 40678 並扣
 * karma。主鏈 else-if 位置、karma 門檻與 htmlid=""
 * 收尾不變，只換呼叫目標；選項參數表（數量/karma
 * 基數）抽純函式 crystalParams 供特徵測試鎖定，未知
 * 選項全 0（原行為：三個 if 皆不命中、無事發生）。
 * addKarma 先於 storeItem、訊息 143 先於 1081/1080
 * 的順序逐字保留。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionKarmaCrystal {

	private NpcActionKarmaCrystal() {
	}

	/** 選項參數：{欠片數量, karma 基數（未乘 RATE_KARMA）}；未知選項全 0。 */
	public static int[] crystalParams(final String s) {
		if (s.equalsIgnoreCase("1")) {
			return new int[] { 1, 500 };
		} else if (s.equalsIgnoreCase("2")) {
			return new int[] { 10, 5000 };
		} else if (s.equalsIgnoreCase("3")) {
			return new int[] { 100, 50000 };
		}
		return new int[] { 0, 0 };
	}

	public static void getBloodCrystalByKarma(final L1PcInstance pc,
			final L1NpcInstance npc, final String s) {
		final int[] params = crystalParams(s);
		if (params[0] == 0) {
			return;
		}
		pc.addKarma((int) (params[1] * ConfigRate.RATE_KARMA));
		final L1ItemInstance item = pc.getInventory().storeItem(40718,
				params[0]);
		if (item != null) {
			pc.sendPackets(new S_ServerMessage(143, npc.getNpcTemplate()
					.get_name(), item.getLogName())); // \f1%0%1。
		}
		// 姿記憶難。
		pc.sendPackets(new S_ServerMessage(1081));
	}

	public static void getSoulCrystalByKarma(final L1PcInstance pc,
			final L1NpcInstance npc, final String s) {
		final int[] params = crystalParams(s);
		if (params[0] == 0) {
			return;
		}
		pc.addKarma((int) (-params[1] * ConfigRate.RATE_KARMA));
		final L1ItemInstance item = pc.getInventory().storeItem(40678,
				params[0]);
		if (item != null) {
			pc.sendPackets(new S_ServerMessage(143, npc.getNpcTemplate()
					.get_name(), item.getLogName())); // \f1%0%1。
		}
		// 冷笑感惡寒走。
		pc.sendPackets(new S_ServerMessage(1080));
	}
}
