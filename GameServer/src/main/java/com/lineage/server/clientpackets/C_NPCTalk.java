package com.lineage.server.clientpackets;

import com.lineage.server.world.WorldPcShop;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.lineage.echo.ClientExecutor;
import com.lineage.server.datatables.NpcActionTable;
import com.lineage.server.datatables.storage.NpcActionStorage;
import com.lineage.server.model.L1Object;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.npc.L1NpcHtml;
import com.lineage.server.model.npc.action.L1NpcAction;
import com.lineage.server.serverpackets.S_NPCTalkReturn;
import com.lineage.server.world.World;

/**
 * 要求物件對話視窗
 *
 * @author daien
 *
 */
public class C_NPCTalk extends ClientBasePacket {

	private static final Log _log = LogFactory.getLog(C_NPCTalk.class);

	public C_NPCTalk(final byte[] decrypt, final ClientExecutor client) {
		try {
			// 資料載入
			this.read(decrypt);

			final L1PcInstance pc = client.getActiveChar();
			
			if (pc.isDead()) { // 死亡
				return;
			}
			
			if (pc.isTeleport()) { // 傳送中
				return;
			}

			if (pc.isPrivateShop()) { // 商店村模式
				return;
			}

			final int objid = this.readD();

			final L1Object obj = World.get().findObject(objid);
			final L1NpcInstance npcObj = WorldPcShop.get().get(objid);

			// 清空全部買入資料
			pc.get_otherList().clear();
			// 解除GM管理狀態
			pc.get_other().set_gmHtml(null);

			if (npcObj != null && npcObj.getShopObjectId() > -1 && npcObj.getNpcId() == 3067888) {
				// 紀錄對話NPC OBJID
				pc.setTempID(objid);

				if (pc.get_craftkey() != null) {
					pc.set_craftkey(null);
					// System.out.println("製作清單OFF");
				}
				// 具有執行項
				if (npcObj.TALK != null) {
					npcObj.TALK.talk(pc, npcObj);
					return;
				}
				final NpcActionStorage npcActions = NpcActionTable.getInstance();
				final L1NpcAction action = npcActions.get(pc, npcObj);
				if (action != null) {
					final L1NpcHtml html = action.execute("", pc, npcObj, new byte[0]);
					if (html != null) {
						pc.sendPackets(new S_NPCTalkReturn(npcObj.getId(), html));
					}
					return;
				}
				npcObj.onTalkAction(pc);
				return;
			}

			if ((obj != null) && (pc != null)) {
				// 紀錄對話NPC OBJID
				pc.setTempID(objid);
				
				if (obj instanceof L1NpcInstance) {
					final L1NpcInstance npc = (L1NpcInstance) obj;
					if (pc.get_craftkey() != null) {
						pc.set_craftkey(null);
						// System.out.println("製作清單OFF");
					}
					// 具有執行項
					if (npc.TALK != null) {
						npc.TALK.talk(pc, npc);
						return;
					}
				}
				final NpcActionStorage npcActions = NpcActionTable.getInstance();
				final L1NpcAction action = npcActions.get(pc, obj);
				if (action != null) {
					final L1NpcHtml html = action.execute("", pc, obj, new byte[0]);
					if (html != null) {
						pc.sendPackets(new S_NPCTalkReturn(obj.getId(), html));
					}
					return;
				}
				obj.onTalkAction(pc);
				
			} else {
				_log.error("指定的OBJID不存在: " + objid);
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
