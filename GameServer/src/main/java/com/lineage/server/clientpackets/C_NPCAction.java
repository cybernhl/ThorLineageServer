package com.lineage.server.clientpackets;


import java.util.Random;

import com.lineage.server.datatables.*;
import com.lineage.server.datatables.storage.NpcActionStorage;
import com.lineage.server.serverpackets.*;
import com.lineage.server.templates.*;
import com.lineage.server.world.WorldPcShop;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.lineage.echo.ClientExecutor;
import com.lineage.server.model.L1Object;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.Instance.L1PetInstance;
import com.lineage.server.model.Instance.L1SummonInstance;
import com.lineage.server.model.npc.L1NpcHtml;
import com.lineage.server.model.npc.action.L1NpcAction;
import com.lineage.server.world.World;
import com.william.NpcQuest;

/**
 * 要求物件對話視窗結果
 *
 * @author daien
 *
 */
public class C_NPCAction extends ClientBasePacket {

	private static final Log _log = LogFactory.getLog(C_NPCAction.class);

	private static Random _random = new Random();

	public C_NPCAction(final byte[] decrypt, final ClientExecutor client) {
		try {
			// System.out.println("資料載入");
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

			final int objid = this.readD();
			final String s = this.readS();

			// NPC 對話共享變數 context（實體拆解第一百一十輪抽出）；分派順序不變。
			final NpcActionContext ctx = new NpcActionContext();

			L1Npc npctemp = null;
			final L1Object obj = World.get().findObject(objid);
			final L1NpcInstance npcObj = WorldPcShop.get().get(objid);
			if (npcObj != null && npcObj.getShopObjectId() > -1 && npcObj.getNpcId() == 3067888) {
				npctemp = npcObj.getNpcTemplate();
				String s2 = null;
				try {
					if (NpcActionPreDispatch.isBoardClassname(npcObj
							.getNpcTemplate().get_classname())) {
						s2 = this.readS();
					}
				} catch (Exception e) {
				}

				if (NpcActionPreDispatch.handleGuards(pc, objid, s,
						Math.abs(pc.getX() - npcObj.getX()),
						Math.abs(pc.getY() - npcObj.getY()), false)) {
					return;
				}
				if (NpcActionCraftDispatch.handle(pc, npcObj, s, s2, true)) {
					return;
				}
			}
			if (obj == null) {
				_log.error("該OBJID編號的 NPC已經不存在世界中: " + objid);
				return;
			}
			// 命令來自於NPC
			if (obj instanceof L1NpcInstance) {
				final L1NpcInstance tmp = (L1NpcInstance) obj;
				npctemp = tmp.getNpcTemplate();
				String s2 = null;
				try {
					if (NpcActionPreDispatch.isBoardClassname(tmp
							.getNpcTemplate().get_classname())) {
						s2 = this.readS();
					}
				} catch (Exception e) {
				}
				if (obj instanceof L1PetInstance) {
					final L1PetInstance npc = (L1PetInstance) obj;
					pc.getActionPet().action(npc, s);
					return;

				} else if (obj instanceof L1SummonInstance) {
					final L1SummonInstance npc = (L1SummonInstance) obj;
					pc.getActionSummon().action(npc, s);
					return;

				} else {
					final L1NpcInstance npc = (L1NpcInstance) obj;

					if (NpcActionPreDispatch.handleGuards(pc, objid, s,
							Math.abs(pc.getX() - npc.getX()),
							Math.abs(pc.getY() - npc.getY()), true)) {
						return;
					}
					if (NpcActionCraftDispatch.handle(pc, npc, s, s2, false)) {
						return;
					}
				}

				// 命令來自於PC
			} else if (obj instanceof L1PcInstance) {
				final L1PcInstance target = (L1PcInstance) obj;
				target.getAction().action(s, 0);
				return;
			}

			// XML化
			final NpcActionStorage npcActions = NpcActionTable.getInstance();
			final L1NpcAction action = npcActions.get(s, pc, obj);
			if (action != null) {
				final L1NpcHtml result = action.execute(s, pc, obj,
						this.readByte());
				if (result != null) {
					pc.sendPackets(new S_NPCTalkReturn(obj.getId(), result));
				}
				return;
			}

			if (NpcQuest.forNpcQuest(s, pc, (L1NpcInstance) obj,
					((L1NpcInstance) obj).getNpcTemplate().get_npcId(), objid)) {
				ctx.htmlid = "";
				return;
			}

			/*
			 * 其他命令處理
			 */
			// action 字串鏈分段分派（183-186 輪抽出）：段序即原
			// else-if 鏈順序，前段命中後段不評估；RETURN 立即
			// return、HANDLED 落回收尾 html。
			int dispatchResult = NpcActionBasicDispatch.handle(pc, obj,
					client, objid, s, ctx);
			if (dispatchResult == NpcActionBasicDispatch.RETURN) {
				return;
			}
			if (dispatchResult == NpcActionBasicDispatch.NOT_MATCHED) {
				dispatchResult = NpcActionCastleDispatch.handle(pc, obj,
						objid, s, ctx);
			}
			if (dispatchResult == NpcActionBasicDispatch.NOT_MATCHED) {
				dispatchResult = NpcActionHouseDispatch.handle(pc, obj, s,
						ctx);
			}
			if (dispatchResult == NpcActionBasicDispatch.NOT_MATCHED) {
				dispatchResult = NpcActionElfUbDispatch.handle(pc, obj,
						client, s, ctx);
				if (dispatchResult == NpcActionElfUbDispatch.RETURN) {
					return;
				}
			}
			if (dispatchResult == NpcActionBasicDispatch.NOT_MATCHED) {
				NpcActionNpcIdDispatch.handle(pc, obj, s, ctx, client,
						_random);
			}
			if (NpcActionHtmlTail.handle(pc, obj, objid, ctx)) {
				return;
			}

		} catch (final Exception e) {
			// _log.error(e.getLocalizedMessage(), e);

		} finally {
			this.over();
		}
	}

	@Override
	public String getType() {
		return this.getClass().getSimpleName();
	}

}
