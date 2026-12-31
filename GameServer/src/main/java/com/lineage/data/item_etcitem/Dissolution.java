package com.lineage.data.item_etcitem;

import java.util.Random;

import com.lineage.data.cmd.CreateNewItem;
import com.lineage.data.executor.ItemExecutor;
import com.lineage.server.datatables.ResolventTable;
import com.lineage.server.datatables.storage.ResolventStorage;
import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * 溶解劑41245
 */
public class Dissolution extends ItemExecutor {

	/**
	 *
	 */
	private Dissolution() {
		// TODO Auto-generated constructor stub
	}

	public static ItemExecutor get() {
		return new Dissolution();
	}

	/**
	 * 道具物件執行
	 * @param data 參數
	 * @param pc 執行者
	 * @param item 物件
	 */
	@Override
	public void execute(final int[] data, final L1PcInstance pc, final L1ItemInstance item) {
		final int itemobj = data[0];
		final L1ItemInstance item1 = pc.getInventory().getItem(itemobj);
		if (item1 == null) {
			return;
		}
		this.useResolvent(pc, item1, item);
	}

	private void useResolvent(final L1PcInstance pc, final L1ItemInstance item,
			final L1ItemInstance resolvent) {
		final Random _random = new Random();
		if ((item == null) || (resolvent == null)) {
			pc.sendPackets(new S_ServerMessage(79)); // 沒有任何事情發生。
			return;
		}
		if ((item.getItem().getType2() == 1) || (item.getItem().getType2() == 2)) { // 武器・防具
			if (item.getEnchantLevel() != 0) { // 強化完畢
				pc.sendPackets(new S_ServerMessage(1161)); // 無法溶解。
				return;
			}
			if (item.isEquipped()) { // 裝備中
				pc.sendPackets(new S_ServerMessage(1161)); // 無法溶解。
				return;
			}
		}
		final ResolventStorage resolvents = ResolventTable.get();
		long crystalCount = resolvents.getCrystalCount(
				item.getItem().getItemId());
		if (crystalCount == 0) {
			pc.sendPackets(new S_ServerMessage(1161)); // 無法溶解。
			return;
		}
		final int rnd = _random.nextInt(100) + 1;
		if ((rnd >= 1) && (rnd <= 50)) {
			crystalCount = 0;
			pc.sendPackets(new S_ServerMessage(158, item.getName())); // \f1%0%s
			// 消失。
		} else if ((rnd >= 51) && (rnd <= 90)) {
			crystalCount *= 1;
		} else if ((rnd >= 91) && (rnd <= 100)) {
			crystalCount *= 1.5;
			pc.getInventory().storeItem(41246, (long) (crystalCount * 1.5));
		}
		if (crystalCount != 0) {
			CreateNewItem.createNewItem(pc, 41246, crystalCount);
		}
		pc.getInventory().removeItem(item, 1);
		pc.getInventory().removeItem(resolvent, 1);
	}
}
