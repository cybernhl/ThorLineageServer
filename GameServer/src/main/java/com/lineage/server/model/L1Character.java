package com.lineage.server.model;

import static com.lineage.server.model.skill.L1SkillId.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

import com.lineage.server.serverpackets.*;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.lineage.config.ConfigOther;
import com.lineage.server.datatables.QuestMapTable;
import com.lineage.server.model.Instance.L1DollInstance;
import com.lineage.server.model.Instance.L1FollowerInstance;
import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1MonsterInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.Instance.L1PetInstance;
import com.lineage.server.model.Instance.L1SummonInstance;
import com.lineage.server.model.map.L1Map;
import com.lineage.server.model.poison.L1Poison;
import com.lineage.server.model.skill.L1SkillTimer;
import com.lineage.server.model.skill.L1SkillTimerCreator;
import com.lineage.server.timecontroller.server.ServerWarExecutor;
import com.lineage.server.types.Point;
import com.lineage.server.utils.RangeInt;
import com.lineage.server.world.World;

/**
 * L1Character
 * @author daien
 *
 */
public class L1Character extends L1Object {

	private static final Log _log = LogFactory.getLog(L1Character.class);

	private static final long serialVersionUID = 1L;

	// 角色狀態旗標零件（實體拆解第一百輪抽出）；舊方法轉呼叫，外部介面不變。
	private final CharacterStatusFlagState _statusFlagState = new CharacterStatusFlagState();

	// 角色清單零件（實體拆解第八十四輪抽出）；舊方法轉呼叫，外部介面不變。
	private final CharacterListState _listState = new CharacterListState();
	
	
	

	public L1Character() {
	}

	public final HashMap<Integer, L1SkillTimer> getSkillEffects() {
		return this._listState.getSkillEffects();
	}
	/**
	 * 物件復活
	 *
	 * @param hp
	 *            復活後的HP
	 */
	public void resurrect(int hp) {
		try {
			if (!isDead()) {
				return;
			}
			if (hp <= 0) {
				hp = 1;
			}
			// 設置為未死亡
			setDead(false);
			// 設置HP
			setCurrentHp(hp);
			// 設置狀態
			setStatus(0);
			// 解除變身
			L1PolyMorph.undoPoly(this);
			
			// 重新認識物件
			for (final L1PcInstance pc : World.get().getRecognizePlayer(this)) {
				pc.sendPackets(new S_RemoveObject(this));
				pc.removeKnownObject(this);
				pc.updateObject();
			}
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
	}
	
	

    /**
     * 是否被攻擊
     * 
     * @return 是否被攻擊
     */
    public int getgongji() {
        return this._statusFlagState.getGongji();
    }

    /**
     * 是否被攻擊
     * 
     * @param i
     */
    // 特殊處理場合（送信等）
    public void setgongji(final int i) {
        this._statusFlagState.setGongji(i);
    }

	// 目前 HP/MP 零件（實體拆解第九十三輪抽出，含 HP 廣播快取）；舊方法轉呼叫，外部介面不變。
	private final CharacterCurrentHpMpState _currentHpMpState = new CharacterCurrentHpMpState();

	/**
	 * 發送該物件可見HP
	 * @param pc
	 */
	public void broadcastPacketHP(L1PcInstance pc) {
		try {
			// 副本ID相等 必須在這方法之前先判斷
			// 記錄HP不相等於 目前HP
			if (this._currentHpMpState.getSecHp() != getCurrentHp()) {
				this._currentHpMpState.setSecHp(getCurrentHp());
				pc.sendPackets(new S_HPMeter(this));
			}
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
	}
	public void broadcastPacket(ServerBasePacket packet) {

		ArrayList<?> objs = World.get().getVisiblePlayer(this);
		  try {
		     L1PcInstance pc = null;
		     for (int i = 0; i < objs.size(); i++) {
		         pc = (L1PcInstance)objs.get(i);
		 
		     if ((pc.getMapId() < 16384) || (pc.getMapId() > 25088) || (pc.getInnKeyId() == getInnKeyId()))
		          pc.sendPackets(packet);
		     	}
		     } catch (Exception e) {
		       _log.error(e.getLocalizedMessage(), e);
		     } finally {
		       objs.clear();
		       objs = null;
		     }
		   }
	

	/**
	 * 現在的HP
	 *
	 * @return 現在HP
	 */
	public int getCurrentHp() {
		return this._currentHpMpState.getCurrentHp();
	}

	/**
	 * 設置新HP
	 *
	 * @param i
	 */
	// 特殊處理場合（送信等）
	public void setCurrentHp(final int i) {
		this._currentHpMpState.setCurrentHp(i, getMaxHp());
	}

	/**
	 * 設置登場物件HP
	 *
	 * @param i
	 */
	public void setCurrentHpDirect(final int i) {
		this._currentHpMpState.setCurrentHpDirect(i);
	}


	/**
	 * 現在的MP
	 *
	 * @return 現在MP
	 */
	public int getCurrentMp() {
		return this._currentHpMpState.getCurrentMp();
	}

	/**
	 * 設置新MP
	 *
	 * @param i
	 */
	public void setCurrentMp(final int i) {
		this._currentHpMpState.setCurrentMp(i, getMaxMp());
	}

	/**
	 * 設置登場物件MP
	 *
	 * @param i
	 */
	public void setCurrentMpDirect(final int i) {
		this._currentHpMpState.setCurrentMpDirect(i);
	}

	/**
	 * 是否為睡眠狀態
	 *
	 * @return true:麻痺狀態 false:無
	 */
	public boolean isSleeped() {
		return this._statusFlagState.isSleeped();
	}

	/**
	 * 是否為睡眠狀態
	 *
	 * @param sleeped true:睡眠狀態 false:無
	 */
	public void setSleeped(final boolean sleeped) {
		this._statusFlagState.setSleeped(sleeped);
	}

	/**
	 * 無法攻擊/使用道具/技能/回城的狀態
	 *
	 * @return true:狀態中 false:無
	 */
	public boolean isParalyzedX() {
		// 冰矛圍籬
		if (hasSkillEffect(ICE_LANCE)) {
			return true;
		}
		// 冰雪颶風
		if (hasSkillEffect(FREEZING_BLIZZARD)) {
			return true;
		}
		// 大地屏障
		if (hasSkillEffect(EARTH_BIND)) {
			return true;
		}
		// 衝擊之暈
		if (hasSkillEffect(SHOCK_STUN)) {
			return true;
		}
		// 木乃伊的詛咒
		if (hasSkillEffect(CURSE_PARALYZE)) {
			return true;
		}
		return false;
	}
	
	private int _innKeyId;
	


	/**
	 * 是否為麻痺狀態
	 *
	 * @return true:麻痺狀態 false:無
	 */
	public boolean isParalyzed() {
		return this._statusFlagState.isParalyzed();
	}

	/**
	 * 設定麻痺狀態
	 *
	 * @param paralyzed true:麻痺狀態 false:無
	 */
	public void setParalyzed(final boolean paralyzed) {
		this._statusFlagState.setParalyzed(paralyzed);
	}

	L1Paralysis _paralysis;

	public L1Paralysis getParalysis() {
		return this._paralysis;
	}

	public void setParalaysis(final L1Paralysis p) {
		this._paralysis = p;
	}

	public void cureParalaysis() {
		if (this._paralysis != null) {
			this._paralysis.cure();
		}
	}

	/**
	 * 該物件全部可見範圍封包發送(不包含自己)
	 * @param packet 封包
	 */
	public void broadcastPacketAll(final OpcodesServer packet) {
		try {
			for (final L1PcInstance pc : World.get().getVisiblePlayer(this)) {
				// 副本ID相等
				if (pc.get_showId() == this.get_showId()) {
					// 旅館內判斷
					if (pc.getMapId() < 16384 || pc.getMapId() > 25088 || pc.getInnKeyId() == this.getInnKeyId())
					pc.sendPackets(packet);
				}
			}
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
	}

	/**
	 * 該物件指定範圍封包發送(範圍10)
	 * @param packet 封包
	 */
	public void broadcastPacketX10(final OpcodesServer packet) {
		try {
			for (final L1PcInstance pc : World.get().getVisiblePlayer(this, 10)) {
				// 副本ID相等
				if (pc.get_showId() == this.get_showId()) {
					if (pc.getMapId() < 16384 || pc.getMapId() > 25088 || pc.getInnKeyId() == this.getInnKeyId())
					pc.sendPackets(packet);
				}
			}
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
	}

	/**
	 * 該物件指定範圍封包發送(範圍8)
	 * @param packet 封包
	 */
	public void broadcastPacketX8(final OpcodesServer packet) {
		try {
			for (final L1PcInstance pc : World.get().getVisiblePlayer(this, 8)) {
				// 副本ID相等
				if (pc.get_showId() == this.get_showId()) {
					if (pc.getMapId() < 16384 || pc.getMapId() > 25088 || pc.getInnKeyId() == this.getInnKeyId())
					pc.sendPackets(packet);
				}
			}
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
	}

	/**
	 * 該物件指定範圍封包發送(指定範圍)
	 * @param packet 封包
	 * @param r 指定範圍
	 */
	public void broadcastPacketXR(final OpcodesServer packet, final int r) {
		try {
			for (final L1PcInstance pc : World.get().getVisiblePlayer(this, r)) {
				// 副本ID相等
				if (pc.get_showId() == this.get_showId()) {
					// 旅館內判斷
					if (pc.getMapId() < 16384 || pc.getMapId() > 25088 || pc.getInnKeyId() == this.getInnKeyId())
					pc.sendPackets(packet);
				}
			}
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
	}

	/**
	 * 該物件50格範圍封包發送
	 * @param packet 封包
	 */
	public void wideBroadcastPacket(final ServerBasePacket packet) {
		for (final L1PcInstance pc : World.get().getVisiblePlayer(this, 50)) {
			// 副本ID相等
			if (pc.get_showId() == this.get_showId()) {
				pc.sendPackets(packet);
			}
		}
	}

	/**
	 * 該物件可見範圍封包發送, (指定物件)
	 * @param packet 封包
	 * @param target 指定物件
	 */
	public void broadcastPacketExceptTargetSight(final ServerBasePacket packet, final L1Character target) {
		boolean isX8 = false;
		// 檢查城堡戰爭狀態
		if (ServerWarExecutor.get().checkCastleWar() > 0) {
			isX8 = true;;
		}
		if (isX8) {
			for (final L1PcInstance tgpc : World.get().getVisiblePlayerExceptTargetSight(this, target, 8)) {
				tgpc.sendPackets(packet);
			}
			
		} else {
			for (final L1PcInstance tgpc : World.get().getVisiblePlayerExceptTargetSight(this, target)) {
				tgpc.sendPackets(packet);
			}
		}
	}

	// 正向
	protected static final byte HEADING_TABLE_X[] = { 0, 1, 1, 1, 0, -1, -1, -1 };
	protected static final byte HEADING_TABLE_Y[] = { -1, -1, 0, 1, 1, 1, 0, -1 };

	/**
	 * 正面座標返。
	 *
	 * @return 正面座標
	 */
	public int[] getFrontLoc() {
		final int[] loc = new int[2];
		int x = this.getX();
		int y = this.getY();
		final int heading = this.getHeading();

		x += HEADING_TABLE_X[heading];
		y += HEADING_TABLE_Y[heading];

		loc[0] = x;
		loc[1] = y;
		return loc;
	}

	/**
	 * 指定座標對硬的面向
	 *
	 * @param tx 座標 X值
	 * @param ty 座標 Y值
	 * @return 指定座標對硬的面向
	 */
	public int targetDirection(final int tx, final int ty) {

		final float dis_x = Math.abs(this.getX() - tx); // X點方向距離
		final float dis_y = Math.abs(this.getY() - ty); // Y點方向距離
		final float dis = Math.max(dis_x, dis_y); // 取回2者最大質
		if (dis == 0) {
			return this.getHeading(); // 距離為0表示不須改變面向
		}
		final int avg_x = (int) Math.floor((dis_x / dis) + 0.59f); // 上下左右優先丸
		final int avg_y = (int) Math.floor((dis_y / dis) + 0.59f); // 上下左右優先丸

		int dir_x = 0;
		int dir_y = 0;
		if (this.getX() < tx) {
			dir_x = 1;
		}
		if (this.getX() > tx) {
			dir_x = -1;
		}
		if (this.getY() < ty) {
			dir_y = 1;
		}
		if (this.getY() > ty) {
			dir_y = -1;
		}

		if (avg_x == 0) {
			dir_x = 0;
		}
		if (avg_y == 0) {
			dir_y = 0;
		}

		switch (dir_x) {
		case -1:
			switch (dir_y) {
			case -1:
				return 7; // 左
			case 0:
				return 6; // 左下
			case 1:
				return 5; // 下
			}
			break;
		case 0:
			switch (dir_y) {
			case -1:
				return 0; // 左上
			case 1:
				return 4; // 右下
			}
			break;
		case 1:
			switch (dir_y) {
			case -1:
				return 1; // 上
			case 0:
				return 2; // 右上
			case 1:
				return 3; // 右
			}
			break;
		}
		return this.getHeading(); // 。
	}

	/**
	 * 指定座標直線上、障害物存在**返。
	 *
	 * @param tx
	 *            座標X值
	 * @param ty
	 *            座標Y值
	 * @return 障害物無true、false返。
	 */
	public boolean glanceCheck(final int tx, final int ty) {
		final L1Map map = getMap();
		int chx = getX();
		int chy = getY();
		//final int arw = 0;
		
		for (int i = 0; i < 30; i++) {
			if (((chx == tx) && (chy == ty)) || (((chx + 1) == tx) && ((chy - 1) == ty))
					|| (((chx + 1) == tx) && (chy == ty)) || (((chx + 1) == tx) && ((chy + 1) == ty))
					|| ((chx == tx) && ((chy + 1) == ty)) || (((chx - 1) == tx) && ((chy + 1) == ty))
					|| (((chx - 1) == tx) && (chy == ty)) || (((chx - 1) == tx) && ((chy - 1) == ty))
					|| ((chx == tx) && ((chy - 1) == ty))) {
				break;

			} else {
				int th = targetDirection(tx, ty);
				if (!map.isArrowPassable(chx, chy, th)) {
					return false;
				}
				if (chx < tx) {
					if (chy == ty) {
						chx++;
						
					} else if (chy > ty) {
						chx++;
						chy--;

					} else if (chy < ty) {
						chx++;
						chy++;

					}
					
				} else if (chx == tx) {
					if (chy < ty) {
						chy++;

					} else if (chy > ty) {
						chy--;
					}
					
				} else if (chx > tx) {
					if (chy == ty) {
						chx--;

					} else if (chy < ty) {
						chx--;
						chy++;

					} else if (chy > ty) {
						chx--;
						chy--;
					}
				}
			}
		}
		return true;
	}

	/**
	 * 指定座標攻擊可能返。
	 *
	 * @param x
	 *            座標X值。
	 * @param y
	 *            座標Y值。
	 * @param range
	 *            攻擊可能範圍(數)
	 * @return 攻擊可能true,不可能false
	 */
	public boolean isAttackPosition(final int x, final int y, final int range) {
		if (range >= 7) {// 遠隔武器（７以上場合斜考慮畫面外出)
			if (getLocation().getTileDistance(new Point(x, y)) > range) {
				return false;
			}

		} else {// 近接武器
			if (getLocation().getTileLineDistance(new Point(x, y)) > range) {
				return false;
			}
		}
		return this.glanceCheck(x, y);
	}

	/**
	 * 傳回背包資料
	 *
	 * @return L1Inventory
	 */
	public L1Inventory getInventory() {
		return null;
	}

	/**
	 * 、新效果追加。
	 *
	 * @param skillId
	 *            追加效果ID。
	 * @param timeMillis
	 *            追加效果持續時間。無限場合0。
	 */
	private void addSkillEffect(final int skillId, final int timeMillis) {
		L1SkillTimer timer = null;
		if (timeMillis > 0) {
			timer = L1SkillTimerCreator.create(this, skillId, timeMillis);
			timer.begin();
		}
		this._listState.getSkillEffects().put(skillId, timer);
	}

	/**
	 * 、效果設定。<br>
	 * 重複場合、新效果追加。<br>
	 * 重複場合、殘效果時間效果時間長方優先設定。
	 *
	 * @param skillId
	 *            設定效果ID。
	 * @param timeMillis 效果時間(單位:毫秒)
	 */
	public void setSkillEffect(final int skillId, final int timeMillis) {
		//System.out.println(skillId + "/" + timeMillis);
		if (hasSkillEffect(skillId)) {
			final int remainingTimeMills = getSkillEffectTimeSec(skillId) * 1000;

			// 殘時間有限、效果時間方長無限場合上書。
			if ((remainingTimeMills >= 0)
					&& ((remainingTimeMills < timeMillis) || (timeMillis == 0))) {
				killSkillEffectTimer(skillId);
				addSkillEffect(skillId, timeMillis);
			}
			
		} else {
			addSkillEffect(skillId, timeMillis);
		}
	}

	/**
	 * 技能效果結束
	 *
	 * @param skillId 技能編號
	 */
	public void removeSkillEffect(final int skillId) {
		final L1SkillTimer timer = this._listState.getSkillEffects().remove(skillId);
		if (timer != null) {
			timer.end();
		}
	}
	/**
	 * 刪除全部技能效果
	 */
	public void clearAllSkill() {
		for (final L1SkillTimer timer : this._listState.getSkillEffects().values()) {
			if (timer != null) {
				timer.end();
			}
		}
		this._listState.getSkillEffects().clear();
	}
	
	/**
	 * 指定技能效果消除
	 *
	 * @param skillId 技能編號
	 */
	public void killSkillEffectTimer(final int skillId) {
		final L1SkillTimer timer = this._listState.getSkillEffects().remove(skillId);
		if (timer != null) {
			timer.kill();
		}
	}

	/**
	 * 刪除全部技能效果
	 */
	public void clearSkillEffectTimer() {
		for (final L1SkillTimer timer : this._listState.getSkillEffects().values()) {
			if (timer != null) {
				timer.kill();
			}
		}
		this._listState.getSkillEffects().clear();
	}

	/**
	 * 是否有該技能效果
	 *
	 * @param skillId
	 * @return 有true 無false。
	 */
	public boolean hasSkillEffect(final int skillId) {
		return this._listState.getSkillEffects().containsKey(skillId);
	}
	
	/**
	 * 該物件目前具有的技能編號
	 * @return
	 */
	public Set<Integer> getSkillEffect() {
		return this._listState.getSkillEffects().keySet();
	}
	
	/**
	 * 該物件目前具有技能狀態
	 * @return true:沒有 false:有
	 */
	public boolean getSkillisEmpty() {
		return this._listState.getSkillEffects().isEmpty();
	}

	/**
	 * 技能效果剩餘時間
	 *
	 * @param skillId
	 * @return 剩餘秒數 無時間限制傳回-1
	 */
	public int getSkillEffectTimeSec(final int skillId) {
		final L1SkillTimer timer = this._listState.getSkillEffects().get(skillId);
		if (timer == null) {
			return -1;
		}
		return timer.getRemainingTime();
	}


	/**
	 * 設定技能施放延遲中
	 * @param flag true:是 false:否
	 */
	public void setSkillDelay(final boolean flag) {
		this._statusFlagState.setSkillDelay(flag);
	}

	/**
	 * 是否在技能施放延遲中
	 * @return true:是 false:否
	 */
	public boolean isSkillDelay() {
		return this._statusFlagState.isSkillDelay();
	}

	/**
	 * 物件使用延遲編號設置
	 *
	 * @param delayId 延遲編號
	 * @param timer 時間(毫秒)
	 */
	public void addItemDelay(final int delayId, final L1ItemDelay.ItemDelayTimer timer) {
		this._listState.getItemDelay().put(delayId, timer);
	}

	/**
	 * 物件使用延遲編號移除
	 *
	 * @param delayId 延遲編號
	 */
	public void removeItemDelay(final int delayId) {
		this._listState.getItemDelay().remove(delayId);
	}

	/**
	 * 是否為延遲使用的物件
	 *
	 * @param delayId 延遲編號
	 * @return  true:是 false:否
	 */
	public boolean hasItemDelay(final int delayId) {
		return this._listState.getItemDelay().containsKey(delayId);
	}

	/**
	 * 是否為延遲使用的物件
	 *
	 * @param delayId 延遲編號
	 * @return 物件延遲設置
	 */
	public L1ItemDelay.ItemDelayTimer getItemDelayTimer(final int delayId) {
		return this._listState.getItemDelay().get(delayId);
	}

	/**
	 * 加入寵物清單
	 *
	 * @param npc 
	 */
	public void addPet(final L1NpcInstance npc) {
		this._listState.getPetList().put(npc.getId(), npc);
		// 加入寵物控制介面
		sendPetCtrlMenu(npc, true);
	}

	/**
	 * 移除寵物清單
	 *
	 * @param npc 
	 */
	public void removePet(final L1NpcInstance npc) {
		this._listState.getPetList().remove(npc.getId());
		// 移除寵物控制介面
		sendPetCtrlMenu(npc, false);
	}

	/**
	 * 傳回寵物控制清單
	 *
	 * @return 
	 */
	public Map<Integer, L1NpcInstance> getPetList() {
		return this._listState.getPetList();
	}

	/**
	 * 寵物選單控制
	 * 
	 * @param npc
	 * @param type true:顯示 false:關閉
	 */
	private final void sendPetCtrlMenu(L1NpcInstance npc, boolean type) {
		if (npc instanceof L1PetInstance) {
			L1PetInstance pet = (L1PetInstance) npc;
			L1Character cha = pet.getMaster();
			
			if (cha instanceof L1PcInstance) {
				L1PcInstance pc = (L1PcInstance) cha;
				pc.sendPackets(new S_PetCtrlMenu(pc, pet, type));
				
				if (type) {
					pc.sendPackets(new S_HPMeter(pet));
				}
			}
			
		} else if (npc instanceof L1SummonInstance) {
			L1SummonInstance summon = (L1SummonInstance) npc;
			L1Character cha = summon.getMaster();
			
			if (cha instanceof L1PcInstance) {
				L1PcInstance pc = (L1PcInstance) cha;
				pc.sendPackets(new S_PetCtrlMenu(pc, summon, type));
				
				if (type) {
					pc.sendPackets(new S_HPMeter(summon));
				}
			}
		}
	}

	
	/**
	 * 設置娃娃
	 * @param doll
	 */
	public void addDoll(final L1DollInstance doll) {
		this._listState.getDolls().put(doll.getItemObjId(), doll);
	}

	/**
	 * 移除娃娃
	 */
	public void removeDoll(final L1DollInstance doll) {
		this._listState.getDolls().remove(doll.getItemObjId());
	}

	/**
	 * 移除娃娃
	 * @return 
	 */
	public L1DollInstance getDoll(final int key) {
		return this._listState.getDolls().get(key);
	}

	/**
	 * 目前攜帶的娃娃
	 * @return 目前攜帶的娃娃
	 */
	public Map<Integer, L1DollInstance> getDolls() {
		return this._listState.getDolls();
	}

	/**
	 * 加入跟隨者
	 * @param follower 跟隨者
	 */
	public void addFollower(final L1FollowerInstance follower) {
		this._listState.getFollowerList().put(follower.getId(), follower);
	}

	/**
	 * 移除跟隨者
	 * @param follower 跟隨者
	 */
	public void removeFollower(final L1FollowerInstance follower) {
		this._listState.getFollowerList().remove(follower.getId());
	}

	/**
	 * 傳回跟隨者
	 * @return 跟隨者清單
	 */
	public Map<Integer, L1FollowerInstance> getFollowerList() {
		return this._listState.getFollowerList();
	}

	/**
	 * 、毒追加。
	 *
	 * @param poison
	 *            毒表、L1Poison。
	 */
	public void setPoison(final L1Poison poison) {
		this._statusFlagState.setPoison(poison);
	}

	/**
	 * 毒治療。
	 */
	public void curePoison() {
		if (this._statusFlagState.getPoison() == null) {
			return;
		}
		this._statusFlagState.getPoison().cure();
	}

	/**
	 * 毒狀態返。
	 *
	 * @return 毒表、L1Poison。
	 */
	public L1Poison getPoison() {
		return this._statusFlagState.getPoison();
	}

	/**
	 * 毒付加
	 *
	 * @param effectId
	 * @see S_Poison#S_Poison(int, int)
	 */
	public void setPoisonEffect(final int effectId) {
		this.broadcastPacketX8(new S_Poison(this.getId(), effectId));
	}

	/**
	 * 所在位置區域屬性返回
	 * @return 0一般區域 1安全區域 -1戰鬥區域
	 */
	public int getZoneType() {
		if (this.getMap().isSafetyZone(this.getLocation())) {
			return 1;
		} else if (this.getMap().isCombatZone(this.getLocation())) {
			return -1;
		} else { // 
			return 0;
		}
	}
	
	/**
	 * 位於安全區域中
	 * @return
	 */
	public boolean isSafetyZone() {
		if (this.getMap().isSafetyZone(this.getLocation())) {
			return true;
		}
		return false;
	}
	
	/**
	 * 位於戰鬥區域中
	 * @return
	 */
	public boolean isCombatZone() {
		if (this.getMap().isCombatZone(this.getLocation())) {
			return true;
		}
		return false;
	}
	
	/**
	 * 位於一般區域中
	 * @return
	 */
	public boolean isNoneZone() {
		return getZoneType() == 0;
	}

	// 角色基本資料零件（實體拆解第一百零四輪抽出）；舊方法轉呼叫，外部介面不變。
	private final CharacterProfileState _profileState = new CharacterProfileState();

	/**
	 * 保持經驗值返。
	 *
	 * @return 經驗值。
	 */
	public long getExp() {
		return this._profileState.getExp();
	}

	/**
	 * 保持經驗值設定。
	 *
	 * @param exp
	 *            經驗值。
	 */
	public void setExp(final long exp) {
		this._profileState.setExp(exp);
	}

	// ■■■■■■■■■■ L1PcInstance移動 ■■■■■■■■■■
	// 角色認識物件零件（實體拆解第九十二輪抽出）；舊方法轉呼叫，外部介面不變。
	private final CharacterKnownState _knownState = new CharacterKnownState();

	/**
	 * 是否為已認識物件
	 *
	 * @param obj 判斷對像
	 * @return true:是 false:不是
	 */
	public boolean knownsObject(final L1Object obj) {
		return this._knownState.knownsObject(obj);
	}

	/**
	 * 全部認識物件(L1Object)清單
	 *
	 * @return 全部認識物件(L1Object)清單
	 */
	public List<L1Object> getKnownObjects() {
		return this._knownState.getKnownObjects();
	}

	/**
	 * 全部認識物件(PC)清單
	 *
	 * @return 全部認識物件(PC)清單
	 */
	public List<L1PcInstance> getKnownPlayers() {
		return this._knownState.getKnownPlayers();
	}

	/**
	 * 加入已認識物件
	 *
	 * @param obj 加入對像
	 */
	public void addKnownObject(final L1Object obj) {
		this._knownState.addKnownObject(obj);
	}

	/**
	 * 移出已認識物件
	 *
	 * @param obj 移出對像
	 */
	public void removeKnownObject(final L1Object obj) {
		this._knownState.removeKnownObject(obj);
	}

	/**
	 * 全部認識對像移除
	 */
	public void removeAllKnownObjects() {
		this._knownState.removeAllKnownObjects();
	}

	// ■■■■■■■■■■  ■■■■■■■■■■


	public String getName() {
		return this._profileState.getName();
	}

	public void setName(final String s) {
		this._profileState.setName(s);
	}


	public int getLevel() {
		return this._profileState.getLevel();
	}

	public void setLevel(final int level) {
		this._profileState.setLevel(level);
	}

	// 基礎能力零件（實體拆解第七十五輪抽出）；舊方法轉呼叫，外部介面不變。
	private final CharacterBaseStatState _baseStatState = new CharacterBaseStatState();

	/**
	 * 最大HP量
	 * @return
	 */
	public int getMaxHp() {
		return this._baseStatState.getMaxHp();
	}

	/**
	 * 最大HP
	 * @param hp
	 */
	public void setMaxHp(final int hp) {
		this._currentHpMpState.clampToMaxHp(this._baseStatState.setMaxHp(hp));
	}

	/**
	 * 增加(減少)HP上限
	 * @param i
	 */
	public void addMaxHp(final int i) {
		this._currentHpMpState.clampToMaxHp(this._baseStatState.addMaxHp(i));
	}


	/**
	 * 最大MP量
	 * @return
	 */
	public short getMaxMp() {
		return this._baseStatState.getMaxMp();
	}

	/**
	 * 最大MP
	 * @param mp
	 */
	public void setMaxMp(final int mp) {
		this._currentHpMpState.clampToMaxMp(this._baseStatState.setMaxMp(mp));
	}

	/**
	 * 增加(減少)MP上限
	 * @param i
	 */
	public void addMaxMp(final int i) {
		this._currentHpMpState.clampToMaxMp(this._baseStatState.addMaxMp(i));
	}


	public int getAc() {
		return this._baseStatState.getAc();
	}

	public void setAc(final int i) {
		this._baseStatState.setAc(i);
	}

	/**
	 * 增加(減少)防禦力
	 * @param i
	 */
	public void addAc(final int i) {
		this._baseStatState.addAc(i);
	}


	/**
	 * 力量
	 * @return
	 */
	public short getStr() {
		return this._baseStatState.getStr();
	}

	public void setStr(final int i) {
		this._baseStatState.setStr(i);
	}

	/**
	 * 增加(減少)力量
	 * @param i
	 */
	public void addStr(final int i) {
		this._baseStatState.addStr(i);
	}


	/**
	 * 體質
	 * @return
	 */
	public short getCon() {
		return this._baseStatState.getCon();
	}

	public void setCon(final int i) {
		this._baseStatState.setCon(i);
	}

	/**
	 * 增加(減少)體質
	 * @param i
	 */
	public void addCon(final int i) {
		this._baseStatState.addCon(i);
	}


	/**
	 * 敏捷
	 * @return
	 */
	public short getDex() {
		return this._baseStatState.getDex();
	}

	public void setDex(final int i) {
		this._baseStatState.setDex(i);
	}

	/**
	 * 增加(減少)敏捷
	 * @param i
	 */
	public void addDex(final int i) {
		this._baseStatState.addDex(i);
	}


	/**
	 * 魅力
	 * @return
	 */
	public short getCha() {
		return this._baseStatState.getCha();
	}

	public void setCha(final int i) {
		this._baseStatState.setCha(i);
	}

	/**
	 * 增加(減少)魅力
	 * @param i
	 */
	public void addCha(final int i) {
		this._baseStatState.addCha(i);
	}


	/**
	 * 智力
	 * @return
	 */
	public short getInt() {
		return this._baseStatState.getInt();
	}

	public void setInt(final int i) {
		this._baseStatState.setInt(i);
	}

	/**
	 * 增加(減少)智力
	 * @param i
	 */
	public void addInt(final int i) {
		this._baseStatState.addInt(i);
	}


	/**
	 * 精神
	 * @return
	 */
	public short getWis() {
		return this._baseStatState.getWis();
	}

	public void setWis(final int i) {
		this._baseStatState.setWis(i);
	}
	
	/*      */   public int getInnKeyId() {
		/* 1740 */     return this._innKeyId;
		/*      */   }
		/*      */ 
		/*      */   public void setInnKeyId(int i) {
		/* 1744 */     this._innKeyId = i;
		/*      */   }

	/**
	 * 增加(減少)精神
	 * @param i
	 */
	public void addWis(final int i) {
		this._baseStatState.addWis(i);
	}


	// 元素抗性零件（實體拆解第七十二輪抽出）；舊方法轉呼叫，外部介面不變。
	private final CharacterElementalResistState _elementalResistState = new CharacterElementalResistState();

	/**
	 * 風屬性
	 * @return
	 */
	public int getWind() {
		return this._elementalResistState.getWind();
	} // 使用

	/**
	 * 增加(減少)風屬性
	 * @param i
	 */
	public void addWind(final int i) {
		this._elementalResistState.addWind(i);
	}


	/**
	 * 水屬性
	 * @return
	 */
	public int getWater() {
		return this._elementalResistState.getWater();
	} // 使用

	/**
	 * 增加(減少)水屬性
	 * @param i
	 */
	public void addWater(final int i) {
		this._elementalResistState.addWater(i);
	}


	/**
	 * 火屬性
	 * @return
	 */
	public int getFire() {
		return this._elementalResistState.getFire();
	} // 使用

	/**
	 * 增加(減少)火屬性
	 * @param i
	 */
	public void addFire(final int i) {
		this._elementalResistState.addFire(i);
	}


	/**
	 * 地屬性
	 * @return
	 */
	public int getEarth() {
		return this._elementalResistState.getEarth();
	} // 使用

	/**
	 * 增加(減少)地屬性
	 * @param i
	 */
	public void addEarth(final int i) {
		this._elementalResistState.addEarth(i);
	}


	public int getAddAttrKind() {
		return this._elementalResistState.getAddAttrKind();
	}

	public void setAddAttrKind(final int i) {
		this._elementalResistState.setAddAttrKind(i);
	}

	// 暈眩耐性

	// 狀態抗性零件（實體拆解第七十三輪抽出）；舊方法轉呼叫，外部介面不變。
	private final CharacterRegistState _registState = new CharacterRegistState();

	/**
	 * 暈眩耐性
	 * @return
	 */
	public int getRegistStun() {
		return this._registState.getRegistStun();
	} // 使用

	/**
	 * 暈眩耐性
	 * @param i
	 */
	public void addRegistStun(final int i) {
		this._registState.addRegistStun(i);
	}

	// 石化耐性

	/**
	 * 石化耐性
	 * @return
	 */
	public int getRegistStone() {
		return this._registState.getRegistStone();
	}

	/**
	 * 石化耐性
	 * @param i
	 */
	public void addRegistStone(final int i) {
		this._registState.addRegistStone(i);
	}

	// 睡眠耐性

	/**
	 * 睡眠耐性
	 * @return
	 */
	public int getRegistSleep() {
		return this._registState.getRegistSleep();
	}

	/**
	 * 睡眠耐性
	 * @param i
	 */
	public void addRegistSleep(final int i) {
		this._registState.addRegistSleep(i);
	}

	// 凍結耐性

	/**
	 * 寒冰耐性
	 * @return
	 */
	public int getRegistFreeze() {
		return this._registState.getRegistFreeze();
	}

	/**
	 * 寒冰耐性
	 * @param i
	 */
	public void add_regist_freeze(final int i) {
		this._registState.add_regist_freeze(i);
	}

	// 支撐耐性

	/**
	 * 支撐耐性
	 * @return
	 */
	public int getRegistSustain() {
		return this._registState.getRegistSustain();
	}

	/**
	 * 支撐耐性
	 * @param i
	 */
	public void addRegistSustain(final int i) {
		this._registState.addRegistSustain(i);
	}

	// 暗黑耐性

	/**
	 * 暗黑耐性
	 * @return
	 */
	public int getRegistBlind() {
		return this._registState.getRegistBlind();
	}
	
	/**
	 * 暗黑耐性
	 * @param i
	 */
	public void addRegistBlind(final int i) {
		this._registState.addRegistBlind(i);
	}

	// 戰鬥修正零件（實體拆解第七十四輪抽出）；舊方法轉呼叫，外部介面不變。
	private final CharacterCombatModifierState _combatModifierState = new CharacterCombatModifierState();

	public final double getChit() {
		return this._combatModifierState.getChit();
	}
	public final void addChit(final double add) {
		this._combatModifierState.addChit(add);
	}


	/**
	 * 傷害增加
	 * @return
	 */
	public int getDmgup() {
		return this._combatModifierState.getDmgup();
	} // 使用

	/**
	 * 傷害增加
	 * @param i
	 */
	public void addDmgup(final int i) {
		this._combatModifierState.addDmgup(i);
	}


	/**
	 * 遠距離傷害增加
	 * @return
	 */
	public int getBowDmgup() {
		return this._combatModifierState.getBowDmgup();
	} // 使用

	/**
	 * 遠距離傷害增加
	 * @param i
	 */
	public void addBowDmgup(final int i) {
		this._combatModifierState.addBowDmgup(i);
	}


	/**
	 * 命中增加
	 * @return
	 */
	public int getHitup() {
		return this._combatModifierState.getHitup();
	} // 使用

	/**
	 * 命中增加
	 * @param i
	 */
	public void addHitup(final int i) {
		this._combatModifierState.addHitup(i);
	}


	/**
	 * 遠距離命中增加
	 * @return
	 */
	public int getBowHitup() {
		return this._combatModifierState.getBowHitup();
	} // 使用

	/**
	 * 遠距離命中增加
	 * @param i
	 */
	public void addBowHitup(final int i) {
		this._combatModifierState.addBowHitup(i);
	}


	/**
	 * 魔防
	 * @return
	 */
	public int getMr() {
		if (this.hasSkillEffect(ERASE_MAGIC) == true) {// 魔法消除
			return this._combatModifierState.getMr() >> 2;// / 4;
		} else {
			return this._combatModifierState.getMr();
		}
	} // 使用

	public int getTrueMr() {
		return this._combatModifierState.getTrueMr();
	} // 

	/**
	 * 魔防
	 * @param i
	 */
	public void addMr(final int i) {
		this._combatModifierState.addMr(i);
	}


	/**
	 * 魔功
	 * @return
	 */
	public int getSp() {
		return this.getTrueSp() + this._combatModifierState.getSpAdd();
	}

	/**
	 * 魔功
	 * @return
	 */
	public int getTrueSp() {
		return this.getMagicLevel() + this.getMagicBonus();
	}

	/**
	 * 增加魔功
	 * @param i
	 */
	public void addSp(final int i) {
		this._combatModifierState.addSp(i);
	}

	private boolean _isDead; // 死亡狀態

	/**
	 * 死亡狀態
	 * @return
	 */
	public boolean isDead() {
		return this._isDead;
	}

	/**
	 * 死亡狀態
	 * @param flag
	 */
	public void setDead(final boolean flag) {
		this._isDead = flag;
	}

	private int _status; // 初始化狀態

	/**
	 * 初始化狀態
	 * @return
	 */
	public int getStatus() {
		return this._status;
	}

	/**
	 * 初始化狀態
	 * @param i
	 */
	public void setStatus(final int i) {
		this._status = i;
	}


	/**
	 * 封號
	 * @return
	 */
	public String getTitle() {
		return this._profileState.getTitle();
	}

	/**
	 * 封號
	 * @param s
	 */
	public void setTitle(final String s) {
		this._profileState.setTitle(s);
	}

	// 正義值/面向零件（實體拆解第八十二輪抽出）；舊方法轉呼叫，外部介面不變。
	private final CharacterLawfulHeadingState _lawfulHeadingState = new CharacterLawfulHeadingState();

	/**
	 * 傳回正義質
	 * @return
	 */
	public int getLawful() {
		return this._lawfulHeadingState.getLawful();
	}

	/**
	 * 設定正義質
	 * @param i
	 */
	public void setLawful(final int i) {
		this._lawfulHeadingState.setLawful(i);
		if (this instanceof L1PetInstance) {
			final L1PetInstance pet = (L1PetInstance) this;
			if (pet.getMaster() != null) {
				final L1PcInstance pc = ((L1PcInstance) pet.getMaster());
				pc.sendPacketsAll(new S_Lawful(pet));
			}
		}
	}

	public synchronized void addLawful(final int i) {
		this._lawfulHeadingState.addLawful(i);
		if (this instanceof L1PetInstance) {
			final L1PetInstance pet = (L1PetInstance) this;
			if (pet.getMaster() != null) {
				final L1PcInstance pc = ((L1PcInstance) pet.getMaster());
				pc.sendPacketsAll(new S_Lawful(pet));
			}
		}
		if (this instanceof L1PcInstance) {
			final L1PcInstance pc = (L1PcInstance) this;
			pc.sendPacketsAll(new S_Lawful(pc));
		}
	}


	/**
	 * 面向
	 * @return 0:左上 1:上 2:右上 3:右 4:右下 5:下 6:左下 7:左
	 */
	public int getHeading() {
		return this._lawfulHeadingState.getHeading();
	}

	/**
	 * 面向
	 * @param i 0:左上 1:上 2:右上 3:右 4:右下 5:下 6:左下 7:左
	 */
	public void setHeading(final int i) {
		this._lawfulHeadingState.setHeading(i);
	}

	// 速度/外型/亮度零件（實體拆解第八十三輪抽出）；舊方法轉呼叫，外部介面不變。
	private final CharacterSpeedGfxState _speedGfxState = new CharacterSpeedGfxState();

	/**
	 * 移動加速狀態(綠水)
	 * @return 0:無 1:加速 2:緩速
	 */
	public int getMoveSpeed() {
		return this._speedGfxState.getMoveSpeed();
	}

	/**
	 * 移動加速狀態(綠水)
	 * @param i 0:無 1:加速 2:緩速
	 */
	public void setMoveSpeed(final int i) {
		this._speedGfxState.setMoveSpeed(i);
	}


	/**
	 * 攻擊加速狀態(勇水)
	 * @return 0:無 1:勇水 5:強化勇水
	 */
	public int getBraveSpeed() {
		return this._speedGfxState.getBraveSpeed();
	}

	/**
	 * 攻擊加速狀態(勇水)
	 * @param i 0:無 1:勇水 5:強化勇水
	 */
	public void setBraveSpeed(final int i) {
		this._speedGfxState.setBraveSpeed(i);
	}


	/**
	 * 傳回顯示外型編號
	 * @return
	 */
	public int getTempCharGfx() {
		return this._speedGfxState.getTempCharGfx();
	}

	/**
	 * 設置顯示外型編號
	 * @param i
	 */
	public void setTempCharGfx(final int i) {
		this._speedGfxState.setTempCharGfx(i);
	}


	/**
	 * 傳回原始外型編號
	 * @return
	 */
	public int getGfxId() {
		return this._speedGfxState.getGfxId();
	}

	/**
	 * 設置原始外型編號
	 * @param i
	 */
	public void setGfxId(final int i) {
		this._speedGfxState.setGfxId(i);
	}

	/**
	 * 魔法等級
	 * @return
	 */
	public int getMagicLevel() {
		return this.getLevel() >> 2;// / 4;
	}

	/**
	 * 智力命中魔法追加
	 * @return
	 */
	public int getMagicBonus() {
		switch (this.getInt()) {
		case 0:
		case 1:
		case 2:
		case 3:
		case 4:
		case 5:
			return -2;

		case 6:
		case 7:
		case 8:
			return -1;

		case 9:
		case 10:
		case 11:
			return 0;

		case 12:
		case 13:
		case 14:
			return 1;

		case 15:
		case 16:
		case 17:
			return 2;

		case 18:
			return 3;
		case 19:
			return 4;
		case 20:
			return 5;
		case 21:
			return 6;
		case 22:
			return 7;
		case 23:
			return 8;
		case 24:
			return 9;
		case 25:
		case 26:
		case 27:
			return 10;
		case 28:
		case 29:
		case 30:
			return 11;
		case 31:
		case 32:
		case 33:
			return 12;
		case 34:
		case 35:
		case 36:
			return 13;
		case 37:
		case 38:
		case 39:
			return 14;
		case 40:
		case 41:
		case 42:
		case 43:
			return 15;
		/*case 44:
			return 17;
		case 45:
			return 18;
		case 46:
			return 19;
		case 47:
			return 20;
		case 48:
			return 21;
		case 49:
			return 22;
		case 50:
			return 23;
		case 51:
			return 24;
		case 52:
			return 25;
		case 53:
			return 26;
		case 54:
			return 27;
		case 55:
			return 28;
		case 56:
			return 29;
		case 57:
			return 30;
		case 58:
			return 31;
		case 59:
			return 32;
		case 60:
			return 33;
		case 61:
			return 34;
		case 62:
			return 35;
		case 63:
			return 36;
		case 64:
			return 37;
		case 65:
			return 38;
		case 66:
			return 39;
		case 67:
			return 40;
		case 68:
			return 41;
		case 69:
			return 42;
		case 70:
			return 43;
		case 71:
			return 44;
		case 72:
			return 45;
		case 73:
			return 46;
		case 74:
			return 47;
		case 75:
			return 48;
		case 76:
			return 49;
		case 77:
			return 50;
		case 78:
			return 51;
		case 79:
			return 52;
		case 80:
			return 53;
		case 81:
			return 54;
		case 82:
			return 55;
		case 83:
			return 56;
		case 84:
			return 57;
		case 85:
			return 58;
		case 86:
			return 59;
		case 87:
			return 60;
		case 88:
			return 61;
		case 89:
			return 62;
		case 90:
			return 63;*/
		default:
			return this.getInt() - 28;
		}
	}

	/**
	 * 是否在隱身狀態
	 * @return
	 */
	public boolean isInvisble() {
		return (this.hasSkillEffect(INVISIBILITY) || this.hasSkillEffect(BLIND_HIDING));
	}

	/**
	 * 治療
	 * @param pt 治療質
	 */
	public void healHp(final int pt) {
		this.setCurrentHp(this.getCurrentHp() + pt);
	}


	/**
	 * 保持返。
	 *
	 * @return 。
	 */
	public int getKarma() {
		return this._profileState.getKarma();
	}

	/**
	 * 保持設定。
	 *
	 * @param karma
	 *            。
	 */
	public void setKarma(final int karma) {
		this._profileState.setKarma(karma);
	}

	public void setMr(final int i) {
		this._combatModifierState.setMr(i);
	}

	/**
	 * 光
	 */
	public void turnOnOffLight() {
		int lightSize = 0x00;
		if (this instanceof L1NpcInstance) {
			final L1NpcInstance npc = (L1NpcInstance) this;
			lightSize = npc.getLightSize(); // npc.sql
		}

		for (final L1ItemInstance item : this.getInventory().getItems()) {
			if ((item.getItem().getType2() == 0) && (item.getItem().getType() == 2)) { // light系
				final int itemlightSize = item.getItem().getLightRange();
				if ((itemlightSize != 0) && item.isNowLighting()) {
					if (itemlightSize > lightSize) {
						lightSize = itemlightSize;
					}
				}
			}
		}
		// 照明法術
		if (this.hasSkillEffect(LIGHT)) {
			lightSize = 0x0e;
		}

		// 人物
		if (this instanceof L1PcInstance) {
			if (ConfigOther.LIGHT) {
				lightSize = 0x14;
			}
			final L1PcInstance pc = (L1PcInstance) this;
			pc.sendPackets(new S_Light(pc.getId(), lightSize));
		}
		
		if (!this.isInvisble()) {
			this.broadcastPacketAll(new S_Light(this.getId(), lightSize));
		}

		this.setOwnLightSize(lightSize); // S_OwnCharPack範圍
		this.setChaLightSize(lightSize); // S_OtherCharPack, S_NPCPack範圍
	}


	/**
	 * 物件原始亮度
	 * @return
	 */
	public int getChaLightSize() {
		if (this.isInvisble()) {
			return 0;
		}
		if (ConfigOther.LIGHT) {
			return 14;
		}
		return this._speedGfxState.getChaLightSize();
	}

	/**
	 * 設置原始亮度
	 * @param i
	 */
	public void setChaLightSize(final int i) {
		this._speedGfxState.setChaLightSize(i);
	}


	/**
	 * 傳回附加亮度
	 * @return
	 */
	public int getOwnLightSize() {
		if (this.isInvisble()) {
			return 0;
		}
		if (ConfigOther.LIGHT) {
			return 14;
		}
		return this._speedGfxState.getOwnLightSize();
	}

	/**
	 * 設置附加亮度
	 * @param i
	 */
	public void setOwnLightSize(final int i) {
		this._speedGfxState.setOwnLightSize(i);
	}

	private int _tmp; // 緩存數據

	/**
	 * 傳出 緩存數據
	 * @return the _tmp
	 */
	public int get_tmp() {
		return _tmp;
	}

	/**
	 * 設置 緩存數據
	 * @param tmp 對 _tmp 進行設置
	 */
	public void set_tmp(int tmp) {
		this._tmp = tmp;
	}

	private int _tmp_mr; // 暫存數據(MR)

	/**
	 * 傳出 暫存數據(MR)
	 * @return the _tmp_mr
	 */
	public int get_tmp_mr() {
		return _tmp_mr;
	}

	/**
	 * 設置 暫存數據(MR)
	 * @param tmp 對 _tmp_mr 進行設置
	 */
	public void set_tmp_mr(int tmp) {
		this._tmp_mr = tmp;
	}

	// 閃避率 +
	private int _dodge_up = 0;

	/**
	 * 閃避增加
	 * @return
	 */
	public int get_dodge() {
		return _dodge_up;
	}

	/**
	 * 閃避增加
	 * @param i
	 */
	public void add_dodge(int i) {
		_dodge_up += i;
		if (_dodge_up > 10) {
			_dodge_up = 10;
			
		} else if (_dodge_up < 0){
			_dodge_up = 0;
		}
	}

	// 閃避率 -
	private int _dodge_down = 0;

	/**
	 * 閃避減少
	 * @return
	 */
	public int get_dodge_down() {
		return _dodge_down;
	}

	/**
	 * 閃避減少
	 * @param i
	 */
	public void add_dodge_down(int i) {
		_dodge_down += i;
		if (_dodge_down > 10) {
			_dodge_down = 10;
			
		} else if (_dodge_down < 0){
			_dodge_down = 0;
		}
	}
	
	private int _Bloodletting;

	/**
	 * 傳回被施加施毒術次數
	 * @return
	 */
	public int getBloodletting() {
		return _Bloodletting;
	}

	/**
	 * 設置被施加施毒術次數
	 * @param i
	 */
	public void setBloodletting(final int i) {
		_Bloodletting = i;
	}
	   /**
     * 是否為一般npc.
     * 
     * @return 是則返回true
     */
    public boolean isGeneralNpc() {
        return false;
    }

    /**
     * 該坐標點上是否有物件(不可穿透目標)
     * 
     * @param locx
     *            - 前方坐標x
     * @param locy
     *            - 前方坐標y
     * @return true有 false沒有
     */
    public boolean checkPassable(final int locx, final int locy) {
        boolean isPc = false;
        L1PcInstance pc = null;
        if (this instanceof L1PcInstance) {
            pc = (L1PcInstance) this;
            isPc = true;
        }

        if (isPc) {
            // 是副本專用地圖(不列入判斷的地形)
            if (QuestMapTable.get().isQuestMap(getMapId())) {
                return false;
            }
        }

        // 1格範圍內物件
        final Collection<L1Object> allObj = World.get().getVisibleObjects(this, 1);
        if (allObj.isEmpty()) {
            return false;
        }
        for (final Iterator<L1Object> iter = allObj.iterator(); iter.hasNext();) {
            final L1Object obj = iter.next();
            // 道具
            if (obj instanceof L1ItemInstance) {
                continue;
            }
            if (!(obj instanceof L1Character)) {
                continue;
            }
            final L1Character character = (L1Character) obj;
            // 忽略隱身
            if (character.isInvisble()) {
                continue;
            }

            // 對方是怪物
            if (character instanceof L1MonsterInstance) {
                final L1MonsterInstance mon = (L1MonsterInstance) character;
                if (mon.isDead()) {
                    continue;
                }
                if (mon.getHiddenStatus() == L1NpcInstance.HIDDEN_STATUS_FLY) {
                    continue; // 飛天
                }
                if (mon.getHiddenStatus() == L1NpcInstance.HIDDEN_STATUS_SINK) {
                    continue; // 遁地
                }
                if (mon.getHiddenStatus() == L1NpcInstance.HIDDEN_STATUS_ICE) {
                    continue; // 冰凍(水晶洞)
                }
                if (mon.isInvisble()) {
                    continue;
                }

                if (isPc) { // 己方是玩家、忽略1次以避免誤判頻繁
                    if (pc.isMoveStatus()) {
                        pc.setMoveErrorCount(0);
                    } else {
                        if (pc.getMoveErrorCount() >= 2) {
                            pc.setMoveErrorCount(pc.getMoveErrorCount() - 1);
                            return true;
                        }
                    }

                    if ((mon.getX() == locx) && (mon.getY() == locy) && (mon.getMapId() == getMapId())) {// 其他
                        pc.setMoveErrorCount(pc.getMoveErrorCount() + 1);
                        pc.setMoveStatus(false);
                    } else {
                        pc.setMoveStatus(true);
                    }
                } else { // 己方是非玩家
                    if ((mon.getX() == locx) && (mon.getY() == locy) && (mon.getMapId() == getMapId())) {// 其他
                        return true;
                    }
                }
            }

            // 對方是玩家
            if (character instanceof L1PcInstance) {
                final L1PcInstance tgpc = (L1PcInstance) character;
                if (tgpc.isDead()) { // 忽略死亡
                    continue;
                }
                if (tgpc.isInvisble()) { // 忽略隱身
                    continue;
                }
                if (tgpc.isGmInvis()) {// 忽略GM隱身
                    continue;
                }
                if (tgpc.isGhost()) {// 忽略鬼魂模式
                    continue;
                }
                if ((tgpc.getX() == locx) && (tgpc.getY() == locy) && (tgpc.getMapId() == getMapId())) {// 其他
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 是否在城戰區(戰爭時間內).
     */
    public boolean isWarZone() {
        boolean flag = false;
        for (int i = 1; i < 9; i++) {
            if (ServerWarExecutor.get().isNowWar(i)) {
                final int[] loc = L1CastleLocation.getWarArea(i);
                final int locx1 = loc[0];
                final int locx2 = loc[1];
                final int locy1 = loc[2];
                final int locy2 = loc[3];
                final short mapid = (short) loc[4];
                if (this.getMapId() == mapid) {
                    if (this.getX() >= locx1 && this.getX() <= locx2) {
                        if (this.getY() >= locy1 && this.getY() <= locy2) {
                            flag = true;
                            break;
                        }
                    }
                }
            }
        }
        return flag;
    }
	// 旅館
	private int _innRoomNumber;

	public int getInnRoomNumber() {
		return _innRoomNumber;
	}

	public void setInnRoomNumber(int i) {
		_innRoomNumber = i;
	}
	private boolean _isHall;

	public boolean checkRoomOrHall() {
		return _isHall;
	}

	public void setHall(boolean i) {
		_isHall = i;
	}
}

