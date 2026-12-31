package com.lineage.server.clientpackets;

import java.util.ArrayList;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.lineage.echo.ClientExecutor;
import com.lineage.list.PcLvSkillList;
import com.lineage.server.datatables.SkillsItemTable;
import com.lineage.server.datatables.SkillsTable;
import com.lineage.server.datatables.lock.CharSkillReading;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_AddSkill;
import com.lineage.server.serverpackets.S_ItemError;
import com.lineage.server.serverpackets.S_ServerMessage;
import com.lineage.server.serverpackets.S_SkillSound;
import com.lineage.server.templates.L1SkillItem;
import com.lineage.server.templates.L1Skills;
import com.lineage.server.datatables.storage.SkillsItemStorage;

/**
 * 要求完成學習魔法(道具)
 *
 * @author daien
 *
 */
public class C_SkillBuyItemOK extends ClientBasePacket {

	private static final Log _log = LogFactory.getLog(C_EnterPortal.class);

	public void start(final byte[] decrypt, final ClientExecutor client) {
		try {
			// 資料載入
			this.read(decrypt);

			final L1PcInstance pc = client.getActiveChar();

			if (pc.isGhost()) { // 鬼魂模式
				return;
			}
			
			if (pc.isDead()) { // 死亡
				return;
			}
			
			if (pc.isTeleport()) { // 傳送中
				return;
			}

			if (pc.isPrivateShop()) { // 商店村模式
				return;
			}
			
			ArrayList<Integer> skillList = null;
			
			// 各職業等級可學技能清單
			if (pc.isCrown()) {// 王族
				skillList = PcLvSkillList.isCrown(pc);
				
			} else if (pc.isKnight()) {// 騎士
				skillList = PcLvSkillList.isKnight(pc);
				
			} else if (pc.isElf()) {// 精靈
				skillList = PcLvSkillList.isElf(pc);
				
			} else if (pc.isWizard()) {// 法師
				skillList = PcLvSkillList.isWizard(pc);
				
			} else if (pc.isDarkelf()) {// 黑妖
				skillList = PcLvSkillList.isDarkelf(pc);
				
			}
			
			if (skillList == null) {
				return;
			}

			// 產生動畫
			boolean isGfx = false;

			final int count = this.readH();
			
			for (int i = 0; i < count; i++) {
				final int skillId = this.readD() + 1;
				
				// 檢查是否已學習該法術
				if (!CharSkillReading.get().spellCheck(pc.getId(), skillId)) {
					if (skillList.contains(new Integer(skillId - 1))) {
						// 取回技能資料
						final L1Skills l1skills = SkillsTable.get().getTemplate(skillId);

						// 取回應耗用材料表
						final SkillsItemStorage skillsItemTable = SkillsItemTable.get();
						final L1SkillItem priceItem = skillsItemTable.getTemplate(skillId);
						
						if (priceItem != null && priceItem.get_items() != null) {
							final int length = priceItem.get_items().length;
							// 材料是否足夠
							final boolean isOks[] = new boolean[length];
							// 檢查數量
							for (int x = 0 ; x < length ; x++) {
								int itemId = priceItem.get_items()[x];
								int itemCount = priceItem.get_counts()[x];
								if (!pc.getInventory().checkItem(itemId, itemCount)) {
									isOks[x] = false;
									
								} else {
									isOks[x] = true;
								}
							}
							
							boolean isShopOk = true;
							for (boolean isOk : isOks) {
								if (!isOk) {
									isShopOk = false;
								}
							}
							
							if (isShopOk) {
								for (int x = 0 ; x < priceItem.get_items().length ; x++) {
									int itemId = priceItem.get_items()[x];
									int itemCount = priceItem.get_counts()[x];
									if (pc.getInventory().checkItem(itemId, itemCount)) {
										pc.getInventory().consumeItem(itemId, itemCount);
									}
								}
								// 加入資料庫
								CharSkillReading.get().spellMastery(
										pc.getId(), l1skills.getSkillId(), l1skills.getName(), 0, 0);
								pc.sendPackets(new S_AddSkill(pc, skillId));
								isGfx = true;
								
							} else {
								// 材料不足
								pc.sendPackets(new S_ItemError(skillId - 1));
							}
							
						} else {
							// 939：尚未開放。  
							pc.sendPackets(new S_ServerMessage(939));
							_log.error("購買技能 材料 設置資料異常 材料未設置: " + skillId);
						}
					}
				}
			}
			
			if (isGfx) {
				pc.sendPacketsX8(new S_SkillSound(pc.getId(), 224));
			}
			
		} catch (final Exception e) {
			//_log.error(e.getLocalizedMessage(), e);
			
		} finally {
			this.over();
		}
	}

	@Override
	public String getType() {
		return this.getClass().getSimpleName();
	}
}
