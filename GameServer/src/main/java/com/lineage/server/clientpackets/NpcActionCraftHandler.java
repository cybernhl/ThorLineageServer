package com.lineage.server.clientpackets;

import com.lineage.server.datatables.ItemTable;
import com.lineage.server.model.L1Object;
import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_NPCTalkReturn;
import com.lineage.server.serverpackets.S_ServerMessage;
import com.lineage.server.templates.L1Item;

/**
 * NPC 對話製作（craft）尾段 handler（實體拆解第一百一十三輪
 * 自 C_NPCAction 建構子抽出，前置分派之後第二個 handler
 * 邊界）。ctx.createitem 非 null 才執行：材料檢查、容量
 * 180/重量上限、消費材料、產出道具、success/failure
 * html，逐字搬移。回傳 true 表示原建構子在此 return
 * （容量/重量超限，跳過後續 htmlid 收尾）；false 落回
 * 收尾。materials 為 null 時仍 NPE（原行為，外層 catch
 * 吞掉）；分派順序不變。Smoke 不覆蓋 NPC 對話製作路徑，
 * 等價靠逐字搬移＋容量/重量邊界測試。
 */
public final class NpcActionCraftHandler {

	private NpcActionCraftHandler() {
	}

	/** 容量確認：現有格數＋新增個數 > 180 即超限（恰 180 可）。 */
	public static boolean isCapacityExceeded(final int inventorySize,
			final int createCount) {
		return inventorySize + createCount > 180;
	}

	/** 重量確認：最大負重 < 現重＋新增重量即超限（恰等於可）。 */
	public static boolean isWeightExceeded(final double maxWeight,
			final int inventoryWeight, final int createWeight) {
		return maxWeight < inventoryWeight + createWeight;
	}

	public static boolean handle(final L1PcInstance pc, final L1Object obj,
			final int objid, final NpcActionContext ctx) {
		if (ctx.createitem != null) { // 精製
			boolean isCreate = true;
			for (int j = 0; j < ctx.materials.length; j++) {
				if (!pc.getInventory().checkItemNotEquipped(ctx.materials[j],
						ctx.counts[j])) {
					final L1Item temp = ItemTable.get().getTemplate(
							ctx.materials[j]);
					pc.sendPackets(new S_ServerMessage(337, temp
							.getNameId())); // \f1%0不足。
					isCreate = false;
				}
			}

			if (isCreate) {
				// 容量重量計算
				int create_count = 0; // 個數（纏物1個）
				int create_weight = 0;
				for (int k = 0; k < ctx.createitem.length; k++) {
					final L1Item temp = ItemTable.get().getTemplate(
							ctx.createitem[k]);
					if (temp.isStackable()) {
						if (!pc.getInventory().checkItem(ctx.createitem[k])) {
							create_count += 1;
						}
					} else {
						create_count += ctx.createcount[k];
					}
					create_weight += temp.getWeight() * ctx.createcount[k]
							/ 1000;
				}
				// 容量確認
				if (isCapacityExceeded(pc.getInventory().getSize(),
							create_count)) {
					pc.sendPackets(new S_ServerMessage(263)); // 263
																// \f1一個角色最多可攜帶180個道具。
					return true;
				}
				// 重量確認
				if (isWeightExceeded(pc.getMaxWeight(),
							pc.getInventory().getWeight(), create_weight)) {
					pc.sendPackets(new S_ServerMessage(82)); // 82
																// 此物品太重了，所以你無法攜帶。
					return true;
				}

				for (int j = 0; j < ctx.materials.length; j++) {
					// 材料消費
					pc.getInventory().consumeItem(ctx.materials[j], ctx.counts[j]);
				}
				for (int k = 0; k < ctx.createitem.length; k++) {
					final L1ItemInstance item = pc.getInventory()
							.storeItem(ctx.createitem[k], ctx.createcount[k]);
					if (item != null) {
						final String itemName = ItemTable.get()
								.getTemplate(ctx.createitem[k]).getNameId();
						String createrName = "";
						if (obj instanceof L1NpcInstance) {
							createrName = ((L1NpcInstance) obj)
									.getNpcTemplate().get_name();
						}
						if (ctx.createcount[k] > 1) {
							pc.sendPackets(new S_ServerMessage(143,
									createrName, itemName + " ("
											+ ctx.createcount[k] + ")")); // \f1%0%1。
						} else {
							pc.sendPackets(new S_ServerMessage(143,
									createrName, itemName)); // \f1%0%1。
						}
					}
				}
				if (ctx.successHtmlid != null) { // html指定場合表示
					pc.sendPackets(new S_NPCTalkReturn(objid,
							ctx.successHtmlid, ctx.htmldata));
				}
			} else { // 精製失敗
				if (ctx.failureHtmlid != null) { // html指定場合表示
					pc.sendPackets(new S_NPCTalkReturn(objid,
							ctx.failureHtmlid, ctx.htmldata));
				}
			}
		}
		return false;
	}
}
