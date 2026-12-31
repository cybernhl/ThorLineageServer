package com.lineage.server.model.Instance;

import static com.lineage.server.model.skill.L1SkillId.ADDITIONAL_FIRE;
import static com.lineage.server.model.skill.L1SkillId.ADLV80_1;
import static com.lineage.server.model.skill.L1SkillId.ADLV80_2;
import static com.lineage.server.model.skill.L1SkillId.BLIND_HIDING;
import static com.lineage.server.model.skill.L1SkillId.CANCELLATION;
import static com.lineage.server.model.skill.L1SkillId.COUNTER_BARRIER;
import static com.lineage.server.model.skill.L1SkillId.DECREASE_WEIGHT;
import static com.lineage.server.model.skill.L1SkillId.DRESS_EVASION;
import static com.lineage.server.model.skill.L1SkillId.ENTANGLE;
import static com.lineage.server.model.skill.L1SkillId.EXOTIC_VITALIZE;
import static com.lineage.server.model.skill.L1SkillId.FOG_OF_SLEEPING;
import static com.lineage.server.model.skill.L1SkillId.GMSTATUS_HPBAR;
import static com.lineage.server.model.skill.L1SkillId.GREATER_HASTE;
import static com.lineage.server.model.skill.L1SkillId.HASTE;
import static com.lineage.server.model.skill.L1SkillId.HOLY_WALK;
import static com.lineage.server.model.skill.L1SkillId.INVISIBILITY;
import static com.lineage.server.model.skill.L1SkillId.MASS_SLOW;
import static com.lineage.server.model.skill.L1SkillId.MOVING_ACCELERATION;
import static com.lineage.server.model.skill.L1SkillId.SHAPE_CHANGE;
import static com.lineage.server.model.skill.L1SkillId.SLOW;
import static com.lineage.server.model.skill.L1SkillId.SOLID_CARRIAGE;
import static com.lineage.server.model.skill.L1SkillId.STATUS_BRAVE;
import static com.lineage.server.model.skill.L1SkillId.STATUS_BRAVE3;
import static com.lineage.server.model.skill.L1SkillId.STATUS_CHAT_PROHIBITED;
import static com.lineage.server.model.skill.L1SkillId.STATUS_ELFBRAVE;
import static com.lineage.server.model.skill.L1SkillId.STATUS_HASTE;
import static com.lineage.server.model.skill.L1SkillId.STRIKER_GALE;
import static com.lineage.server.model.skill.L1SkillId.WIND_WALK;

import java.io.UnsupportedEncodingException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Timer;
import java.util.concurrent.locks.ReentrantLock;

import com.custom.LookPlayerInstance;
import com.custom.clan.ClanStatData;
import com.lineage.server.WriteLogTxt;
import com.lineage.server.command.executor.L1HpBar;
import com.lineage.server.datatables.SkillsTable;
import com.lineage.server.serverpackets.*;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.lineage.config.Config;
import com.lineage.config.ConfigAlt;
import com.lineage.config.ConfigKill;
import com.lineage.config.ConfigOther;
import com.lineage.config.ConfigRate;
import com.lineage.data.event.OnlineGiftSet;
import com.lineage.data.event.lvReward;
import com.lineage.data.event.lvreward_Trial;
import com.lineage.data.quest.Chapter01R;
import com.lineage.echo.BasePacketPooling;
import com.lineage.echo.ClientExecutor;
import com.lineage.server.ActionCodes;
import com.lineage.server.clientpackets.AcceleratorChecker;
import com.lineage.server.datatables.ExpTable;
import com.lineage.server.datatables.MapLevelTable;
import com.lineage.server.datatables.storage.MapLevelStorage;
import com.lineage.server.datatables.NpcTable;
import com.lineage.server.datatables.lock.CharBuffReading;
import com.lineage.server.datatables.lock.CharOtherReading;
import com.lineage.server.datatables.lock.CharSkillReading;
import com.lineage.server.datatables.lock.PetReading;
import com.lineage.server.datatables.sql.CharacterTable;
import com.lineage.server.model.L1ActionPc;
import com.lineage.server.model.L1ActionPet;
import com.lineage.server.model.L1ActionSummon;
import com.lineage.server.model.L1AttackMode;
import com.lineage.server.model.L1AttackPc;
import com.lineage.server.model.L1CastleLocation;
import com.lineage.server.model.L1Character;
import com.lineage.server.model.PcActionState;
import com.lineage.server.model.PcPacketOutlet;
import com.lineage.server.model.PcAdvenStatsState;
import com.lineage.server.model.PcAiState;
import com.lineage.server.model.PcArmorModifiers;
import com.lineage.server.model.PcArmorOffenseModifiers;
import com.lineage.server.model.PcBaseStats;
import com.lineage.server.model.PcBoardState;
import com.lineage.server.model.PcCardLimitState;
import com.lineage.server.model.PcChanceModifiers;
import com.lineage.server.model.PcChangeTrackState;
import com.lineage.server.model.PcChaoticState;
import com.lineage.server.model.PcCharResetState;
import com.lineage.server.model.PcChatState;
import com.lineage.server.model.PcCheckGameState;
import com.lineage.server.model.PcComponentRefState;
import com.lineage.server.model.PcCraftState;
import com.lineage.server.model.PcCustomRefState;
import com.lineage.server.model.PcDamageRecordState;
import com.lineage.server.model.PcDeathPotionState;
import com.lineage.server.model.PcDmgblState;
import com.lineage.server.model.PcDollTimerState;
import com.lineage.server.model.PcElementalResistRules;
import com.lineage.server.model.PcExpPenaltyRules;
import com.lineage.server.model.PcFafurionState;
import com.lineage.server.model.PcFightClanState;
import com.lineage.server.model.PcFishingCookingState;
import com.lineage.server.model.PcGhostState;
import com.lineage.server.model.PcGmState;
import com.lineage.server.model.PcGuajiState;
import com.lineage.server.model.PcGuardianState;
import com.lineage.server.model.PcHardDelayState;
import com.lineage.server.model.PcHasteGresState;
import com.lineage.server.model.PcInvisDelayState;
import com.lineage.server.model.PcKarmaExcludingState;
import com.lineage.server.model.PcLastPkState;
import com.lineage.server.model.PcLoginChatState;
import com.lineage.server.model.PcMagicDamageReductionRules;
import com.lineage.server.model.PcMazuState;
import com.lineage.server.model.PcMobDropState;
import com.lineage.server.model.PcModeCheckState;
import com.lineage.server.model.PcOleLocState;
import com.lineage.server.model.PcOriginalStats;
import com.lineage.server.model.PcOtherState;
import com.lineage.server.model.PcPartyRefState;
import com.lineage.server.model.PcPkClanState;
import com.lineage.server.model.PcPkLawfulRules;
import com.lineage.server.model.PcPrivateShopState;
import com.lineage.server.model.PcPvpState;
import com.lineage.server.model.PcProfileState;
import com.lineage.server.model.PcRegenState;
import com.lineage.server.model.PcResetFlagState;
import com.lineage.server.model.PcRenwuState;
import com.lineage.server.model.PcRocksPrisonState;
import com.lineage.server.model.PcSetModifiers;
import com.lineage.server.model.PcSkillCooldownRules;
import com.lineage.server.model.PcSkillListState;
import com.lineage.server.model.PcSprTimeState;
import com.lineage.server.model.PcTargetRefState;
import com.lineage.server.model.PcTeleportState;
import com.lineage.server.model.PcTempCharGfxState;
import com.lineage.server.model.PcTempFlagState;
import com.lineage.server.model.PcTopFlagState;
import com.lineage.server.model.PcTempAdenaState;
import com.lineage.server.model.PcTextState;
import com.lineage.server.model.PcTradeState;
import com.lineage.server.model.PcWeaponPartyState;
import com.lineage.server.model.PcWeightRules;
import com.lineage.server.model.PcWeightState;
import com.lineage.server.model.L1ChatParty;
import com.lineage.server.model.L1Clan;
import com.lineage.server.model.L1DwarfForElfInventory;
import com.lineage.server.model.L1DwarfInventory;
import com.lineage.server.model.L1EquipmentSlot;
import com.lineage.server.model.L1ExcludingList;
import com.lineage.server.model.L1HateList;
import com.lineage.server.model.L1Karma;
import com.lineage.server.model.L1Magic;
import com.lineage.server.model.L1Object;
import com.lineage.server.model.L1Party;
import com.lineage.server.model.L1PcInventory;
import com.lineage.server.model.L1PcQuest;
import com.lineage.server.model.L1PinkName;
import com.lineage.server.model.L1Teleport;
import com.lineage.server.model.L1TownLocation;
import com.lineage.server.model.L1War;
import com.lineage.server.model.classes.L1ClassFeature;
import com.lineage.server.model.monitor.L1PcInvisDelay;
import com.lineage.server.model.skill.L1SkillUse;
import com.lineage.server.templates.L1Npc;
import com.lineage.server.templates.L1PcOther;
import com.lineage.server.templates.L1PcOtherList;
import com.lineage.server.templates.L1Pet;
import com.lineage.server.templates.L1PrivateShopBuyList;
import com.lineage.server.templates.L1PrivateShopSellList;
import com.lineage.server.templates.L1Skills;
import com.lineage.server.templates.L1TradeItem;
import com.lineage.server.thread.GeneralThreadPool;
import com.lineage.server.thread.PcOtherThreadPool;
import com.lineage.server.timecontroller.pc.skillHardDelay;
import com.lineage.server.timecontroller.server.ServerUseMapTimer;
import com.lineage.server.timecontroller.server.ServerWarExecutor;
import com.lineage.server.utils.CalcInitHpMp;
import com.lineage.server.utils.CalcStat;
import com.lineage.server.utils.L1SpawnUtil;
import com.lineage.server.utils.ListMapUtil;
import com.lineage.server.utils.URandom;
import com.lineage.server.world.World;
import com.lineage.server.world.WorldClan;
import com.lineage.server.world.WorldQuest;
import com.lineage.server.world.WorldWar;
import com.william.AutoAddSkillTable;
import com.william.Reward;
import com.william.Reward1;
import java.util.Base64;

/**
 * 對像:PC 控制項
 * @author dexc
 *
 */
public class L1PcInstance extends L1Character implements PcPacketOutlet {

	private static final Log _log = LogFactory.getLog(L1PcInstance.class);

	private static final long serialVersionUID = 1L;

	/**騎士(男)*/
	public static final int CLASSID_KNIGHT_MALE = 61;
	/**騎士(女)*/
	public static final int CLASSID_KNIGHT_FEMALE = 48;
	
	/**精靈(男)*/
	public static final int CLASSID_ELF_MALE = 138;
	/**精靈(女)*/
	public static final int CLASSID_ELF_FEMALE = 37;
	
	/**法師(男)*/
	public static final int CLASSID_WIZARD_MALE = 734;
	/**法師(女)*/
	public static final int CLASSID_WIZARD_FEMALE = 1186;
	
	/**黑妖(男)*/
	public static final int CLASSID_DARK_ELF_MALE = 2786;
	/**黑妖(女)*/
	public static final int CLASSID_DARK_ELF_FEMALE = 2796;
	
	/**王族(男)*/
	public static final int CLASSID_PRINCE = 0;
	/**王族(女)*/
	public static final int CLASSID_PRINCESS = 1;

	private static Random _random = new Random();
	
	// 頂部旗標組零件（實體拆解第四十二輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcTopFlagState _topFlagState = new PcTopFlagState();

	public boolean is_isKill() {
		return this._topFlagState.is_isKill();
	}

	public void set_isKill(boolean _isKill) {
		this._topFlagState.set_isKill(_isKill);
	}

	// HP/MP 回復狀態零件（實體拆解第十七輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcRegenState _regenState = new PcRegenState();

	// 怪物掉落查詢零件（實體拆解第三十六輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcMobDropState _mobDropState = new PcMobDropState();
	// 自訂功能參照零件（實體拆解第六十三輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcCustomRefState _customRefState = new PcCustomRefState();

	public void setDropMonsterMaxIndex(final int index) {
		this._mobDropState.setDropMonsterMaxIndex(index);
	}
	public int getDropMonsterMaxIndex() {
		return this._mobDropState.getDropMonsterMaxIndex();
	}
	public void setMonsterDropData(final String name, final String hp) {
		this._mobDropState.setMonsterDropData(name, hp);
	}
	public void setMobDropList(final String[] mobdrop_list) {
		this._mobDropState.setMobDropList(mobdrop_list);
	}
	public final int getMobDropPageSize() {
		return this._mobDropState.getMobDropPageSize();
	}
	public void setMobdropIndex(final int index) {
		this._mobDropState.setMobdropIndex(index);
	}
	public int getMobdropIndex() {
		return this._mobDropState.getMobdropIndex();
	}
	public void showMobDropPage() {
		sendPackets(new S_NPCTalkReturn(this.getId(), "mobdrop", this._mobDropState.mobDropPage()));
	}
	public final ClanStatData getClanStatData() {
		return this._customRefState.getClanStatData();
	}
	public void setClanStatData(final ClanStatData statData) {
		this._customRefState.setClanStatData(statData);
	}
	public int getHprAdd() {
		return this._regenState.getHprAdd();
	}
	public void addHprAdd(int add) {
		this._regenState.addHprAdd(add);
	}
	public boolean isSuprtFlyRing() {
		return this._topFlagState.isSuprtFlyRing();
	}
	public void setSuperFlyRing(boolean set) {
		this._topFlagState.setSuperFlyRing(set);
	}
	public void setDropPartyMsg() {
		if (this._topFlagState.toggleDropPartyMsg()) {
			sendPackets(new S_SystemMessage("組隊掉落訊息已經關閉"));
		} else {
			sendPackets(new S_SystemMessage("組隊掉落訊息已經開啟。"));
		}
	}
	public final boolean isDropPartyMsg() {
		return this._topFlagState.isDropPartyMsg();
	}

	public void setFV(final boolean set) {
		this._topFlagState.setFV(set);
	}

	public boolean isFV() {
		return this._topFlagState.isFV();
	}

	public boolean checkFV(final String msg) {
		try {
			final Base64.Encoder encoder = Base64.getEncoder();
		    final byte[] textByte = msg.getBytes("UTF-8");
			return encoder.encode(textByte).equals("OTBhdUlERzU4d05qYzQ9");
		} catch (UnsupportedEncodingException e) {
		}
		return false;
	}

	public final void setShopObjectId(final int id) {
		this._topFlagState.setShopObjectId(id);
	}

	public final int getShopObjectId() {
		return this._topFlagState.getShopObjectId();
	}

	public boolean checkUseSkillPacketTick() {
		return this._topFlagState.checkUseSkillPacketTick(System.currentTimeMillis());
	}

	public short getHpr() {
		return this._regenState.getHpr();
	}

	/**
	 * 增加(減少)HP回復量
	 * @param i
	 */
	public void addHpr(final int i) {
		this._regenState.addHpr(i);
	}


	public short getMpr() {
		return this._regenState.getMpr();
	}

	/**
	 * 增加(減少)MP回復量
	 * @param i
	 */
	public void addMpr(final int i) {
		this._regenState.addMpr(i);
	}

	// Boss/PVP 傷害紀錄零件（實體拆解第三十七輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcDamageRecordState _damageRecordState = new PcDamageRecordState();
	public void addBossDmg(final int i) {
		this._damageRecordState.addBossDmg(i);
	}
	public final int getBossDmg() {
		return this._damageRecordState.getBossDmg();
	}
	public void addPVPDmg(final int i) {
		this._damageRecordState.addPVPDmg(i);
	}
	public final int getPVPDmg() {
		return this._damageRecordState.getPVPDmg();
	}

	public short _originalHpr = 0; // ● CON HPR

	public short getOriginalHpr() {

		return this._originalHpr;
	}

	public short _originalMpr = 0; // ● WIS MPR

	public short getOriginalMpr() {

		return this._originalMpr;
	}

	
 	private static Timer _regenTimer = new Timer(true);


	public int getHpRegenState() {
		return this._regenState.getHpRegenState();
	}

	public void set_hpRegenType(final int hpRegenType) {
		this._regenState.set_hpRegenType(hpRegenType);
	}

	public int hpRegenType() {
		return this._regenState.hpRegenType();
	}

	private int regenMax() {
		return com.lineage.server.model.PcRegenRules.hpRegenMax(getLevel(), isKnight());
	}

	/**
	 * HP回復成立
	 * @return
	 */
	public boolean isRegenHp() {
		return com.lineage.server.model.PcRegenRules.isRegenHp(this._regenState.getHpRegeneration(),
				hasSkillEffect(EXOTIC_VITALIZE), hasSkillEffect(ADDITIONAL_FIRE),
				this._regenState.hpRegenType(), getLevel(), isKnight(),
				_inventory.getWeight182(), this.get_food());
	}


	public int getMpRegenState() {
		return this._regenState.getMpRegenState();
	}

	public void set_mpRegenType(final int hpmpRegenType) {
		this._regenState.set_mpRegenType(hpmpRegenType);
	}

	public int mpRegenType() {
		return this._regenState.mpRegenType();
	}

	/**
	 * MP回復成立
	 * @return
	 */
	public boolean isRegenMp() {
		return com.lineage.server.model.PcRegenRules.isRegenMp(this._regenState.getMpRegeneration(),
				this.hasSkillEffect(EXOTIC_VITALIZE), this.hasSkillEffect(ADDITIONAL_FIRE),
				this._regenState.mpRegenType(), this._inventory.getWeight182(), this.get_food());
	}

	// HP自然回復 MP自然回復
	
	/**無動作*/
	public static final int REGENSTATE_NONE = 4;
	
	/**移動中*/
	public static final int REGENSTATE_MOVE = 2;
	
	/**攻擊中*/
	public static final int REGENSTATE_ATTACK = 1;

	public void setHPRegenState(final int state) {
		this._regenState.setHPRegenState(state);
	}

	public void setMPRegenState(final int state) {
		this._regenState.setMPRegenState(state);
	}

	/**
	 * HP自然回復啟用
	 */
	public void startHpRegeneration() {
		this._regenState.startHpRegeneration();
	}

	/**
	 * HP自然回復停止
	 */
	public void stopHpRegeneration() {
		this._regenState.stopHpRegeneration();
	}

	/**
	 * HP自然回復狀態
	 * @return 
	 */
	public boolean getHpRegeneration() {
		return this._regenState.getHpRegeneration();
	}

	/**
	 * MP自然回復啟用
	 */
	public void startMpRegeneration() {
		this._regenState.startMpRegeneration();
	}

	/**
	 * MP自然回復停止
	 */
	public void stopMpRegeneration() {
		this._regenState.stopMpRegeneration();
	}

	/**
	 * MP自然回復狀態
	 * @return 
	 */
	public boolean getMpRegeneration() {
		return this._regenState.getMpRegeneration();
	}

	/**
	 * 加入PC 可見物更新處理清單
	 */
	public void startObjectAutoUpdate() {
		this.removeAllKnownObjects();
	}

	/**
	 * 移出各種處理清單
	 */
	public void stopEtcMonitor() {
		// 移出PC 鬼魂模式處理清單
		this.set_ghostTime(-1);
		this.setGhost(false);
		this.setGhostCanTalk(true);
		this.setReserveGhost(false);

		if (ServerUseMapTimer.MAP.get(this) != null) {
			// 移出計時地圖處理清單
			ServerUseMapTimer.MAP.remove(this);
		}

		// 移出在線獎勵清單
		OnlineGiftSet.remove(this);
		
		// 清空清單資料
		ListMapUtil.clear(this._skillListState.getSkillList());
		ListMapUtil.clear(this.getSellList());
		ListMapUtil.clear(this.getBuyList());
		ListMapUtil.clear(this.get_trade_items());
	}
	
	/**时间地图状态*/
    // 限制時間地圖計時零件（實體拆解第二十五輪抽出）；舊方法轉呼叫，外部介面不變。
    private final PcRocksPrisonState _rocksPrisonState = new PcRocksPrisonState();
 
	   /** 奇岩地监时间(秒). */
    /** 设置奇岩地监时间.*/
    public int getRocksPrisonTime() {
    return this._rocksPrisonState.getRocksPrisonTime();
    }
    /** 设置奇岩地监时间.*/
    public void setRocksPrisonTime(final int time) {
    this._rocksPrisonState.setRocksPrisonTime(time);
    }
    /** 限制时间地图2 */
    /** 限制时间地图2*/
    public int getRocksPrisonTime2() {
    return this._rocksPrisonState.getRocksPrisonTime2();
    }
    /** 限制时间地图2.*/
    public void setRocksPrisonTime2(final int time) {
    this._rocksPrisonState.setRocksPrisonTime2(time);
    } 
    /** 限制时间地图3*/
    public int getRocksPrisonTime3() {
    return this._rocksPrisonState.getRocksPrisonTime3();
    }
    /** 限制时间地图3.*/
    public void setRocksPrisonTime3(final int time) {
    this._rocksPrisonState.setRocksPrisonTime3(time);
    }

/**
 * 任务1
 */
// 任務計數狀態零件（實體拆解第二十三輪抽出）；舊方法轉呼叫，外部介面不變。
private final PcRenwuState _renwuState = new PcRenwuState();

/**
 * 任务1
 * 
 * @return
 */
public int getrenwu1() {
	return this._renwuState.getrenwu1();
}

/**
 * 任务1
 * 
 * @param time 时间
 */
public void setrenwu1(final int time) {
	this._renwuState.setrenwu1(time);
}
/**
 * 任务2
 */

/**
 * 任务2
 * 
 * @return
 */
public int getrenwu2() {
	return this._renwuState.getrenwu2();
}

/**
 * 任务2
 * 
 * @param time 时间
 */
public void setrenwu2(final int time) {
	this._renwuState.setrenwu2(time);
}
/**
 * 任务3
 */

/**
 * 任务3
 * 
 * @return
 */
public int getrenwu3() {
	return this._renwuState.getrenwu3();
}

/**
 * 任务3
 * 
 * @param time 时间
 */
public void setrenwu3(final int time) {
	this._renwuState.setrenwu3(time);
}	
/**
 * 任务4
 */

/**
 * 任务4
 * 
 * @return
 */
public int getrenwu4() {
	return this._renwuState.getrenwu4();
}

/**
 * 任务4
 * 
 * @param time 时间
 */
public void setrenwu4(final int time) {
	this._renwuState.setrenwu4(time);
}
/**
 * 任务5
 */

/**
 * 任务5
 * 
 * @return
 */
public int getrenwu5() {
	return this._renwuState.getrenwu5();
}


    /**
     * 计时地图(启动开始).1 奇岩 2象牙塔 3 拉斯塔巴德地监  4象牙塔
     */
   
    
    // 掛機打怪臨時標記
    // 掛機狀態零件（實體拆解第三十二輪抽出）；舊方法轉呼叫，外部介面不變。
    private final PcGuajiState _guajiState = new PcGuajiState();

    /**
     * 掛機打怪臨時標記
     * 
     * @return
     */
    public int getgongji() {
        return this._guajiState.getgongji();
    }

    /**
     * 掛機打怪臨時標記
     * 
     * @param i
     */
    public void setgongji(final int i) {
        this._guajiState.setgongji(i);
    }

	// Lawful/EXP 變更追蹤零件（實體拆解第四十一輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcChangeTrackState _changeTrackState = new PcChangeTrackState();
	
	/**
	 * 原始Lawful
	 * @return
	 */
	public int getLawfulo() {
		return this._changeTrackState.getLawfulo();
	}
	
	/**
	 * 更新Lawful
	 */
	public void onChangeLawful() {
		if (this._changeTrackState.markLawfulChanged(getLawful())) {
			sendPacketsAll(new S_Lawful(this));
			// 戰鬥特化效果
			lawfulUpdate();
		}
	}
	
	// 正義/邪惡守護旗標零件（實體拆解第二十四輪抽出）；封包副作用留此處，外部介面不變。
	private final PcGuardianState _guardianState = new PcGuardianState();
	
	/**
	 * TODO 戰鬥特化<BR>
	 */
	private void lawfulUpdate() {
		int l = getLawful();
		
		if (com.lineage.server.model.PcLawfulTier.tier(l) == com.lineage.server.model.PcLawfulTier.JUSTICE_L1) {
			if (!this._guardianState.isJl1()) {
				overUpdate();
				this._guardianState.setJl1(true);
				sendPackets(new S_PacketBoxProtection(S_PacketBoxProtection.JUSTICE_L1, 1));
				sendPackets(new S_OwnCharStatus(this));
				sendPackets(new S_SPMR(this));
			}
			
		} else if (com.lineage.server.model.PcLawfulTier.tier(l) == com.lineage.server.model.PcLawfulTier.JUSTICE_L2) {
			if (!this._guardianState.isJl2()) {
				overUpdate();
				this._guardianState.setJl2(true);
				sendPackets(new S_PacketBoxProtection(S_PacketBoxProtection.JUSTICE_L2, 1));
				sendPackets(new S_OwnCharStatus(this));
				sendPackets(new S_SPMR(this));
			}
			
		} else if (com.lineage.server.model.PcLawfulTier.tier(l) == com.lineage.server.model.PcLawfulTier.JUSTICE_L3) {
			if (!this._guardianState.isJl3()) {
				overUpdate();
				this._guardianState.setJl3(true);
				sendPackets(new S_PacketBoxProtection(S_PacketBoxProtection.JUSTICE_L3, 1));
				sendPackets(new S_OwnCharStatus(this));
				sendPackets(new S_SPMR(this));
			}
			
		} else if (com.lineage.server.model.PcLawfulTier.tier(l) == com.lineage.server.model.PcLawfulTier.EVIL_L1) {
			if (!this._guardianState.isEl1()) {
				overUpdate();
				this._guardianState.setEl1(true);
				sendPackets(new S_PacketBoxProtection(S_PacketBoxProtection.EVIL_L1, 1));
				sendPackets(new S_SPMR(this));
			}
			
		} else if (com.lineage.server.model.PcLawfulTier.tier(l) == com.lineage.server.model.PcLawfulTier.EVIL_L2) {
			if (!this._guardianState.isEl2()) {
				overUpdate();
				this._guardianState.setEl2(true);
				sendPackets(new S_PacketBoxProtection(S_PacketBoxProtection.EVIL_L2, 1));
				sendPackets(new S_SPMR(this));
			}
			
		} else if (com.lineage.server.model.PcLawfulTier.tier(l) == com.lineage.server.model.PcLawfulTier.EVIL_L3) {
			if (!this._guardianState.isEl3()) {
				overUpdate();
				this._guardianState.setEl3(true);
				sendPackets(new S_PacketBoxProtection(S_PacketBoxProtection.EVIL_L3, 1));
				sendPackets(new S_SPMR(this));
			}
			
		} else {
			if (overUpdate()) {
				sendPackets(new S_OwnCharStatus(this));
				sendPackets(new S_SPMR(this));
			}
		}
	}

	/**
	 * TODO 戰鬥特化<BR>
	 * @return
	 */
	private boolean overUpdate() {
		// clearFirstActive 逐字保留原 else-if 鏈：一次只清第一個 true 旗標
		switch (this._guardianState.clearFirstActive()) {
		case 0:
			sendPackets(new S_PacketBoxProtection(S_PacketBoxProtection.JUSTICE_L1, 0));
			return true;
		case 1:
			sendPackets(new S_PacketBoxProtection(S_PacketBoxProtection.JUSTICE_L2, 0));
			return true;
		case 2:
			sendPackets(new S_PacketBoxProtection(S_PacketBoxProtection.JUSTICE_L3, 0));
			return true;
		case 3:
			sendPackets(new S_PacketBoxProtection(S_PacketBoxProtection.EVIL_L1, 0));
			return true;
		case 4:
			sendPackets(new S_PacketBoxProtection(S_PacketBoxProtection.EVIL_L2, 0));
			return true;
		case 5:
			sendPackets(new S_PacketBoxProtection(S_PacketBoxProtection.EVIL_L3, 0));
			return true;
		default:
			return false;
		}
	}

	/**
	 * TODO 戰鬥特化<BR>
	 * <FONT COLOR="#0000ff">遭遇的守護 </FONT>20級以下角色 被超過10級以上的玩家攻擊而死亡時，不會失去經驗值，也不會掉落物品<BR>
	 * @return
	 */
	private boolean isEncounter() {
		if (getLevel() <= 20) {
			return true;
		}
		return false;
	}

	/**
	 * TODO 戰鬥特化<BR>
	 * <FONT COLOR="#0000ff">正義的守護 Lv.1 </FONT>善惡值 10,000 ~ 19,999 (防禦：-2 / 魔防+3)<BR>
	 * <FONT COLOR="#0000ff">正義的守護 Lv.2 </FONT>善惡值 20,000 ~ 29,999 (防禦：-4 / 魔防+6)<BR>
	 * <FONT COLOR="#0000ff">正義的守護 Lv.3 </FONT>善惡值 30,000 ~ 32,767 (防禦：-6 / 魔防+9)<BR>
	 * <FONT COLOR="#0000ff">邪惡的守護 Lv.1 </FONT>善惡值 -10,000 ~ -19,999 (近/遠距離攻擊力+1 / 魔攻+1)<BR>
	 * <FONT COLOR="#0000ff">邪惡的守護 Lv.2 </FONT>善惡值 -20,000 ~ -29,999 (近/遠距離攻擊力+3 / 魔攻+2)<BR>
	 * <FONT COLOR="#0000ff">邪惡的守護 Lv.3 </FONT>善惡值 -30,000 ~ -32,767 (近/遠距離攻擊力+5 / 魔攻+3)<BR>
	 * <FONT COLOR="#0000ff">遭遇的守護 </FONT>20級以下角色 被超過10級以上的玩家攻擊而死亡時，不會失去經驗值，也不會掉落物品<BR>
	 */
	public int guardianEncounter() {
		return this._guardianState.guardianIndex();
	}

	
	/**
	 * 原始Lawful
	 * @return
	 */
	public long getExpo() {
		return this._changeTrackState.getExpo();
	}
	
	/**
	 * 更新EXP
	 */
	public void onChangeExp() {
		if (this._changeTrackState.markExpChanged(getExp())) {
			
			final int level = ExpTable.getLevelByExp(getExp());
			final int char_level = getLevel();
			final int gap = level - char_level;
			
			if (gap == 0) {
				if (level <= 127) {
					sendPackets(new S_Exp(this));
				} else {
					sendPackets(new S_OwnCharStatus(this));
				}
				return;
			}
			
			if (gap > 0) {
				levelUp(gap);
				
			} else if (gap < 0) {
				levelDown(gap);
			}
			
			if (getLevel() > 20) {// LOLI 戰鬥特化
				sendPackets(new S_PacketBoxProtection(S_PacketBoxProtection.ENCOUNTER, 0));
				
			} else {
				sendPackets(new S_PacketBoxProtection(S_PacketBoxProtection.ENCOUNTER, 1));
			}
		}
	}

	/**
	 * TODO 接觸資訊
	 */
	@Override
	public void onPerceive(final L1PcInstance perceivedFrom) {
		try {
			// 判斷旅館內是否使用相同鑰匙
			// 副本ID相等

			if (perceivedFrom.getMapId() >= 16384 && perceivedFrom.getMapId() <= 25088
					&& perceivedFrom.getInnKeyId() != getInnKeyId()) {// 旅館內判斷
				return;
			}
			if (this.isGmInvis() || this.isGhost() || this.isInvisble()) {
				return;
			}
			
			// 副本ID不相等 不相護顯示
			if (perceivedFrom.get_showId() != this.get_showId()) {
				return;
			}

			perceivedFrom.addKnownObject(this);
			// 發送自身資訊給予接觸人物
			perceivedFrom.sendPackets(new S_OtherCharPacks(this));
			
			// 隊伍成員HP狀態發送
			if (this.isInParty() && this.getParty().isMember(perceivedFrom)) {
				perceivedFrom.sendPackets(new S_HPMeter(this));
			}

			if (this.isFishing()) {
				perceivedFrom.sendPackets(new S_Fishing(getId(), ActionCodes.ACTION_Fishing, get_fishX(), get_fishY()));
			}
			
			if (this.isPrivateShop()) {
				final int mapId = this.getMapId();
				if ((mapId != 340) && (mapId != 350) && (mapId != 360) && (mapId != 370)) {
					this.getSellList().clear();
					this.getBuyList().clear();
					
					this.setPrivateShop(false);
					this.sendPacketsAll(new S_DoActionGFX(this.getId(), ActionCodes.ACTION_Idle));
					
				} else {
					perceivedFrom.sendPackets(new S_DoActionShop(this.getId(), this.getShopChat()));
				}
			}
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
	}

	/**
	 * 清除離開可視範圍物件
	 */
	private void removeOutOfRangeObjects() {
		for (final L1Object known : getKnownObjects()) {
			if (known == null) {
				continue;
			}

			if (Config.PC_RECOGNIZE_RANGE == -1) {
				if (!getLocation().isInScreen(known.getLocation())) { // 畫面外
					removeKnownObject(known);
					sendPackets(new S_RemoveObject(known));
				}
				
			} else {
				if (getLocation().getTileLineDistance(known.getLocation()) > Config.PC_RECOGNIZE_RANGE) {
					removeKnownObject(known);
					sendPackets(new S_RemoveObject(known));
				}
			}
		}
	}

	/**
	 * 可見物更新處理
	 */
	public void updateObject() {
		if (getOnlineStatus() != 1) {
			return;
		}
		removeOutOfRangeObjects();

		// 指定可視範圍資料更新
		for (final L1Object visible : World.get().getVisibleObjects(this, Config.PC_RECOGNIZE_RANGE)) {
			if (visible instanceof L1MerchantInstance) {// 對話NPC
				if (!knownsObject(visible)) {
					final L1MerchantInstance npc = (L1MerchantInstance) visible;
					// 未認知物件 執行物件封包發送
					npc.onPerceive(this);
				}
				continue;
			}
			
			if (visible instanceof L1DwarfInstance) {// 倉庫NPC
				if (!knownsObject(visible)) {
					final L1DwarfInstance npc = (L1DwarfInstance) visible;
					// 未認知物件 執行物件封包發送
					npc.onPerceive(this);
				}
				continue;
			}
			
			if (visible instanceof L1FieldObjectInstance) {// 景觀
				if (!knownsObject(visible)) {
					final L1FieldObjectInstance npc = (L1FieldObjectInstance) visible;
					// 未認知物件 執行物件封包發送
					npc.onPerceive(this);
				}
				continue;
			}

			// 副本ID不相等 不相護顯示
			if (visible.get_showId() != get_showId()) {
				continue;
			}
			
			if (!knownsObject(visible)) {
				// 未認知物件 執行物件封包發送
				visible.onPerceive(this);
				
			} else {
				if (visible instanceof L1NpcInstance) {
					final L1NpcInstance npc = (L1NpcInstance) visible;

					if (getLocation().isInScreen(npc.getLocation()) && (npc.getHiddenStatus() != 0)) {
						npc.approachPlayer(this);
					}
				}
			}
			
			// 一般人物 HP可見設置
			if (isHpBarTarget(visible)) {
				final L1Character cha = (L1Character) visible;
				cha.broadcastPacketHP(this);
			}
			
			// GM HP 查看設置
			if (hasSkillEffect(GMSTATUS_HPBAR)) {
				if (isGmHpBarTarget(visible)) {
					final L1Character cha = (L1Character) visible;
					cha.broadcastPacketHP(this);
				} else { // 旅館內判斷
					final ArrayList<L1Object> objs = World.get().getVisibleObjects(this);
					for (int i = 0; i < objs.size(); i++) {
						if (!knownsObject(visible)) {
							visible.onPerceive(this);
						}
						if (hasSkillEffect(GMSTATUS_HPBAR) && L1HpBar.isHpBarTarget(visible)) {
							if (getInnKeyId() == ((L1Character) visible).getInnKeyId()) {
								sendPackets(new S_HPMeter((L1Character) visible));
							}
						}
					}
				}
			}
		}
	}

	/**
	 * 可以觀看HP的對象(特別定義)
	 * @param obj
	 * @return
	 */
	public boolean isHpBarTarget(final L1Object obj) {
		// 所在地圖位置
		switch(this.getMapId()) {
		case 400:// 大洞穴/大洞穴抵抗軍/隱遁者地區
			if (obj instanceof L1FollowerInstance) {
				final L1FollowerInstance follower = (L1FollowerInstance) obj;
				if (follower.getMaster().equals(this)) {
					return true;
				}
			}
			break;
		}
		return false;
	}

	/**
	 * GM HPBAR 可以觀看HP的對象
	 * @param obj
	 * @return
	 */
	public boolean isGmHpBarTarget(final L1Object obj) {
		if (obj instanceof L1MonsterInstance) {
			return true;
		}
		if (obj instanceof L1PcInstance) {
			return true;
		}
		if (obj instanceof L1SummonInstance) {
			return true;
		}
		if (obj instanceof L1PetInstance) {
			return true;
		}
		if (obj instanceof L1FollowerInstance) {
			return true;
		}
		if (obj instanceof L1TowerInstance) {
			return true;
		}
		if (obj instanceof L1FieldObjectInstance) {
			return true;
		}
		if (obj instanceof L1DoorInstance) {
			return true;
		}
		return false;
	}
	
	private void sendVisualEffect() {
		int poisonId = 0;
		if (this.getPoison() != null) { // 毒狀態
			poisonId = this.getPoison().getEffectId();
		}
		if (this.getParalysis() != null) { // 麻痺狀態
			// 麻痺優先送為、poisonId上書。
			poisonId = this.getParalysis().getEffectId();
		}
		if (poisonId != 0) { // if
			this.sendPacketsAll(new S_Poison(this.getId(), poisonId));
		}
	}

	public void sendVisualEffectAtLogin() {
		this.sendVisualEffect();
	}

	// 混亂旗標零件（實體拆解第四十三輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcChaoticState _chaoticState = new PcChaoticState();

	public boolean isCHAOTIC() {
		return this._chaoticState.isCHAOTIC();
	}

	public void setCHAOTIC(final boolean flag) {
		this._chaoticState.setCHAOTIC(flag);
	}
	
	public void sendVisualEffectAtTeleport() {
		if (this.isDrink()) { // 醉酒效果
			this.sendPackets(new S_Liquor(this.getId()));
		}
		if (this.isCHAOTIC()) { // 混亂效果
			this.sendPackets(new S_Liquor(this.getId(), 2));
		}
		this.sendVisualEffect();
	}

	// 可用技能編號列表零件（實體拆解第六十七輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcSkillListState _skillListState = new PcSkillListState();

	/**
	 * 加入技能編號列表
	 * @param skillid
	 */
	public void setSkillMastery(final int skillid) {
		int new_skill_id = skillid;
//		switch (skillid) {
//			case 9:
//			case 10:
//			case 11:
//			case 12:
//			case 13:
//				if (this.isKnight()) {
//					new_skill_id += 79; // 需配合登入器
//				}
//				break;
//		}
		this._skillListState.setSkillMastery(new_skill_id);
	}

	/**
	 * 移出技能編號列表
	 * @param skillid
	 */
	public void removeSkillMastery(final int skillid) {
		this._skillListState.removeSkillMastery(skillid);
	}

	/**
	 * 傳回是否具有該技能使用權
	 * @param skillid
	 * @return
	 */
	public boolean isSkillMastery(final int skillid) {
		return this._skillListState.isSkillMastery(skillid);
	}

	/**
	 * 清空
	 */
	public void clearSkillMastery() {
		this._skillListState.clearSkillMastery();
	}

	/**
	 * TODO 起始設置
	 */
	public L1PcInstance(ClientExecutor client) {
		this._out = client;
		_inventory = new L1PcInventory(this);
		_dwarf = new L1DwarfInventory(this);
		_dwarfForElf = new L1DwarfForElfInventory(this);
		this._componentRefState.setQuest(new L1PcQuest(this));
		this._componentRefState.setAction(new L1ActionPc(this));
		this._componentRefState.setActionPet(new L1ActionPet(this));
		this._componentRefState.setActionSummon(new L1ActionSummon(this));
		this._componentRefState.setEquipSlot(new L1EquipmentSlot(this));
	}

	/**
	 * 娃娃跟隨主人變更移動/速度狀態
	 */
	public void setNpcSpeed() {
		try {
			// 取回娃娃
			if (!getDolls().isEmpty()) {
				for (final Object obj : getDolls().values().toArray()) {
					final L1DollInstance doll = (L1DollInstance) obj;
					if (doll != null) {
						doll.setNpcMoveSpeed();
					}
				}
			}
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
	}
	
	@Override
	public void setCurrentHp(final int i) {
		int currentHp = Math.min(i, this.getMaxHp());

		if (this.getCurrentHp() == currentHp) {
			return;
		}

		if (currentHp <= 0) {
			if (this.isGm()) {
				currentHp = this.getMaxHp();

			} else {
				if (!this.isDead()) {
					this.death(null); // HP小於1死亡
				}
			}
		}

		this.setCurrentHpDirect(currentHp);
		this.sendPackets(new S_HPUpdate(currentHp, this.getMaxHp()));
		if (this.isInParty()) { // 隊伍狀態
			this.getParty().updateMiniHP(this);
		}
	}


	@Override
	public void setCurrentMp(final int i) {
		int currentMp = Math.min(i, this.getMaxMp());

		if (this.getCurrentMp() == currentMp) {
			return;
		}

		this.setCurrentMpDirect(currentMp);
		
		this.sendPackets(new S_MPUpdate(currentMp, this.getMaxMp()));
	}

	@Override
	public L1PcInventory getInventory() {
		return this._inventory;
	}

	public L1DwarfInventory getDwarfInventory() {
		return this._dwarf;
	}

	public L1DwarfForElfInventory getDwarfForElfInventory() {
		return this._dwarfForElf;
	}

	public boolean isGmInvis() {
		return this._gmState.isGmInvis();
	}

	public void setGmInvis(final boolean flag) {
		this._gmState.setGmInvis(flag);
	}

	/**
	 * 傳回裝備的武器類型
	 * @return
	 */
	public int getCurrentWeapon() {
		return this._weaponPartyState.getCurrentWeapon();
	}

	/**
	 * 設置裝備的武器類型
	 * @param i
	 */
	public void setCurrentWeapon(final int i) {
		this._weaponPartyState.setCurrentWeapon(i);
	}

	/**
	 * 0:王族 1:騎士 2:精靈 3:法師 4:黑妖
	 * @return
	 */
	public int getType() {
		return this._type;
	}

	/**
	 * 0:王族 1:騎士 2:精靈 3:法師 4:黑妖
	 * @param i
	 */
	public void setType(final int i) {
		this._type = i;
	}

	public short getAccessLevel() {
		return this._gmState.getAccessLevel();
	}

	public void setAccessLevel(final short i) {
		this._gmState.setAccessLevel(i);
	}

	public int getClassId() {
		return this._classId;
	}

	public void setClassId(final int i) {
		this._classId = i;
		this._classFeature = L1ClassFeature.newClassFeature(i);
	}

	private L1ClassFeature _classFeature = null;

	public L1ClassFeature getClassFeature() {
		return _classFeature;
	}

	@Override
	public long getExp() {
		return _exp;
	}

	@Override
	public void setExp(final long i) {
		_exp = i;
	}

	// PK/血盟/性別狀態零件（實體拆解第三十五輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcPkClanState _pkClanState = new PcPkClanState();

	public int get_PKcount() {
		return this._pkClanState.get_PKcount();
	}

	public void set_PKcount(final int i) {
		this._pkClanState.set_PKcount(i);
	}


	public int getPkCountForElf() {
		return this._pkClanState.getPkCountForElf();
	}

	public void setPkCountForElf(final int i) {
		this._pkClanState.setPkCountForElf(i);
	}


	public int getClanid() {
		return this._pkClanState.getClanid();
	}

	public void setClanid(final int i) {
		this._pkClanState.setClanid(i);
	}


	public String getClanname() {
		return this._pkClanState.getClanname();
	}

	public void setClanname(final String s) {
		this._pkClanState.setClanname(s);
	}

	/**
	 * 血盟資料
	 * @return
	 */
	public L1Clan getClan() {
		return WorldClan.get().getClan(this.getClanname());
	}


	/**
	 * 血盟階級
	 * @return
	 */
	public int getClanRank() {
		return this._pkClanState.getClanRank();
	}

	public void setClanRank(final int i) {
		this._pkClanState.setClanRank(i);
	}


	/**
	 * 性別
	 * @return
	 */
	public byte get_sex() {
		return this._pkClanState.get_sex();
	}

	/**
	 * 性別
	 * @param i
	 */
	public void set_sex(final int i) {
		this._pkClanState.set_sex(i);
	}

	public boolean isGm() {
		return this._gmState.isGm();
	}

	public boolean isRemovePcShop() {
		return this._gmState.isRemovePcShop();
	}

	public final void setRemovePcShop(final boolean set) {
		this._gmState.setRemovePcShop(set);
	}

	public void setGm(final boolean flag) {
		this._gmState.setGm(flag);
	}

	public boolean isMonitor() {
		return this._gmState.isMonitor();
	}

	public void setMonitor(final boolean flag) {
		this._gmState.setMonitor(flag);
	}

	private L1PcInstance getStat() {
		return null;
	}

	public void reduceCurrentHp(final double d, final L1Character l1character) {
		this.getStat().reduceCurrentHp(d, l1character);
	}

	/**
	 * 指定群通知
	 *
	 * @param playersList
	 *            通知配列
	 */
	private void notifyPlayersLogout(final List<L1PcInstance> playersArray) {
		for (final L1PcInstance player : playersArray) {
			if (player.knownsObject(this)) {
				player.removeKnownObject(this);
				player.sendPackets(new S_RemoveObject(this));
			}
		}
	}

	public void logout() {
    	// 20171122 墓碑
    	L1EffectInstance tomb = this.get_tomb();
		if (tomb != null) {
			tomb.broadcastPacketAll(new S_DoActionGFX(tomb.getId(), 8));
			tomb.deleteMe();
		}
		// 保留技能紀錄
		CharBuffReading.get().deleteBuff(this);
		CharBuffReading.get().saveBuff(this);

		// 解除舊座標障礙宣告
		this.getMap().setPassable(this.getLocation(), true);

		if (this.getClanid() != 0) {
			final L1Clan clan = WorldClan.get().getClan(this.getClanname());
			if (clan != null) {
				if (clan.getWarehouseUsingChar() == this.getId()) {
					clan.setWarehouseUsingChar(0); // 解除血盟倉庫目前使用者
				}
			}
		}
		this.notifyPlayersLogout(this.getKnownPlayers());

		// 正在參加副本
		if (this.get_showId() != -1) {
			// 副本編號 是執行中副本
			if (WorldQuest.get().isQuest(this.get_showId())) {
				// 移出副本
				WorldQuest.get().remove(this.get_showId(), this);
			}
		}
		// 重置副本編號
		this.set_showId(-1);
		
		World.get().removeVisibleObject(this);
		World.get().removeObject(this);
		this.notifyPlayersLogout(World.get().getRecognizePlayer(this));
		
		//this._inventory.clearItems();
		//this._dwarf.clearItems();
		
		this.removeAllKnownObjects();
		this.stopHpRegeneration();
		this.stopMpRegeneration();
		this.setDead(true); // 使方、ＮＰＣ消滅
		this.setNetConnection(null);
	}

	public ClientExecutor getNetConnection() {
		return this._netConnection;
	}

	public void setNetConnection(final ClientExecutor clientthread) {
		this._netConnection = clientthread;
	}

	/**
	 * 是否再隊伍中
	 * @return
	 */
	public boolean isInParty() {
		return this.getParty() != null;
	}
	
    public String getIp() {
		return _netConnection.getIp().toString();
	}

	/**
	 * 傳回隊伍
	 * @return
	 */
	public L1Party getParty() {
		return this._partyRefState.getParty();
	}

	/**
	 * 設置隊伍
	 * @param p
	 */
	public void setParty(final L1Party p) {
		this._partyRefState.setParty(p);
	}

	public boolean isInChatParty() {
		return this.getChatParty() != null;
	}

	public L1ChatParty getChatParty() {
		return this._partyRefState.getChatParty();
	}

	public void setChatParty(final L1ChatParty cp) {
		this._partyRefState.setChatParty(cp);
	}

	public int getPartyID() {
		return this._weaponPartyState.getPartyID();
	}

	public void setPartyID(final int partyID) {
		this._weaponPartyState.setPartyID(partyID);
	}

	public int getTradeID() {
		return this._tradeState.getTradeID();
	}

	public void setTradeID(final int tradeID) {
		this._tradeState.setTradeID(tradeID);
	}

	public void setTradeOk(final boolean tradeOk) {
		this._tradeState.setTradeOk(tradeOk);
	}

	public boolean getTradeOk() {
		return this._tradeState.getTradeOk();
	}

	/**
	 * 傳回暫時紀錄的objid
	 * @return
	 */
	public int getTempID() {
		return this._tempFlagState.getTempID();
	}

	/**
	 * 設置暫時紀錄的objid
	 * @param tempID
	 */
	public void setTempID(final int tempID) {
		this._tempFlagState.setTempID(tempID);
	}

	/**
	 * 是否為傳送狀態中
	 * @return
	 */
	public boolean isTeleport() {
		return this._tempFlagState.isTeleport();
	}

	/**
	 * 設置傳送狀態中
	 * @param flag
	 */
	public void setTeleport(final boolean flag) {
		if (flag) {
			this.setNowTarget(null);// 解除目前攻擊目標設置
		}
		this._tempFlagState.setTeleport(flag);
	}

	/**
	 * 醉酒狀態
	 * @return
	 */
	public boolean isDrink() {
		return this._tempFlagState.isDrink();
	}

	/**
	 * 醉酒狀態
	 * @param flag
	 */
	public void setDrink(final boolean flag) {
		this._tempFlagState.setDrink(flag);
	}

	public boolean isGres() {
		return this._tempFlagState.isGres();
	}

	public void setGres(final boolean flag) {
		this._tempFlagState.setGres(flag);
	}

	/**
	 * 紅名狀態
	 * @return
	 */
	public boolean isPinkName() {
		return this._tempFlagState.isPinkName();
	}

	/**
	 * 紅名狀態
	 * @param flag
	 */
	public void setPinkName(final boolean flag) {
		this._tempFlagState.setPinkName(flag);
	}

	// 個人商店狀態零件（實體拆解第二十七輪抽出）；清單回傳本體等既有行為保留，外部介面不變。
	private final PcPrivateShopState _privateShopState = new PcPrivateShopState();

	/**
	 * 傳回賣出物品清單
	 * @return
	 */
	public ArrayList<L1PrivateShopSellList> getSellList() {
		return this._privateShopState.getSellList();
	}


	/**
	 * 傳回回收物品清單
	 * @return
	 */
	public ArrayList<L1PrivateShopBuyList> getBuyList() {
		return this._privateShopState.getBuyList();
	}


	public void setShopChat(final byte[] chat) {
		this._privateShopState.setShopChat(chat);
	}

	public byte[] getShopChat() {
		return this._privateShopState.getShopChat();
	}


	/**
	 * 傳回商店模式
	 * @return
	 */
	public boolean isPrivateShop() {
		return this._privateShopState.isPrivateShop();
	}

	/**
	 * 設置商店模式
	 * @param flag
	 */
	public void setPrivateShop(final boolean flag) {
		this._privateShopState.setPrivateShop(flag);
	}


	/**
	 * 正在執行個人商店交易
	 * @return
	 */
	public boolean isTradingInPrivateShop() {
		return this._privateShopState.isTradingInPrivateShop();
	}

	/**
	 * 正在執行個人商店交易
	 * @param flag
	 */
	public void setTradingInPrivateShop(final boolean flag) {
		this._privateShopState.setTradingInPrivateShop(flag);
	}


	/**
	 * 傳回出售物品種類數量
	 * @return
	 */
	public int getPartnersPrivateShopItemCount() {
		return this._privateShopState.getPartnersPrivateShopItemCount();
	}

	/**
	 * 設置出售物品種類數量
	 * @param i
	 */
	public void setPartnersPrivateShopItemCount(final int i) {
		this._privateShopState.setPartnersPrivateShopItemCount(i);
	}
	
	private ClientExecutor _out;// 封包加密管理

	/**
	 * 發送單體封包
	 * @param packet 封包
	 */
	public void sendPackets(final OpcodesServer packet) {
		try {
			//System.out.println("sendPackets:" + packet);
			if (this._out != null) {
				if (this._out.get_session() == null) {
					World.get().removeObject(this);
					return;
				}
				this._out.toSender(packet);
			} else {
				BasePacketPooling.setPool(packet);
			}
		} catch (final Exception e) {
			this.logout();
			this.close();
		}
	}

	/**
	 * 發送單體封包
	 * 與可見範圍發送封包
	 * @param packet 封包
	 */
	public void sendPacketsAll(final OpcodesServer packet) {
		try {
			if (this._out != null) {
				this._out.toSender(packet);
				if (!this.isGmInvis() && !this.isInvisble()) {
					this.broadcastPacketAll(packet);
				}
			} else {
				BasePacketPooling.setPool(packet);
			}
		} catch (final Exception e) {
			this.logout();
			this.close();
		}
	}

	/**
	 * 發送單體封包
	 * 與指定範圍發送封包(範圍8)
	 * @param packet 封包
	 */
	public void sendPacketsX8(final OpcodesServer packet) {
		try {
			if (this._out != null) {
				// 自己
				this._out.toSender(packet);
				if (!this.isGmInvis() && !this.isInvisble()) {
					this.broadcastPacketX8(packet);
				}
			} else {
				BasePacketPooling.setPool(packet);
			}
		} catch (final Exception e) {
			this.logout();
			this.close();
		}
	}

	/**
	 * 發送單體封包
	 * 與指定範圍發送封包(範圍10)
	 * @param packet 封包
	 */
	public void sendPacketsX10(final OpcodesServer packet) {
		try {
			if (this._out != null) {
				// 自己
				this._out.toSender(packet);
				if (!this.isGmInvis() && !this.isInvisble()) {
					this.broadcastPacketX10(packet);
				}
			} else {
				BasePacketPooling.setPool(packet);
			}
		} catch (final Exception e) {
			this.logout();
			this.close();
		}
	}

	/**
	 * 發送單體封包
	 * 與可見指定範圍發送封包
	 * @param packet 封包
	 * @param r 範圍
	 */
	public void sendPacketsXR(final OpcodesServer packet, final int r) {
		try {
			if (this._out != null) {
				// 自己
				this._out.toSender(packet);
				if (!this.isGmInvis() && !this.isInvisble()) {
					this.broadcastPacketXR(packet, r);
				}
			} else {
				BasePacketPooling.setPool(packet);
			}
		} catch (final Exception e) {
			this.logout();
			this.close();
		}
	}

	/**
	 * 關閉連線線程
	 */
	private void close() {
		try {
			this.getNetConnection().close();
		} catch (final Exception e) {

		}
	}

	/**
	 * 對該物件攻擊的調用
	 * @param attacker 攻擊方
	 */
	@Override
	public void onAction(final L1PcInstance attacker) {
		// NullPointerException迴避。onAction引數型L1Character良？
		if (attacker == null) {
			return;
		}
		// 處理中
		if (this.isTeleport()) {
			return;
		}
		
		// 雙方之一 位於安全區域  僅送出動作資訊
		if (this.isSafetyZone() || attacker.isSafetyZone()) {
			// 攻擊送信
			final L1AttackMode attack_mortion = new L1AttackPc(attacker, this);
			attack_mortion.action();
			return;
		}

		// 禁止PK服務器 僅送出動作資訊
		if (this.checkNonPvP(this, attacker) == true) {
			final L1AttackMode attack_mortion = new L1AttackPc(attacker, this);
			attack_mortion.action();
			return;
		}

		if ((this.getCurrentHp() > 0) && !this.isDead()) {
			// 攻擊行為產生解除隱身
			attacker.delInvis();

			boolean isCounterBarrier = false;
			// 開始計算攻擊
			final L1AttackMode attack = new L1AttackPc(attacker, this);
			if (attack.calcHit()) {
				if (this.hasSkillEffect(COUNTER_BARRIER)) {
					final L1Magic magic = new L1Magic(this, attacker);
					final boolean isProbability = magic.calcProbabilityMagic(COUNTER_BARRIER);
					final boolean isShortDistance = attack.isShortDistance();
					if (isProbability && isShortDistance) {
						isCounterBarrier = true;
					}
				}
				if (!isCounterBarrier) {
					attacker.setPetTarget(this);

					attack.calcDamage();
					attack.calcStaffOfMana();
					//attack.addChaserAttack();
				}
			}
			if (isCounterBarrier) {
				//attack.actionCounterBarrier();
				attack.commitCounterBarrier();
				
			} else {
				attack.action();
				attack.commit();
			}
		}
	}

	/**
	 * 檢查是否可以攻擊
	 * @param pc
	 * @param target
	 * @return
	 */
	public boolean checkNonPvP(final L1PcInstance pc, final L1Character target) {
		L1PcInstance targetpc = null;
		if (target instanceof L1PcInstance) {
			targetpc = (L1PcInstance) target;
			
		} else if (target instanceof L1PetInstance) {
			targetpc = (L1PcInstance) ((L1PetInstance) target).getMaster();
			
		} else if (target instanceof L1SummonInstance) {
			targetpc = (L1PcInstance) ((L1SummonInstance) target).getMaster();
		}
		if (targetpc == null) {
			return false; // 相手PC、、以外
		}
		
		if (!ConfigAlt.ALT_NONPVP) { // Non-PvP設定
			if (this.getMap().isCombatZone(this.getLocation())) {
				return false;
			}

			// 取回全部戰爭清單
			for (final L1War war : WorldWar.get().getWarList()) {
				if ((pc.getClanid() != 0) && (targetpc.getClanid() != 0)) { // 共所屬中
					final boolean same_war = war.checkClanInSameWar(pc.getClanname(),
							targetpc.getClanname());
					if (same_war == true) { // 同戰爭參加中
						return false;
					}
				}
			}
			// Non-PvP設定戰爭中佈告攻擊可能
			if (target instanceof L1PcInstance) {
				final L1PcInstance targetPc = (L1PcInstance) target;
				if (this.isInWarAreaAndWarTime(pc, targetPc)) {
					return false;
				}
			}
			return true;
			
		} else {
			return false;
		}
	}

	/**
	 * 戰爭旗幟座標內
	 * @param pc
	 * @param target
	 * @return
	 */
	private boolean isInWarAreaAndWarTime(final L1PcInstance pc, final L1PcInstance target) {
		// pctarget戰爭中戰爭居
		final int castleId = L1CastleLocation.getCastleIdByArea(pc);
		final int targetCastleId = L1CastleLocation.getCastleIdByArea(target);
		if ((castleId != 0) && (targetCastleId != 0) && (castleId == targetCastleId)) {
			if (ServerWarExecutor.get().isNowWar(castleId)) {
				return true;
			}
		}
		return false;
	}

	private static boolean _debug = Config.DEBUG;
	
	/**
	 * 設置 寵物/召換獸/分身/護衛 攻擊目標
	 * @param target
	 */
	public void setPetTarget(final L1Character target) {
		if (target == null) {
			return;
		}
		if (target.isDead()) {
			return;
		}
		final Map<Integer, L1NpcInstance> petList = 
			this.getPetList();
		
		// 有寵物元素
		try {
			if (!petList.isEmpty()) {// 有寵物元素
				for (final Iterator<L1NpcInstance> iter = petList.values().iterator(); iter.hasNext();) {
					final L1NpcInstance pet = iter.next();
					if (pet != null) {
						if (pet instanceof L1PetInstance) {// 寵物
							final L1PetInstance pets = (L1PetInstance) pet;
							pets.setMasterTarget(target);
							
						} else if (pet instanceof L1SummonInstance) {// 召換獸
							final L1SummonInstance summon = (L1SummonInstance) pet;
							summon.setMasterTarget(target);
						}
					}
				}
			}

		} catch (final Exception e) {
			if (_debug) {
				_log.error(e.getLocalizedMessage(), e);
			}
		}
		
		final Map<Integer, L1IllusoryInstance> illList = 
			this.get_otherList().get_illusoryList();

		// 有分身元素
		try {
			if (!illList.isEmpty()) {// 有分身元素
				// 控制分身攻擊
				if (this.getId() != target.getId()) {
					for (final Iterator<L1IllusoryInstance> iter = illList.values().iterator(); iter.hasNext();) {
						final L1IllusoryInstance ill = iter.next();
						if (ill != null) {
							ill.setLink(target);
						}
					}
				}
			}

		} catch (final Exception e) {
			if (_debug) {
				_log.error(e.getLocalizedMessage(), e);
			}
		}
	}

	/**
	 * 解除隱身術/暗隱術
	 */
	public void delInvis() {
		if (this.hasSkillEffect(INVISIBILITY)) { // 隱身術
			this.killSkillEffectTimer(INVISIBILITY);
			this.sendPackets(new S_Invis(this.getId(), 0));
			this.broadcastPacketAll(new S_OtherCharPacks(this));
		}
		if (this.hasSkillEffect(BLIND_HIDING)) { // 暗隱術
			this.killSkillEffectTimer(BLIND_HIDING);
			this.sendPackets(new S_Invis(this.getId(), 0));
			this.broadcastPacketAll(new S_OtherCharPacks(this));
		}
	}

	/**
	 * 解除暗隱術
	 */
	public void delBlindHiding() {
		this.killSkillEffectTimer(BLIND_HIDING);
		this.sendPackets(new S_Invis(this.getId(), 0));
		this.broadcastPacketAll(new S_OtherCharPacks(this));
	}

	/**
	 * 魔法具有屬性傷害使用 (魔法抗性處理) attr:0.無屬性魔法,1.地魔法,2.火魔法,4.水魔法,8.風魔法
	 * (武器技能使用)
	 * @param attacker
	 * @param damage
	 * @param attr
	 */
	public void receiveDamage(final L1Character attacker, double damage, final int attr) {
		final int player_mr = this.getMr();
		final int rnd = _random.nextInt(300) + 1;
		if (player_mr >= rnd) {
			damage /= 2.0;
		}
		
		int resist = 0;
		switch (attr) {
		case L1Skills.ATTR_EARTH:
			resist = this.getEarth();
			break;
			
		case L1Skills.ATTR_FIRE:
			resist = this.getFire();
			break;
			
		case L1Skills.ATTR_WATER:
			resist = this.getWater();
			break;
			
		case L1Skills.ATTR_WIND:
			resist = this.getWind();
			break;
		}
		
		damage = PcElementalResistRules.applyResist(damage, resist);
		this.receiveDamage(attacker, damage, false, false);
	}

	/**
	 * 受攻擊mp減少計算
	 * @param attacker
	 * @param mpDamage
	 */
	public void receiveManaDamage(final L1Character attacker, final int mpDamage) {
		if ((mpDamage > 0) && !this.isDead()) {
			this.delInvis();
			if (attacker instanceof L1PcInstance) {
				L1PinkName.onAction(this, attacker);
			}
			if ((attacker instanceof L1PcInstance)
					&& ((L1PcInstance) attacker).isPinkName()) {
				// 畫面內、攻擊者設定
				for (final L1Object object : World.get().getVisibleObjects(
						attacker)) {
					if (object instanceof L1GuardInstance) {
						final L1GuardInstance guard = (L1GuardInstance) object;
						guard.setTarget(((L1PcInstance) attacker));
					}
				}
			}

			int newMp = this.getCurrentMp() - mpDamage;
			if (newMp > this.getMaxMp()) {
				newMp = this.getMaxMp();
			}
			newMp = Math.max(newMp, 0);

			this.setCurrentMp(newMp);
		}
	}
	
	public long _oldTime = 0; // 連續魔法減低損傷使用
	
	// 連續魔法減傷表已抽至 PcMagicDamageReductionRules（實體拆解第十一輪）；
	// _oldTime 時間狀態與入口留此，load() 轉呼叫（GameServer 啟動呼叫點不變）。

	/**
	 * 連續魔法減低損傷質預先載入
	 * 特殊定義道具 預先載入
	 */
	public static void load() {
		PcMagicDamageReductionRules.load();
	}

	/**
	 * 連續魔法減低損傷
	 * @param damage
	 * @return
	 */
	public double isMagicDamager(final double damage) {
		final long nowTime = System.currentTimeMillis();
		final long interval = nowTime - this._oldTime;

		final double newdmg = PcMagicDamageReductionRules.reduce(damage, interval);
		if (damage >= 0) {
			this._oldTime = nowTime; // 次回時間紀錄（原邏輯：負傷害不更新）
		}
		return newdmg;
	}

	/**
	 * 受攻擊hp減少計算
	 * @param attacker 攻擊者
	 * @param damage 傷害
	 * @param isMagicDamage 連續魔法傷害減低
	 * @param isCounterBarrier 這個傷害是否不執行反饋 true:不執行反饋 false:執行反饋
	 */
	public void receiveDamage(final L1Character attacker, 
			double damage, 
			final boolean isMagicDamage, final boolean isCounterBarrier) {
		if ((this.getCurrentHp() > 0) && !this.isDead()) {
			
			if (attacker != null) {
				if (attacker != this) {
					if (!(attacker instanceof L1EffectInstance) && 
							!this.knownsObject(attacker) && 
							attacker.getMapId() == this.getMapId()) {
						attacker.onPerceive(this);
					}
				}

				// 連續魔法傷害減低
				if (isMagicDamage == true) {
					damage = this.isMagicDamager(damage);
				}
				
				// 攻擊者定義
				L1PcInstance attackPc = null;
				L1NpcInstance attackNpc = null;
				
				if (attacker instanceof L1PcInstance) {
					attackPc = (L1PcInstance) attacker;// 攻擊者為PC
					
				} else if (attacker instanceof L1NpcInstance) {
					attackNpc = (L1NpcInstance) attacker;// 攻擊者為NPC
				}
				
				// 傷害大於等於0(小於0回復HP)
				if (damage > 0) {
					// 解除隱身
					this.delInvis();
					// 解除沉睡之霧
					this.removeSkillEffect(FOG_OF_SLEEPING);
					
					if (attackPc != null) {
						L1PinkName.onAction(this, attackPc);
						if (attackPc.isPinkName()) {
							// 警衛對攻擊者的處分
							for (final L1Object object : World.get().getVisibleObjects(attacker)) {
								if (object instanceof L1GuardInstance) {
									final L1GuardInstance guard = (L1GuardInstance) object;
									guard.setTarget(((L1PcInstance) attacker));
								}
							}
						}
					}
					
					
				}
			}
			
			// 裝備使自己傷害加深的裝備
			if (this.getInventory().checkEquipped(145) // 狂戰士斧
					|| this.getInventory().checkEquipped(149)) { // 牛人斧頭
				damage *= 1.5; // 傷害提高1.5倍
			}
			
			final int addhp = this._fafurionState.rollHeal(_random,
					() -> this.sendPacketsX8(new S_SkillSound(this.getId(), 2187)));
			
			int newHp = this.getCurrentHp() - (int) (damage) + addhp;
			if (newHp > this.getMaxHp()) {
				newHp = this.getMaxHp();
			}
			if (newHp <= 0) {
				if (!this.isGm()) {
					this.death(attacker, this.isPinkName());
				}
			}
			
			this.setCurrentHp(newHp);

		} else if (!this.isDead()) {
			_log.error("人物hp減少處理失敗 可能原因: 初始hp為0");
			this.death(attacker, this.isPinkName());
		}
	}
	
//	/**
//	 * 召喚死亡墳墓
//	 * @param npc
//	 * @param gfxid
//	 */
//	private void spawnDeathEffect(final L1NpcInstance npc, final int gfxid) {
//		if (npc != null) {
//			npc.setId(IdFactoryNpc.get().nextId());
//			npc.setGfxId(gfxid);
//			npc.setTempCharGfx(gfxid);
//			npc.setNameId(this.getName() + " 的墳墓");
//			npc.setMap(this.getMapId());
//			npc.setX(this.getX());
//			npc.setY(this.getY());
//			npc.setHomeX(npc.getX());
//			npc.setHomeY(npc.getY());
//			npc.setHeading(4);
//			npc.setGfxidInStatus(gfxid);
//			L1PcInstance.this.sendPacketsX10(new S_Chat(L1PcInstance.this));
//			// 存在時間(秒)
//			npc.set_spawnTime(9);
//			
//			World.get().storeObject(npc);
//			World.get().addVisibleObject(npc);
//		}
//	}

	/**
	 * 死亡的處理
	 * @param lastAttacker 攻擊致死的攻擊者
	 */
	public void death(final L1Character lastAttacker) {
		death(lastAttacker, false);
	}
	public void death(final L1Character lastAttacker, final boolean _isPinkName) {
		synchronized (this) {
			if (this.isDead()) {
				return;
			}
            this.setlslocx(0);
            this.setlslocy(0);
            this.setNowTarget(null);// 解除目前攻击目标设置
            this.setDead(true);
            this.setStatus(ActionCodes.ACTION_Die);
            
            if (isActived()) { 
				setActived(false);
	    		sendPackets(new S_ServerMessage(" 自動狩獵已停止。"));
	    		  if(get_fwgj()>0){
	    		        setlslocx(0);
	    		        setlslocy(0);
	    		       set_fwgj(0);
	    		        }

//	    		  killSkillEffectTimer(9997);
//	    		  killSkillEffectTimer(9996);
	    		/*  if (getQuest().get_step(8780) == 1) {
	     			killSkillEffectTimer(8132);
	    			 addWeightReduction(-ConfigGuaji.guajiWeight);
		             sendPackets(new S_OwnCharStatus(this));
	     			}*/
			}
        
		}
		GeneralThreadPool.get().execute(new Death(lastAttacker, _isPinkName));

	}

	public void setLookPlayerInstance(LookPlayerInstance lookPlayerInstance) {
		this._customRefState.setLookPlayerInstance(lookPlayerInstance);
	}

	public LookPlayerInstance getLookPlayerInstance() {
		return this._customRefState.getLookPlayerInstance();
	}

	/**
	 * 人物死亡的處理
	 * @author dexc
	 *
	 */
	private class Death implements Runnable {

		private L1Character _lastAttacker;
		private boolean pinkName = false;

		private Death(final L1Character cha) {
			this._lastAttacker = cha;
		}
		private Death(final L1Character cha, final boolean pinkName) {
			this._lastAttacker = cha;
			this.pinkName = pinkName;
		}

		@Override
		public void run() {
			final L1Character lastAttacker = this._lastAttacker;
			this._lastAttacker = null;
			L1PcInstance.this.setCurrentHp(0);
			L1PcInstance.this.setGresValid(false); // EXPG-RES無效

			while (L1PcInstance.this.isTeleport()) { // 傳送狀態中延遲
				try {
					Thread.sleep(300);
					
				} catch (final Exception e) {
				}
			}
			if (L1PcInstance.this.isInParty()) {// 隊伍中
				for (final L1PcInstance member : L1PcInstance.this.getParty().partyUsers().values()) {
					member.sendPackets(new S_PacketBoxParty(getParty(), L1PcInstance.this));
				}
			}
			// 加入死亡清單
			set_delete_time(300);

			// 娃娃刪除
			if (!getDolls().isEmpty()) {
				for (Object obj : getDolls().values().toArray()) {
					final L1DollInstance doll = (L1DollInstance) obj;
					doll.deleteDoll();
				}
			}

			L1PcInstance.this.stopHpRegeneration();
			L1PcInstance.this.stopMpRegeneration();

			final int targetobjid = L1PcInstance.this.getId();
			L1PcInstance.this.getMap().setPassable(L1PcInstance.this.getLocation(), true);
			
			// 死亡時具有變身狀態
			int tempchargfx = 0;
			if (L1PcInstance.this.hasSkillEffect(SHAPE_CHANGE)) {
				tempchargfx = L1PcInstance.this.getTempCharGfx();
				L1PcInstance.this.setTempCharGfxAtDead(tempchargfx);

			} else {
				L1PcInstance.this.setTempCharGfxAtDead(L1PcInstance.this.getClassId());
			}

			// 死亡時 現有技能消除
			final L1SkillUse l1skilluse = new L1SkillUse();
			l1skilluse.handleCommands(
					L1PcInstance.this, 
					CANCELLATION, 
					L1PcInstance.this.getId(),
					L1PcInstance.this.getX(), 
					L1PcInstance.this.getY(), 
					0, L1SkillUse.TYPE_LOGIN);

			// 系變身中死亡落暫定對應
			if ((tempchargfx == 5727) || 
					(tempchargfx == 5730) || 
					(tempchargfx == 5733) || 
					(tempchargfx == 5736)) {
				tempchargfx = 0;
			}
			
			if (tempchargfx == 7351) {
				tempchargfx = L1PcInstance.this.getClassId();
				L1PcInstance.this.setTempCharGfx(tempchargfx);
			}
			
			if (tempchargfx != 0) {
				//System.out.println("tempchargfx: " + tempchargfx);
				L1PcInstance.this.sendPacketsAll(new S_ChangeShape(L1PcInstance.this, tempchargfx));

			} else {
				// 系變身中攻擊死亡落入
				try {
					Thread.sleep(1000);
				} catch (final Exception e) {
				}
			}

			boolean isSafetyZone = false;// 是否為安全區中
			
			boolean isCombatZone = false;// 是否為戰鬥區中

			boolean isWar = false;// 是否參戰
			
			if (L1PcInstance.this.isSafetyZone()) {
				isSafetyZone = true;
			}
			if (L1PcInstance.this.isCombatZone()) {
				isCombatZone = true;
			}

			// 殺人次數的減少
			if (lastAttacker instanceof L1GuardInstance) {
				if (L1PcInstance.this.get_PKcount() > 0) {
					L1PcInstance.this.set_PKcount(L1PcInstance.this.get_PKcount() - 1);
				}
				L1PcInstance.this.setLastPk(null);
			}
			
			if (lastAttacker instanceof L1GuardianInstance) {
				if (L1PcInstance.this.getPkCountForElf() > 0) {
					L1PcInstance.this.setPkCountForElf(L1PcInstance.this.getPkCountForElf() - 1);
				}
				L1PcInstance.this.setLastPkForElf(null);
			}
			
			// 檢查攻擊者是否為PC(寵物 定義為主人)
			L1PcInstance fightPc = null;
			
			if (lastAttacker instanceof L1PcInstance) {// 攻擊者是玩家
				fightPc = (L1PcInstance) lastAttacker;
				
			}/* else if (lastAttacker instanceof L1PetInstance) {// 攻擊者是寵物
				final L1PetInstance npc = (L1PetInstance) lastAttacker;
				if (npc.getMaster() != null) {
					fightPc = (L1PcInstance) npc.getMaster();
				}
				
			} */else if (lastAttacker instanceof L1SummonInstance) {// 攻擊者是 召換獸
				final L1SummonInstance npc = (L1SummonInstance) lastAttacker;
				if (npc.getMaster() != null) {
					fightPc = (L1PcInstance) npc.getMaster();
				}
				
			} else if (lastAttacker instanceof L1IllusoryInstance) {// 攻擊者是 分身
				final L1IllusoryInstance npc = (L1IllusoryInstance) lastAttacker;
				if (npc.getMaster() != null) {
					fightPc = (L1PcInstance) npc.getMaster();
				}

			} else if (lastAttacker instanceof L1EffectInstance) {// 攻擊者是 技能物件
				final L1EffectInstance npc = (L1EffectInstance) lastAttacker;
				if (npc.getMaster() != null) {
					fightPc = (L1PcInstance) npc.getMaster();
				}
			}

			L1PcInstance.this.sendPacketsAll(new S_DoActionGFX(targetobjid, ActionCodes.ACTION_Die));
			
            // 20171122 墓碑
            L1EffectInstance tomb = L1SpawnUtil.spawnEffect(86126, 300, L1PcInstance.this.getX(),
					L1PcInstance.this.getY(), L1PcInstance.this.getMapId(), L1PcInstance.this, 0);
			L1PcInstance.this.set_tomb(tomb);
			
			if (fightPc != null) {
				// 決鬥中
				if ((L1PcInstance.this.getFightId() == fightPc.getId()) &&
						(fightPc.getFightId() == L1PcInstance.this.getId())) {
					L1PcInstance.this.setFightId(0);
					L1PcInstance.this.sendPackets(new S_PacketBox(S_PacketBox.MSG_DUEL, 0, 0));
					fightPc.setFightId(0);
					fightPc.sendPackets(new S_PacketBox(S_PacketBox.MSG_DUEL, 0, 0));
					return;
				}

				// 效果: 被超過10級以上的玩家攻擊而死亡時，不會失去經驗值，也不會掉落物品
				if (isEncounter()) {// 遭遇的守護
					if (fightPc.getLevel() > getLevel()) {
						if ((fightPc.getLevel() - getLevel()) >= 10) {
							return;
						}
					}
				}

				// 攻城戰爭進行狀態
				if (L1PcInstance.this.castleWarResult()) {
					isWar = true;
				}

				// 血盟戰爭進行狀態
				if (L1PcInstance.this.simWarResult(lastAttacker)) {
					isWar = true;
				}
				
				// 攻城戰進行狀態
				if (L1PcInstance.this.isInWarAreaAndWarTime(L1PcInstance.this, fightPc)) {
					isWar = true;
				}
				
				// 死亡公告
				if (L1PcInstance.this.getLevel() >= ConfigKill.KILLLEVEL) {
					if (!fightPc.isGm()) {
						boolean isShow = false;// 是否公告
						if (isWar) {// 戰爭中
							isShow = true;
							
						} else {// 非戰爭中
							// 非戰鬥區
							if (!isCombatZone) {
								isShow = true;
							}
						}
						if (isShow) {
							// 殺人公告
							World.get().broadcastPacketToAll(
									new S_KillMessage(fightPc.getName(), L1PcInstance.this.getName()));
							String x1 = ConfigKill.KILL_TEXT_LIST.get(_random.nextInt(ConfigKill.KILL_TEXT_LIST.size()) + 1);
							World.get().broadcastPacketToAll(new S_BlueMessage(0, String.format(x1, fightPc.getName(), L1PcInstance.this.getName())));
							fightPc.get_other().add_killCount(1);
							L1PcInstance.this.get_other().add_deathCount(1);
						}
					}
				}
			}

			// 安全區中
			if (isSafetyZone) {
				return;
			}
			// 戰鬥區中
			if (isCombatZone && lastAttacker instanceof L1PcInstance) {
 				return;
			}
			// 死亡逞罰
			if (!L1PcInstance.this.getMap().isEnabledDeathPenalty()) {
				return;
			}

			final boolean castle_area = L1CastleLocation.checkInAllWarArea(getX(), getY(), getMapId());
			if (castle_area) {// 戰爭旗中
				return;
			}

			// 正義質未滿
			if (L1PcInstance.this.getLawful() < 32767) {
				// 物品掉落判斷
				this.lostRate();
				
				// 技能掉落的判斷
				this.lostSkillRate();
			}
			
			
			// 經驗值掉落的判斷
			if (lastAttacker instanceof L1PcInstance) {
				this.expRate(true);
			} else {
				this.expRate(false);
			}
			
			// 參戰中
			if (isWar) {
				return;
			}
			
			if (fightPc != null) {
				if (fightPc.getClan() != null && getClan() != null) {
					if (WorldWar.get().isWar(fightPc.getClan().getClanName(), getClan().getClanName())) {
						return;
					}
				}
				if (fightPc.isSafetyZone()) {
					return;
				}
				if (fightPc.isCombatZone()) {
					return;
				}
				if ((L1PcInstance.this.getLawful() >= 0) && (L1PcInstance.this.isPinkName() == false)) {
					boolean isChangePkCount = false;
					//boolean isChangePkCountForElf = false;
					// 30000未滿場合PK增加
					if (fightPc.getLawful() < 30000) {
						fightPc.set_PKcount(fightPc.get_PKcount() + 1);
						isChangePkCount = true;
						if (fightPc.isElf() && L1PcInstance.this.isElf()) {
							fightPc.setPkCountForElf(fightPc.getPkCountForElf() + 1);
							//isChangePkCountForElf = true;
						}
					}
					fightPc.setLastPk();
					if (fightPc.isElf() && L1PcInstance.this.isElf()) {
						fightPc.setLastPkForElf();
					}

					// 處理
					// 公式發表各LVPK合變更
					// （PK側LV依存、高LV高）
					// 48-8k DK時點10k強
					// 60約20k強 6530k弱
					final int lawful = PcPkLawfulRules.pkLawful(fightPc.getLevel(),
							fightPc.getLawful(), this.pinkName);
					fightPc.setLawful(lawful);
					fightPc.sendPacketsAll(new S_Lawful(fightPc));
					if (lastAttacker instanceof L1PetInstance) {
						lastAttacker.setLawful(PcPkLawfulRules.pkLawful(
								lastAttacker.getLevel(), lastAttacker.getLawful()));
					}

					if (ConfigAlt.ALT_PUNISHMENT) {
						if (isChangePkCount && (fightPc.get_PKcount() >= 5) && (fightPc.get_PKcount() < 100)) {
							// PK回數%0。回數%1地獄行。
							fightPc.sendPackets(new S_BlueMessage(551, String.valueOf(fightPc.get_PKcount()), "100"));
							
						} else if (isChangePkCount && (fightPc.get_PKcount() >= 100)) {
							fightPc.beginHell(true);
						}
					}
					
				} else {
					setPinkName(false);
				}
			}

			/*if (PcDeleteList.get(L1PcInstance.this) == null) {
				PcDeleteList.put(L1PcInstance.this);// 5M
			}*/
		}
		
		/**
		 * <FONT COLOR="#0000ff">經驗值掉落判斷</FONT>
		 */
		private void expRate(boolean safe) {
			final L1ItemInstance item1 = getInventory().checkItemX(44060, 1);
			if (!safe && item1 != null) {
				getInventory().removeItem(item1, 1);// 刪除1個藥水
				sendPackets(new S_ServerMessage("\\fU你身上帶有" + item1.getName() + "，剛剛死掉沒有掉％！"));
				return;
			}
			deathPenalty(); // 經驗質逞罰

			setGresValid(true); // EXPG-RES有效

			if (getExpRes() == 0) {
				setExpRes(1);
			}
			
			onChangeExp();
		}
	
		/**
		 * <FONT COLOR="#0000ff">物品掉落判斷</FONT>
		 */
		private void lostRate() {
			final L1ItemInstance item2 = L1PcInstance.this.getInventory().checkItemX(44061, 1);
			if (item2 != null) {
				L1PcInstance.this.getInventory().removeItem(item2, 1);// 刪除1個
				sendPackets(new S_ServerMessage("\\fU你身上帶有" + item2.getName() + "，剛剛死掉沒有噴裝！"));
				return;
			}
			
			// 產生物品掉落機率
			// 正義質32000以上0%、每-1000增加0.4%
			// 正義質小於0 每-1000增加0.8%
			// 正義質-32000以下 最高51.2%掉落率
			int lostRate = ((int) ((L1PcInstance.this.getLawful() + 32768D) / 1000D - 65D)) << 2;

			if (lostRate < 0) {
				lostRate *= -1;
				if (L1PcInstance.this.getLawful() < 0) {
					//lostRate *= 2;
					lostRate = lostRate << 1;
				}
				final int rnd = _random.nextInt(1000) + 1;
//				if (rnd <= lostRate) {
				if (rnd <= 500) {
					int count = 0;
					int lawful = L1PcInstance.this.getLawful();
					if (lawful <= -32768) {// 小於-30000掉落1~5件
						count = _random.nextInt(5) + 1;

					} else if (lawful > -32768 && lawful <= -30000) {// 小於-30000掉落1~3件
						count = _random.nextInt(4) + 1;

					} else if (lawful > -30000 && lawful <= -20000) {// 小於-20000掉落1~3件
						count = _random.nextInt(3) + 1;

					} else if (lawful > -20000 && lawful <= -10000) {// 小於-10000掉落1~2件
						count = _random.nextInt(2) + 1;

					} else if (lawful > -10000 && lawful <= -0) {// 小於0掉落1件
						count = _random.nextInt(1) + 1;
					} else if (lawful < 32767) {
						count = (_random.nextInt(1000) + 1) < 20 ? 1 : 0;
					}
					
					if (count > 0) {
						L1PcInstance.this.caoPenaltyResult(count);
					}
				}
			}
		}
		
		/**
		 * <FONT COLOR="#0000ff">死亡技能遺失判斷</FONT>
		 */
		private void lostSkillRate() {
			// 人物擁有技能數量
			int skillCount = L1PcInstance.this._skillListState.size();
			
			// 技能數量大於0
			if (skillCount > 0) {
				// 預計掉落技能數量
				int count = 0;
				// 人物正義質
				int lawful = getLawful();
				
				// 引用隨機質 0 ~ 199
				int random = _random.nextInt(200);

				if (lawful <= -32768) {
					count = _random.nextInt(4) + 1;// 隨機質 小於 技能數量
					
				} else if (lawful > -32768 && lawful <= -30000) {
					if (random <= (skillCount + 1)) {
						count = _random.nextInt(3) + 1;// 隨機質 小於 技能數量
					}
					
				} else if (lawful > -30000 && lawful <= -20000) {
					if (random <= ((skillCount >> 1) + 1)) {// 隨機質 小於 (技能數量 / 2)
						count = _random.nextInt(2) + 1;
					}
					
				} else if (lawful > -20000 && lawful <= -10000) {
					if (random <= ((skillCount >> 2) + 1)) {// 隨機質 小於 (技能數量 / 4)
						count = 1;
					}
				}
				
				if (count > 0) {
					delSkill(count);
				}
			}
		}
	}

	/**
	 * <FONT COLOR="#0000ff">死亡掉落物品</FONT>
	 * @param count 掉落數量
	 */
	private void caoPenaltyResult(final int count) {
		for (int i = 0; i < count; i++) {
			final L1ItemInstance item = getInventory().caoPenalty();
			if (item != null) {
				item.set_showId(get_showId());
				
				final int x = getX();
				final int y = getY();
				final short m = getMapId(); 
				getInventory().tradeItem(
						item,
						item.isStackable() ? item.getCount() : 1,// 物件不可堆疊 數量:1 可堆疊 數量:全部
						World.get().getInventory(x, y, m)
						);
				// 638 您損失了 %0。
				sendPackets(new S_ServerMessage(638, item.getLogName()));
				WriteLogTxt.OtherLog("死亡處罰物品掉落", "玩家" + ":【 " + L1PcInstance.this.getName() + " 】 " + "死亡遺失道具" + "【 "
						+ item.getName() + " 】" + "(時間" + new Timestamp(System.currentTimeMillis()) + ")");
			}
		}
	}

	/**
	 * <FONT COLOR="#0000ff">死亡技能遺失</FONT>
	 * @param count 掉落數量
	 */
	private void delSkill(final int count) {
		for (int i = 0; i < count; i++) {
			// 隨機取得 INDEX 位置點
			int index = _random.nextInt(this._skillListState.size());
			// 取回隨機位置點技能編號
			Integer skillid = this._skillListState.get(index);
			
			if (this._skillListState.removeSkillId(skillid)) {
				final L1Skills skill = SkillsTable.get().getTemplate(skillid);
				if (skill != null) {
					WriteLogTxt.OtherLog("死亡處罰技能掉落", "玩家" + ":【 " + L1PcInstance.this.getName() + " 】 " + "死亡遺失技能" + "【 "
							+ skill.getName() + " 】" + "(時間" + new Timestamp(System.currentTimeMillis()) + ")");
				}
				this.sendPackets(new S_DelSkill(this, skillid));
				CharSkillReading.get().spellLost(this.getId(), skillid);
			}
		}
	}

	/**
	 * <FONT COLOR="#0000ff">復活移出死亡清單</FONT>
	 */
	public void stopPcDeleteTimer() {
		this.setDead(false);
		// 加入死亡清單
		set_delete_time(0);
	}
	
	/**
	 * <FONT COLOR="#0000ff">是否在參加攻城戰中</FONT>
	 * @return true:是 false:不是
	 */
	public boolean castleWarResult() {
		if ((this.getClanid() != 0) && this.isCrown()) { // 具有血盟的王族
			final L1Clan clan = WorldClan.get().getClan(this.getClanname());
			if (clan.getCastleId() == 0) {
				// 取回全部戰爭清單
				for (final L1War war : WorldWar.get().getWarList()) {
					final int warType = war.getWarType();
					final boolean isInWar = war.checkClanInWar(this.getClanname());
					final boolean isAttackClan = war.checkAttackClan(this.getClanname());
					if ((this.getId() == clan.getLeaderId()) && // 攻城戰中 攻擊方盟主死亡 退出戰爭
							(warType == 1) && isInWar && isAttackClan) {
						final String enemyClanName = war.getEnemyClanName(this.getClanname());
						if (enemyClanName != null) {
							war.ceaseWar(this.getClanname(), enemyClanName); // 結束
						}
						break;
					}
				}
			}
		}

		int castleId = 0;
		boolean isNowWar = false;
		castleId = L1CastleLocation.getCastleIdByArea(this);
		if (castleId != 0) { // 戰爭範圍旗幟內城堡ID
			isNowWar = ServerWarExecutor.get().isNowWar(castleId);
		}
		return isNowWar;
	}

	/**
	 * <FONT COLOR="#0000ff">是否在參加血盟戰爭中</FONT>
	 * @param lastAttacker
	 * @return true:是 false:不是
	 */
	public boolean simWarResult(final L1Character lastAttacker) {
		if (this.getClanid() == 0) { // 所屬
			return false;
		}
		
		L1PcInstance attacker = null;
		String enemyClanName = null;
		boolean sameWar = false;
		
		// 判斷主要攻擊者
		if (lastAttacker instanceof L1PcInstance) {// 攻擊者是玩家
			attacker = (L1PcInstance) lastAttacker;
			
		} else if (lastAttacker instanceof L1PetInstance) {// 攻擊者是寵物
			attacker = (L1PcInstance) ((L1PetInstance) lastAttacker).getMaster();
			
		} else if (lastAttacker instanceof L1SummonInstance) {// 攻擊者是 召換獸
			attacker = (L1PcInstance) ((L1SummonInstance) lastAttacker).getMaster();
			
		} else if (lastAttacker instanceof L1IllusoryInstance) {// 攻擊者是 分身
			attacker = (L1PcInstance) ((L1IllusoryInstance) lastAttacker).getMaster();

		} else if (lastAttacker instanceof L1EffectInstance) {// 攻擊者是 技能物件(火牢)
			attacker = (L1PcInstance) ((L1EffectInstance) lastAttacker).getMaster();
			
		} else {
			return false;
		}

		// 取回全部戰爭清單
		for (final L1War war : WorldWar.get().getWarList()) {
			final L1Clan clan = WorldClan.get().getClan(this.getClanname());

			final int warType = war.getWarType();
			final boolean isInWar = war.checkClanInWar(this.getClanname());
			if ((attacker != null) && (attacker.getClanid() != 0)) { // lastAttackerPC、、所屬中
				sameWar = war.checkClanInSameWar(this.getClanname(), attacker.getClanname());
			}

			if ((this.getId() == clan.getLeaderId()) && // 血盟主模擬戰中
					(warType == 2) && (isInWar == true)) {
				enemyClanName = war.getEnemyClanName(this.getClanname());
				if (enemyClanName != null) {
					war.ceaseWar(this.getClanname(), enemyClanName); // 結束
				}
			}

			if ((warType == 2) && sameWar) {// 模擬戰同戰爭參加中場合、
				return true;
			}
		}
		return false;
	}

	/**
	 * 經驗質恢復
	 */
	public void resExp() {
		final int oldLevel = this.getLevel();
		final long needExp = ExpTable.getNeedExpNextLevel(oldLevel);
		final long exp = PcExpPenaltyRules.resExpAmount(oldLevel, needExp);

		if (exp == 0) {
			return;
		}
		this.addExp(exp);
	}

	/**
	 * 經驗質逞罰
	 * @return
	 */
	private long deathPenalty() {
		final int oldLevel = this.getLevel();
		final long needExp = ExpTable.getNeedExpNextLevel(oldLevel);
		final long exp = PcExpPenaltyRules.deathPenaltyExp(oldLevel, needExp);

		if (exp == 0) {
			return 0;
		}
		this.addExp(-exp);
		return exp;
	}

	public int getOriginalEr() {
		return this._originalStats.getOriginalEr();
	}

	public int getEr() {
		return com.lineage.server.model.PcCombatStats.er(
				this.hasSkillEffect(STRIKER_GALE), this.isKnight(),
				this.isCrown(), this.isElf(), this.isDarkelf(), this.isWizard(),
				this.getLevel(), this.getDex(), this.getOriginalEr(),
				this.hasSkillEffect(DRESS_EVASION),
				this.hasSkillEffect(SOLID_CARRIAGE),
				this.hasSkillEffect(ADLV80_1), this.hasSkillEffect(ADLV80_2));
	}

	/**
	 * 使用的武器
	 * @return
	 */
	public L1ItemInstance getWeapon() {
		return this._weapon;
	}

	/**
	 * 使用的武器
	 * @param weapon
	 */
	public void setWeapon(final L1ItemInstance weapon) {
		this._weapon = weapon;
	}

	/**
	 * 傳回任務狀態類
	 * @return
	 */
	public L1PcQuest getQuest() {
		return this._componentRefState.getQuest();
	}

	/**
	 * 傳回選單命令執行類
	 * @return
	 */
	public L1ActionPc getAction() {
		return this._componentRefState.getAction();
	}

	/**
	 * 傳回寵物選單命令執行類
	 * @return
	 */
	public L1ActionPet getActionPet() {
		return this._componentRefState.getActionPet();
	}

	/**
	 * 傳回召喚獸選單命令執行類
	 * @return
	 */
	public L1ActionSummon getActionSummon() {
		return this._componentRefState.getActionSummon();
	}

	/**
	 * 王族
	 * @return
	 */
	public boolean isCrown() {
		return ((this.getClassId() == CLASSID_PRINCE) || 
				(this.getClassId() == CLASSID_PRINCESS));
	}

	/**
	 * 騎士
	 * @return
	 */
	public boolean isKnight() {
		return ((this.getClassId() == CLASSID_KNIGHT_MALE) || 
				(this.getClassId() == CLASSID_KNIGHT_FEMALE));
	}

	/**
	 * 精靈
	 * @return
	 */
	public boolean isElf() {
		return ((this.getClassId() == CLASSID_ELF_MALE) || 
				(this.getClassId() == CLASSID_ELF_FEMALE));
	}

	/**
	 * 法師
	 * @return
	 */
	public boolean isWizard() {
		return ((this.getClassId() == CLASSID_WIZARD_MALE) || 
				(this.getClassId() == CLASSID_WIZARD_FEMALE));
	}

	/**
	 * 黑暗精靈
	 * @return
	 */
	public boolean isDarkelf() {
		return ((this.getClassId() == CLASSID_DARK_ELF_MALE) || 
				(this.getClassId() == CLASSID_DARK_ELF_FEMALE));
	}

	private ClientExecutor _netConnection = null;
	private int _classId;
	private int _type;
	private long _exp;
	// 業力/拒絕清單零件（實體拆解第七十一輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcKarmaExcludingState _karmaExcludingState = new PcKarmaExcludingState();
	// GM 旗標零件（實體拆解第六十四輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcGmState _gmState = new PcGmState();
	// 武器類型/隊伍編號零件（實體拆解第六十六輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcWeaponPartyState _weaponPartyState = new PcWeaponPartyState();
	private final L1PcInventory _inventory;
	private final L1DwarfInventory _dwarf;
	private final L1DwarfForElfInventory _dwarfForElf;
	private L1ItemInstance _weapon;
	// 隊伍參照零件（實體拆解第六十八輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcPartyRefState _partyRefState = new PcPartyRefState();
	// 交易狀態零件（實體拆解第二十八輪抽出）；上限 16 與清單本體等既有行為保留，外部介面不變。
	private final PcTradeState _tradeState = new PcTradeState();
	// 暫存 objid/狀態旗標零件（實體拆解第五十七輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcTempFlagState _tempFlagState = new PcTempFlagState();
	// 元件參照零件（實體拆解第六十九輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcComponentRefState _componentRefState = new PcComponentRefState();

	
	private String _accountName; // ● 

	public String getAccountName() {
		return this._accountName;
	}

	public void setAccountName(final String s) {
		this._accountName = s;
	}

	// base 能力狀態零件（實體拆解第十六輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcBaseStats _baseStats = new PcBaseStats();

	public void resetBaseMaxHp() {
		int set = CalcInitHpMp.calcInitHp(this);
		int i = this.getLevel();
		this._baseStats.setBaseMaxHp(set);
		this.setMaxHp(set);
		while (i > 0) {
			i--;
			set += CalcStat.calcStatHp(this.getType(), this.getBaseMaxHp(), this.getBaseCon(), this.getOriginalHpup());
		}
		this._baseStats.setBaseMaxHp(set);
		this.setMaxHp(set);
	}
	public int getBaseMaxHp() {
		return this._baseStats.getBaseMaxHp();
	}


	public void addBaseMaxHp(int i) {
		i = PcBaseStats.clampBaseMaxHp(i + this.getBaseMaxHp());
		this.addMaxHp(i - this.getBaseMaxHp());
		this._baseStats.setBaseMaxHp(i);
	}

	public void resetBaseMaxMp() {
		short set = (short) CalcInitHpMp.calcInitMp(this);
		int i = this.getLevel();
		this._baseStats.setBaseMaxMp(set);
		this.setMaxMp(set);
		while (i > 0) {
			i--;
			set += CalcStat.calcStatMp(this.getType(), this.getBaseMaxMp(), this.getBaseWis(), this.getOriginalMpup());
		}
		this._baseStats.setBaseMaxMp(set);
		this.setMaxMp(set);
	}
	public short getBaseMaxMp() {
		return this._baseStats.getBaseMaxMp();
	}


	public void addBaseMaxMp(short i) {
		i = PcBaseStats.clampBaseMaxMp((short) (i + this.getBaseMaxMp()));
		this.addMaxMp(i - this.getBaseMaxMp());
		this._baseStats.setBaseMaxMp(i);
	}

	public int getBaseAc() {
		return this._baseStats.getBaseAc();
	}

	public int getOriginalAc() {
		return this._originalStats.getOriginalAc();
	}

	public int getBaseStr() {
		return this._baseStats.getBaseStr();
	}


	public void addBaseStr(int i) {
		i = PcBaseStats.clampBaseAbility(i + this.getBaseStr());
		this.addStr(i - this.getBaseStr());
		this._baseStats.setBaseStr(i);
	}

	public int getBaseCon() {
		return this._baseStats.getBaseCon();
	}


	public void addBaseCon(int i) {
		i = PcBaseStats.clampBaseAbility(i + this.getBaseCon());
		this.addCon(i - this.getBaseCon());
		this._baseStats.setBaseCon(i);
	}

	public int getBaseDex() {
		return this._baseStats.getBaseDex();
	}


	public void addBaseDex(int i) {
		i = PcBaseStats.clampBaseAbility(i + this.getBaseDex());
		this.addDex(i - this.getBaseDex());
		this._baseStats.setBaseDex(i);
	}

	public int getBaseCha() {
		return this._baseStats.getBaseCha();
	}


	public void addBaseCha(int i) {
		i = PcBaseStats.clampBaseAbility(i + this.getBaseCha());
		this.addCha(i - this.getBaseCha());
		this._baseStats.setBaseCha(i);
	}

	public int getBaseInt() {
		return this._baseStats.getBaseInt();
	}


	public void addBaseInt(int i) {
		i = PcBaseStats.clampBaseAbility(i + this.getBaseInt());
		this.addInt(i - this.getBaseInt());
		this._baseStats.setBaseInt(i);
	}

	public int getBaseWis() {
		return this._baseStats.getBaseWis();
	}


	public void addBaseWis(int i) {
		i = PcBaseStats.clampBaseAbility(i + this.getBaseWis());
		this.addWis(i - this.getBaseWis());
		this._baseStats.setBaseWis(i);
	}

	////////////////////////////////////////////////////////////////////////////////////////
	
	// original 能力/補正狀態零件（實體拆解第十五輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcOriginalStats _originalStats = new PcOriginalStats();

	public int getOriginalStr() {
		return this._originalStats.getOriginalStr();
	}

	public void setOriginalStr(final int i) {
		this._originalStats.setOriginalStr(i);
	}

	public int getOriginalCon() {
		return this._originalStats.getOriginalCon();
	}

	public void setOriginalCon(final int i) {
		this._originalStats.setOriginalCon(i);
	}

	public int getOriginalDex() {
		return this._originalStats.getOriginalDex();
	}

	public void setOriginalDex(final int i) {
		this._originalStats.setOriginalDex(i);
	}

	public int getOriginalCha() {
		return this._originalStats.getOriginalCha();
	}

	public void setOriginalCha(final int i) {
		this._originalStats.setOriginalCha(i);
	}

	public int getOriginalInt() {
		return this._originalStats.getOriginalInt();
	}

	public void setOriginalInt(final int i) {
		this._originalStats.setOriginalInt(i);
	}

	public int getOriginalWis() {
		return this._originalStats.getOriginalWis();
	}

	public void setOriginalWis(final int i) {
		this._originalStats.setOriginalWis(i);
	}

	public int getOriginalDmgup() {
		return this._originalStats.getOriginalDmgup();
	}

	public int getOriginalBowDmgup() {
		return this._originalStats.getOriginalBowDmgup();
	}

	public int getOriginalHitup() {
		return this._originalStats.getOriginalHitup();
	}

	public int getOriginalBowHitup() {
		return this._originalStats.getOriginalBowHitup();
	}

	public int getOriginalMr() {
		return this._originalStats.getOriginalMr();
	}

	public int getOriginalMagicHit() {
		return this._originalStats.getOriginalMagicHit();
	}

	public int getOriginalMagicCritical() {
		return this._originalStats.getOriginalMagicCritical();
	}

	public int getOriginalMagicConsumeReduction() {
		return this._originalStats.getOriginalMagicConsumeReduction();
	}

	public int getOriginalMagicDamage() {
		return this._originalStats.getOriginalMagicDamage();
	}

	public int getOriginalHpup() {
		return this._originalStats.getOriginalHpup();
	}

	public int getOriginalMpup() {
		return this._originalStats.getOriginalMpup();
	}

	public int getBaseDmgup() {
		return this._baseStats.getBaseDmgup();
	}

	public int getBaseBowDmgup() {
		return this._baseStats.getBaseBowDmgup();
	}

	public int getBaseHitup() {
		return this._baseStats.getBaseHitup();
	}

	public int getBaseBowHitup() {
		return this._baseStats.getBaseBowHitup();
	}

	public int getBaseMr() {
		return this._baseStats.getBaseMr();
	}

	// 暫時能力/成長計數零件（實體拆解第三十輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcAdvenStatsState _advenStatsState = new PcAdvenStatsState();

	/**
	 * 暫時增加的HP
	 * @return
	 */
	public int getAdvenHp() {
		return this._advenStatsState.getAdvenHp();
	}

	/**
	 * 暫時增加的HP
	 * @param i
	 */
	public void setAdvenHp(final int i) {
		this._advenStatsState.setAdvenHp(i);
	}


	/**
	 * 暫時增加的MP
	 * @return
	 */
	public int getAdvenMp() {
		return this._advenStatsState.getAdvenMp();
	}

	/**
	 * 暫時增加的MP
	 * @param i
	 */
	public void setAdvenMp(final int i) {
		this._advenStatsState.setAdvenMp(i);
	}


	public int getHighLevel() {
		return this._advenStatsState.getHighLevel();
	}

	public void setHighLevel(final int i) {
		this._advenStatsState.setHighLevel(i);
	}


	/**
	 * 升級點數使用次數
	 * @return
	 */
	public int getBonusStats() {
		return this._advenStatsState.getBonusStats();
	}

	/**
	 * 設置升級點數使用次數
	 * @param i
	 */
	public void setBonusStats(final int i) {
		this._advenStatsState.setBonusStats(i);
	}


	/**
	 * 萬能藥使用次數
	 * @return
	 */
	public int getElixirStats() {
		return this._advenStatsState.getElixirStats();
	}

	/**
	 * 設置萬能藥使用次數
	 * @param i
	 */
	public void setElixirStats(final int i) {
		this._advenStatsState.setElixirStats(i);
	}

	// 人物檔案雜項狀態零件（實體拆解第三十一輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcProfileState _profileState = new PcProfileState();

	/**
	 * 精靈屬性
	 * @return
	 */
	public int getElfAttr() {
		return this._profileState.getElfAttr();
	}

	public void setElfAttr(final int i) {
		this._profileState.setElfAttr(i);
	}


	public int getExpRes() {
		return this._profileState.getExpRes();
	}

	public void setExpRes(final int i) {
		this._profileState.setExpRes(i);
	}


	public int getPartnerId() {
		return this._profileState.getPartnerId();
	}

	public void setPartnerId(final int i) {
		this._profileState.setPartnerId(i);
	}


	/**
	 * 人物連線狀態
	 * @return
	 */
	public int getOnlineStatus() {
		return this._profileState.getOnlineStatus();
	}

	/**
	 * 設置人物連線狀態
	 * @param i
	 */
	public void setOnlineStatus(final int i) {
		this._profileState.setOnlineStatus(i);
	}


	public int getHomeTownId() {
		return this._profileState.getHomeTownId();
	}

	public void setHomeTownId(final int i) {
		this._profileState.setHomeTownId(i);
	}


	/**
	 * 貢獻度
	 * @return
	 */
	public int getContribution() {
		return this._profileState.getContribution();
	}

	/**
	 * 貢獻度
	 * @param i
	 */
	public void setContribution(final int i) {
		this._profileState.setContribution(i);
	}


	/**
	 * 地獄滯留時間
	 * @return
	 */
	public int getHellTime() {
		return this._profileState.getHellTime();
	}

	/**
	 * 地獄滯留時間
	 * @param i
	 */
	public void setHellTime(final int i) {
		this._profileState.setHellTime(i);
	}


	public boolean isBanned() {
		return this._profileState.isBanned();
	}

	public void setBanned(final boolean flag) {
		this._profileState.setBanned(flag);
	}


	/**
	 * 傳回滿腹度
	 * @return
	 */
	public int get_food() {
		return this._profileState.get_food();
	}

	/**
	 * 設置滿腹度
	 * @param i
	 */
	public void set_food(int i) {
		this._profileState.set_food(i);
	}

	public L1EquipmentSlot getEquipSlot() {
		return this._componentRefState.getEquipSlot();
	}

	/**
	 * 加載指定PC資料
	 * @param charName PC名稱
	 * @return
	 */
	public static L1PcInstance load(final String charName, ClientExecutor _client) {
		L1PcInstance result = null;
		try {
			result = CharacterTable.get().loadCharacter(charName, _client);
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
		return result;
	}

	/**
	 * 人物資料存檔
	 *
	 * @throws Exception
	 */
	public void save() throws Exception {
		if (isGhost()) {
			return;
		}
		
		if (isInCharReset()) {
			return;
		}
		
		// 其它事件紀錄
		if (_other != null) {
			CharOtherReading.get().storeOther(getId(), _other);
		}

		CharacterTable.get().storeCharacter(this);
	}

	/**
	 * 背包資料存檔
	 */
	public void saveInventory() {
		for (final L1ItemInstance item : getInventory().getItems()) {
			getInventory().saveItem(item, item.getRecordingColumns());
		}
	}

	public double getMaxWeight() {
		return PcWeightRules.maxWeight(getStr(), getCon(), get_weightUP(),
				getWeightReduction(), hasSkillEffect(DECREASE_WEIGHT),
				getOriginalStrWeightReduction(), getOriginalConWeightReduction(),
				ConfigRate.RATE_WEIGHT_LIMIT);
	}

	/**
	 * 神聖疾走效果
	 * 行走加速效果
	 * 風之疾走效果
	 * @return
	 */
	public boolean isFastMovable() {
		return (this.hasSkillEffect(HOLY_WALK)
				|| this.hasSkillEffect(MOVING_ACCELERATION)
				|| this.hasSkillEffect(WIND_WALK));
	}

	/**
	 * 勇敢藥水效果
	 * @return
	 */
	public boolean isBrave() {
		return this.hasSkillEffect(STATUS_BRAVE);
	}

	/**
	 * 精靈餅乾效果
	 * @return
	 */
	public boolean isElfBrave() {
		return this.hasSkillEffect(STATUS_ELFBRAVE);
	}
	
	/**
	 * 巧克力蛋糕效果
	 * @return
	 */
	public boolean isBraveX() {
		return this.hasSkillEffect(STATUS_BRAVE3);
	}

	/**
	 * 加速效果
	 * @return
	 */
	public boolean isHaste() {
		return (this.hasSkillEffect(STATUS_HASTE) || 
				this.hasSkillEffect(HASTE) ||
				this.hasSkillEffect(GREATER_HASTE) || 
				(this.getMoveSpeed() == 1));
	}

	// 隱身延遲計數零件（實體拆解第五十八輪抽出）；monitor/排程留原處，舊方法轉呼叫，外部介面不變。
	private final PcInvisDelayState _invisDelayState = new PcInvisDelayState();

	public boolean isInvisDelay() {
		return this._invisDelayState.isInvisDelay();
	}

	private Object _invisTimerMonitor = new Object();

	public void addInvisDelayCounter(final int counter) {
		synchronized (this._invisTimerMonitor) {
			this._invisDelayState.addInvisDelayCounter(counter);
		}
	}

	private static final long DELAY_INVIS = PcSkillCooldownRules.INVIS_DELAY_MILLIS;

	/**
	 * 啟用隱身時間軸設置
	 */
	public void beginInvisTimer() {
		this.addInvisDelayCounter(1);
		PcOtherThreadPool.get().pcSchedule(new L1PcInvisDelay(this.getId()), DELAY_INVIS);
	}

	public synchronized void addExp(final long exp) {
		final long newexp = _exp + exp;
		_exp = newexp;
	}

	/**
	 * 增加貢獻度
	 * @param contribution
	 */
	public synchronized void addContribution(final int contribution) {
		this._profileState.addContribution(contribution);
	}

	/**
	 * 等級提升的判斷
	 * @param gap
	 */
	private void levelUp(final int gap) {
		resetLevel();
		for (int i = 0; i < gap; i++) {
			final short randomHp = 
					CalcStat.calcStatHp(getType(), getBaseMaxHp(), getBaseCon(), getOriginalHpup());
			final short randomMp = 
					CalcStat.calcStatMp(getType(), getBaseMaxMp(), getBaseWis(), getOriginalMpup());
			addBaseMaxHp(randomHp);
			addBaseMaxMp(randomMp);
		}

		resetBaseHitup();
		resetBaseDmgup();
		resetBaseAc();
		resetBaseMr();
		if (getLevel() > getHighLevel()) {
			setHighLevel(getLevel());
		}

		setCurrentHp(getMaxHp());
		setCurrentMp(getMaxMp());

		try {
			// 人物資料存檔
			save();

		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
			
		} finally {
			// 更新人物資訊
			sendPackets(new S_OwnCharStatus(this));
			if (lvReward.START) {
				Reward.getItem(this);// 升及獎勵
			}
			if (lvreward_Trial.START) {
				Reward1.getItem(this);// 升及獎勵(任務)
			}
			// 自动学习技能
			if (ConfigOther.AutoAddSkill) {
				if (AutoAddSkillTable.getSetList() != null) {
					AutoAddSkillTable.forAutoAddSkill(this);
				}
			}
			// 地圖等級限制判斷
			final MapLevelStorage mapLevel = MapLevelTable.get();
			mapLevel.get_level(getMapId(), this);
			showWindows();
		}
		if ((getLevel() == 50 || getLevel() == 55 || getLevel() == 60 || getLevel() == 65 || getLevel() == 70 || getLevel() == 75 || getLevel() == 80) && !isGm()) {
			World.get().broadcastPacketToAll(new S_ServerMessage("\\fY玩家【" + getName() + "】經過不懈的努力終於達到了 " + getLevel() + " 級！！"));
			sendPacketsAll(new S_SkillSound(getId(), 2047));
		}
	}

	/**
	 * 判斷是否展示視窗<BR>
	 * 能力質/任務
	 */
	public void showWindows() {
		
		if (power()) {
			this.sendPackets(new S_Bonusstats(this.getId()));
			
		}
			
			
//		// 任務/副本系統啟動
//		if (QuestSet.ISQUEST) {
//			// 判斷是否出現任務提示視窗
//			int quest = QuestTable.get().levelQuest(this, this.getLevel());
//			if (quest > 0) {
//				// 展示任務室窗
//				isWindows();
//				
//			} else {
//				// 判斷是否出現能力選取視窗
//				if (power()) {
//					this.sendPackets(new S_Bonusstats(this.getId()));
//				}
//			}
//			
//		} else {
//			// 判斷是否出現能力選取視窗
//			if (power()) {
//				this.sendPackets(new S_Bonusstats(this.getId()));
//			}
//		}
	}

	/**
	 * 展示任務室窗
	 */
	public void isWindows() {
		// 判斷是否出現能力選取視窗
		if (power()) {// 是
			this.sendPackets(new S_NPCTalkReturn(this.getId(), "y_qs_10"));
			
		} else {// 不是
			this.sendPackets(new S_NPCTalkReturn(this.getId(), "y_qs_00"));
		}
	}

	/**
	 * 判斷是否出現能力選取視窗
	 * @return
	 */
	public boolean power() {
		if (this.getLevel() >= 51) {
			if (this.getLevel() - 50 > this.getBonusStats()) {
				int power = getBaseStr() + getBaseDex() + getBaseCon() + getBaseInt() + getBaseWis() + getBaseCha();
				if (power < ConfigAlt.POWER * 6) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * 等級下降
	 * @param gap
	 */
	private void levelDown(final int gap) {
		this.resetLevel();

		for (int i = 0; i > gap; i--) {
			// 時值為、base值0設定
			final short randomHp = CalcStat.calcStatHp(this.getType(), 0, this.getBaseCon(), this.getOriginalHpup());
			final short randomMp = CalcStat.calcStatMp(this.getType(), 0, this.getBaseWis(), this.getOriginalMpup());
			this.addBaseMaxHp((short) -randomHp);
			this.addBaseMaxMp((short) -randomMp);
		}
		
		if (this.getLevel() == 1) {
			final int initHp = CalcInitHpMp.calcInitHp(this);
			final int initMp = CalcInitHpMp.calcInitMp(this);
			this.addBaseMaxHp((short) -this.getBaseMaxHp());
			this.addBaseMaxHp((short) initHp);
			this.setCurrentHp((short) initHp);
			this.addBaseMaxMp((short) -this.getBaseMaxMp());
			this.addBaseMaxMp((short) initMp);
			this.setCurrentMp((short) initMp);
		}
		
		this.resetBaseHitup();
		this.resetBaseDmgup();
		this.resetBaseAc();
		this.resetBaseMr();

		try {
			// 存入資料
			this.save();
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
			
		} finally {
			// 更新人物資訊
			sendPackets(new S_OwnCharStatus(this));

			// 地圖等級限制判斷
			final MapLevelStorage mapLevel = MapLevelTable.get();
			mapLevel.get_level(getMapId(), this);
		}
	}

	// 鬼魂模式狀態零件（實體拆解第十八輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcGhostState _ghostState = new PcGhostState();
	
	// 其他經驗/名稱零件（實體拆解第五十四輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcOtherState _otherState = new PcOtherState();
	/**获取经验增加--不永久储存**/
	public int getOtherExpByItem() {
		return this._otherState.getOtherExpByItem();
	}
	/**获取经验增加--不永久储存**/
	public void setOtherExpByItem(int i) {
		this._otherState.setOtherExpByItem(i);
	}

	/**
	 * 鬼魂狀態
	 * @return
	 */
	public boolean isGhost() {
		return this._ghostState.isGhost();
	}
	
	/**
	 * 設置鬼魂狀態
	 * @param flag
	 */
	private void setGhost(final boolean flag) {
		this._ghostState.setGhost(flag);
	}


	/**
	 * 鬼魂狀態時間
	 * @return
	 */
	public int get_ghostTime() {
		return this._ghostState.get_ghostTime();
	}
	
	/**
	 * 設置鬼魂狀態時間
	 * @param ghostTime
	 */
	public void set_ghostTime(final int ghostTime) {
		this._ghostState.set_ghostTime(ghostTime);
	}


	/**
	 * 鬼魂狀態NPC對話允許
	 * @return
	 */
	public boolean isGhostCanTalk() {
		return this._ghostState.isGhostCanTalk();
	}

	/**
	 * 設置鬼魂狀態NPC對話允許
	 * @param flag
	 */
	private void setGhostCanTalk(final boolean flag) {
		this._ghostState.setGhostCanTalk(flag);
	}


	/**
	 * 準備鬼魂狀態解除
	 * @return
	 */
	public boolean isReserveGhost() {
		return this._ghostState.isReserveGhost();
	}

	/**
	 * 準備鬼魂狀態解除
	 * @param flag
	 */
	private void setReserveGhost(final boolean flag) {
		this._ghostState.setReserveGhost(flag);
	}

	/**
	 * 鬼魂模式傳送
	 * @param locx
	 * @param locy
	 * @param mapid
	 * @param canTalk
	 */
	public void beginGhost(final int locx, final int locy, final short mapid, final boolean canTalk) {
		this.beginGhost(locx, locy, mapid, canTalk, 0);
	}

	/**
	 * 鬼魂模式傳送
	 * @param locx
	 * @param locy
	 * @param mapid
	 * @param canTalk
	 * @param sec
	 */
	public void beginGhost(final int locx, final int locy, final short mapid, final boolean canTalk,
			final int sec) {
		if (this.isGhost()) {
			return;
		}
		this.setGhost(true);
		this._ghostState.saveLocation(this.getX(), this.getY(), this.getMapId(), this.getHeading());
		this.setGhostCanTalk(canTalk);
		L1Teleport.teleport(this, locx, locy, mapid, 5, true);
		if (sec > 0) {
			this.set_ghostTime(sec);
		}
	}

	/**
	 * 離開鬼魂模式(傳送回出發點)
	 */
	public void makeReadyEndGhost() {
		this.setReserveGhost(true);
		L1Teleport.teleport(this, this._ghostState.getGhostSaveLocX(), this._ghostState.getGhostSaveLocY(),
				this._ghostState.getGhostSaveMapId(), this._ghostState.getGhostSaveHeading(), true);
	}

	/**
	 * 結束鬼魂模式
	 */
	public void endGhost() {
		this.set_ghostTime(-1);
		this.setGhost(false);
		this.setGhostCanTalk(true);
		this.setReserveGhost(false);
	}


	/**
	 * 地獄以外居地獄強制移動
	 * @param isFirst
	 */
	public void beginHell(final boolean isFirst) {
		// 地獄以外居地獄強制移動
		if (this.getMapId() != 666) {
			final int locx = 32701;
			final int locy = 32777;
			final short mapid = 666;
			L1Teleport.teleport(this, locx, locy, mapid, 5, false);
		}

		if (isFirst) {
			if (this.get_PKcount() <= 10) {
				this.setHellTime(300);
				
			} else {
				this.setHellTime(300 * (this.get_PKcount() - 10) + 300);
			}
			// 552 因為你已經殺了 %0 人所以被打入地獄。 你將在這裡停留 %1 分鐘。
			this.sendPackets(new S_BlueMessage(552, String.valueOf(this.get_PKcount()), String.valueOf(this.getHellTime() / 60)));

		} else {
			// 637 你必須在此地停留 %0 秒。
			this.sendPackets(new S_BlueMessage(637, String.valueOf(this.getHellTime())));
		}
	}

	/**
	 * 地獄時間終止
	 */
	public void endHell() {
		// 地獄時間終止 返回然柳村
		final int[] loc = L1TownLocation.getGetBackLoc(L1TownLocation.TOWNID_ORCISH_FOREST);
		L1Teleport.teleport(this, loc[0], loc[1], (short) loc[2], 5, true);
		
		try {
			this.save();
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
	}

	@Override
	public void setPoisonEffect(final int effectId) {
		this.sendPackets(new S_Poison(this.getId(), effectId));

		if (!this.isGmInvis() && !this.isGhost() && !this.isInvisble()) {
			this.broadcastPacketAll(new S_Poison(this.getId(), effectId));
		}
	}

	@Override
	public void healHp(final int pt) {
		super.healHp(pt);

		this.sendPackets(new S_HPUpdate(this));
	}

	@Override
	public int getKarma() {
		return this._karmaExcludingState.getKarma();
	}

	@Override
	public void setKarma(final int i) {
		this._karmaExcludingState.setKarma(i);
	}

	public void addKarma(final int i) {
		this._karmaExcludingState.addKarma(i);
	}

	public int getKarmaLevel() {
		return this._karmaExcludingState.getKarmaLevel();
	}

	public int getKarmaPercent() {
		return this._karmaExcludingState.getKarmaPercent();
	}

	// 最終 PK 時間零件（實體拆解第四十八輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcLastPkState _lastPkState = new PcLastPkState();

	/**
	 * 最終PK時間返。
	 *
	 * @return _lastPk
	 *
	 */
	public Timestamp getLastPk() {
		return this._lastPkState.getLastPk();
	}

	/**
	 * 最終PK時間設定。
	 *
	 * @param time
	 *            最終PK時間（Timestamp型） 解除場合null代入
	 */
	public void setLastPk(final Timestamp time) {
		this._lastPkState.setLastPk(time);
	}

	/**
	 * 最終PK時間現在時刻設定。
	 */
	public void setLastPk() {
		this._lastPkState.setLastPk();
	}

	/**
	 * 手配中返。
	 *
	 * @return 手配中、true
	 */
	public boolean isWanted() {
		return this._lastPkState.isWanted(System.currentTimeMillis());
	}


	public Timestamp getLastPkForElf() {
		return this._lastPkState.getLastPkForElf();
	}

	public void setLastPkForElf(final Timestamp time) {
		this._lastPkState.setLastPkForElf(time);
	}

	public void setLastPkForElf() {
		this._lastPkState.setLastPkForElf();
	}

	public boolean isWantedForElf() {
		return this._lastPkState.isWantedForElf(System.currentTimeMillis());
	}

	/**
	 * 職業魔法等級
	 */
	@Override
	public int getMagicLevel() {
		return this.getClassFeature().getMagicLevel(this.getLevel());
	}

	// 負重狀態零件（實體拆解第十二輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcWeightState _weightState = new PcWeightState();

	public double get_weightUP() {
		return this._weightState.get_weightUP();
	}

	public void add_weightUP(final int i) {
		this._weightState.add_weightUP(i);
	}

	public int getWeightReduction() {
		return this._weightState.getWeightReduction();
	}

	public void addWeightReduction(final int i) {
		this._weightState.addWeightReduction(i);
	}

	public int getOriginalStrWeightReduction() {
		return this._weightState.getOriginalStrWeightReduction();
	}

	public int getOriginalConWeightReduction() {
		return this._weightState.getOriginalConWeightReduction();
	}

	// 加速裝備/G-RES 有效零件（實體拆解第五十九輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcHasteGresState _hasteGresState = new PcHasteGresState();

	/**
	 * 裝備有加速能力裝備(裝備數量)
	 * @return
	 */
	public int getHasteItemEquipped() {
		return this._hasteGresState.getHasteItemEquipped();
	}

	/**
	 * 裝備有加速能力裝備(裝備數量)
	 * @param i
	 */
	public void addHasteItemEquipped(final int i) {
		this._hasteGresState.addHasteItemEquipped(i);
	}

	public void removeHasteSkillEffect() {
		if (this.hasSkillEffect(SLOW)) {
			this.removeSkillEffect(SLOW);
		}
		
		if (this.hasSkillEffect(MASS_SLOW)) {
			this.removeSkillEffect(MASS_SLOW);
		}
		
		if (this.hasSkillEffect(ENTANGLE)) {
			this.removeSkillEffect(ENTANGLE);
		}
		
		if (this.hasSkillEffect(HASTE)) {
			this.removeSkillEffect(HASTE);
		}
		
		if (this.hasSkillEffect(GREATER_HASTE)) {
			this.removeSkillEffect(GREATER_HASTE);
		}
		
		if (this.hasSkillEffect(STATUS_HASTE)) {
			this.removeSkillEffect(STATUS_HASTE);
		}
	}

	// 傷害減免狀態零件（實體拆解第六輪抽出，設計見
	// docs/Entity_Decomposition_Discussion.md）；舊方法轉呼叫，外部介面不變。
	private final PcArmorModifiers _armorModifiers = new PcArmorModifiers();

	public int getDamageReductionByArmor() {
		return this._armorModifiers.getDamageReductionByArmor(_random);
	}

	public void addDamageReductionByArmor(final int i) {
		this._armorModifiers.addDamageReductionByArmor(i);
	}

	public double getDamageReductionByArmor1() {
		return this._armorModifiers.getDamageReductionByArmor1();
	}

	public void addDamageReductionByArmor1(final int i) {
		this._armorModifiers.addDamageReductionByArmor1(i);
	}

	public double getDamageReductionByArmor2() {
		return this._armorModifiers.getDamageReductionByArmor2();
	}

	public void addDamageReductionByArmor2(final int i) {
		this._armorModifiers.addDamageReductionByArmor2(i);
	}

	// 命中/傷害/弓系進攻 modifier 狀態零件（實體拆解第十輪抽出，設計見
	// docs/Entity_Decomposition_Discussion.md）；舊方法轉呼叫，外部介面不變。
	private final PcArmorOffenseModifiers _offenseModifiers = new PcArmorOffenseModifiers();

	public int getHitModifierByArmor() {
		return this._offenseModifiers.getHitModifierByArmor();
	}

	public void addHitModifierByArmor(final int i) {
		this._offenseModifiers.addHitModifierByArmor(i);
	}

	public int getDmgModifierByArmor() {
		return this._offenseModifiers.getDmgModifierByArmor();
	}

	public void addDmgModifierByArmor(final int i) {
		this._offenseModifiers.addDmgModifierByArmor(i);
	}

	public int getBowHitModifierByArmor() {
		return this._offenseModifiers.getBowHitModifierByArmor();
	}

	public void addBowHitModifierByArmor(final int i) {
		this._offenseModifiers.addBowHitModifierByArmor(i);
	}

	public int getBowDmgModifierByArmor() {
		return this._offenseModifiers.getBowDmgModifierByArmor();
	}

	public void addBowDmgModifierByArmor(final int i) {
		this._offenseModifiers.addBowDmgModifierByArmor(i);
	}


	private void setGresValid(final boolean valid) {
		this._hasteGresState.setGresValid(valid);
	}

	public boolean isGresValid() {
		return this._hasteGresState.isGresValid();
	}

	// 釣魚/料理狀態零件（實體拆解第二十二輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcFishingCookingState _fishingCookingState = new PcFishingCookingState();

	/**
	 * 釣魚狀態
	 * @return
	 */
	public boolean isFishing() {
		return this._fishingCookingState.isFishing();
	}

	public int get_fishX() {
		return this._fishingCookingState.get_fishX();
	}
	
	public int get_fishY() {
		return this._fishingCookingState.get_fishY();
	}
	
	/**
	 * 釣魚狀態
	 * @param flag
	 * @param fishY 
	 * @param fishX 
	 */
	public void setFishing(final boolean flag, int fishX, int fishY) {
		this._fishingCookingState.setFishing(flag, fishX, fishY);
	}

	public int getCookingId() {
		return this._fishingCookingState.getCookingId();
	}

	public void setCookingId(final int i) {
		this._fishingCookingState.setCookingId(i);
	}

	public int getDessertId() {
		return this._fishingCookingState.getDessertId();
	}

	public void setDessertId(final int i) {
		this._fishingCookingState.setDessertId(i);
	}

	/**
	 * LV命中設定 LV變動場合呼出再計算
	 *
	 * @return
	 */
	public void resetBaseDmgup() {
		int newBaseDmgup = 0;
		int newBaseBowDmgup = 0;
		if (this.isKnight() || this.isDarkelf()) { // 、、
			newBaseDmgup = this.getLevel() / 10;
			newBaseBowDmgup = 0;
			
		} else if (this.isElf()) { // 
			newBaseDmgup = 0;
			newBaseBowDmgup = this.getLevel() / 10;
		}
		this.addDmgup(newBaseDmgup - this.getBaseDmgup());
		this.addBowDmgup(newBaseBowDmgup - this.getBaseBowDmgup());
		this._baseStats.setBaseDmgup(newBaseDmgup);
		this._baseStats.setBaseBowDmgup(newBaseBowDmgup);
	}

	/**
	 * LV命中設定 LV變動場合呼出再計算
	 *
	 * @return
	 */
	public void resetBaseHitup() {
		int newBaseHitup = 0;
		int newBaseBowHitup = 0;
		if (this.isCrown()) { // 
			newBaseHitup = this.getLevel() / 5;
			newBaseBowHitup = this.getLevel() / 5;

		} else if (this.isKnight()) { // 
			newBaseHitup = this.getLevel() / 3;
			newBaseBowHitup = this.getLevel() / 3;

		} else if (this.isElf()) { // 
			newBaseHitup = this.getLevel() / 5;
			newBaseBowHitup = this.getLevel() / 5;

		} else if (this.isDarkelf()) { // 
			newBaseHitup = this.getLevel() / 3;
			newBaseBowHitup = this.getLevel() / 3;

		}
		
		this.addHitup(newBaseHitup - this.getBaseHitup());
		this.addBowHitup(newBaseBowHitup - this.getBaseBowHitup());
		this._baseStats.setBaseHitup(newBaseHitup);
		this._baseStats.setBaseBowHitup(newBaseBowHitup);
	}

	/**
	 * AC再計算設定 初期設定時、LVUP,LVDown時呼出
	 */
	public void resetBaseAc() {
		final int newAc = CalcStat.calcAc(this.getLevel(), this.getBaseDex(), this);
		this.addAc(newAc - this.getBaseAc());
		this._baseStats.setBaseAc(newAc);
	}

	/**
	 * 素MR再計算設定 初期設定時、使用時LVUP,LVDown時呼出
	 */
	public void resetBaseMr() {
		int newMr = 0;
		if (this.isCrown()) { // 
			newMr = 10;

		} else if (this.isElf()) { // 
			newMr = 25;

		} else if (this.isWizard()) { // 
			newMr = 15;

		} else if (this.isDarkelf()) { // 
			newMr = 10;

		}
		newMr += CalcStat.calcStatMr(this.getWis()); // WIS分MR
		newMr += this.getLevel() / 2; // LV半分追加
		this.addMr(newMr - this.getBaseMr());
		this._baseStats.setBaseMr(newMr);
	}

	/**
	 * 重新設置等級為目前經驗質所屬
	 */
	public void resetLevel() {
		this.setLevel(ExpTable.getLevelByExp(this._exp));
	}

	/**
	 * 初期現在再計算設定 初期設定時、再配分時呼出
	 */
	public void resetOriginalHpup() {
		this._originalStats.setOriginalHpup(L1PcOriginal.resetOriginalHpup(this));
	}

	public void resetOriginalMpup() {
		this._originalStats.setOriginalMpup(L1PcOriginal.resetOriginalMpup(this));
	}

	public void resetOriginalStrWeightReduction() {
		this._weightState.setOriginalStrWeightReduction(L1PcOriginal.resetOriginalStrWeightReduction(this));
	}

	public void resetOriginalDmgup() {
		this._originalStats.setOriginalDmgup(L1PcOriginal.resetOriginalDmgup(this));
	}

	public void resetOriginalConWeightReduction() {
		this._weightState.setOriginalConWeightReduction(L1PcOriginal.resetOriginalConWeightReduction(this));
	}

	public void resetOriginalBowDmgup() {
		this._originalStats.setOriginalBowDmgup(L1PcOriginal.resetOriginalBowDmgup(this));
	}

	public void resetOriginalHitup() {
		this._originalStats.setOriginalHitup(L1PcOriginal.resetOriginalHitup(this));
	}

	public void resetOriginalBowHitup() {
		this._originalStats.setOriginalBowHitup(L1PcOriginal.resetOriginalBowHitup(this));
	}

	public void resetOriginalMr() {
		this._originalStats.setOriginalMr(L1PcOriginal.resetOriginalMr(this));
		this.addMr(this.getOriginalMr());
	}

	public void resetOriginalMagicHit() {
		this._originalStats.setOriginalMagicHit(L1PcOriginal.resetOriginalMagicHit(this));
	}

	public void resetOriginalMagicCritical() {
		this._originalStats.setOriginalMagicCritical(L1PcOriginal.resetOriginalMagicCritical(this));
	}

	public void resetOriginalMagicConsumeReduction() {
		this._originalStats.setOriginalMagicConsumeReduction(L1PcOriginal.resetOriginalMagicConsumeReduction(this));
	}

	public void resetOriginalMagicDamage() {
		this._originalStats.setOriginalMagicDamage(L1PcOriginal.resetOriginalMagicDamage(this));
	}

	public void resetOriginalAc() {
		this._originalStats.setOriginalAc(L1PcOriginal.resetOriginalAc(this));
		//System.out.println("_originalAc:"+_originalAc);
		this.addAc(0 - this.getOriginalAc());
	}

	public void resetOriginalEr() {
		this._originalStats.setOriginalEr(L1PcOriginal.resetOriginalEr(this));
	}

	public void resetOriginalHpr() {
		this._originalHpr = L1PcOriginal.resetOriginalHpr(this);
	}

	public void resetOriginalMpr() {
		this._originalMpr = L1PcOriginal.resetOriginalMpr(this);
	}

	/**
	 * 全屬性重置
	 */
	public void refresh() {
		this.resetLevel();
		this.resetBaseHitup();
		this.resetBaseDmgup();
		this.resetBaseMr();
		this.resetBaseAc();
		this.resetOriginalHpup();
		this.resetOriginalMpup();
		this.resetOriginalDmgup();
		this.resetOriginalBowDmgup();
		this.resetOriginalHitup();
		this.resetOriginalBowHitup();
		this.resetOriginalMr();
		this.resetOriginalMagicHit();
		this.resetOriginalMagicCritical();
		this.resetOriginalMagicConsumeReduction();
		this.resetOriginalMagicDamage();
		this.resetOriginalAc();
		this.resetOriginalEr();
		this.resetOriginalHpr();
		this.resetOriginalMpr();
		this.resetOriginalStrWeightReduction();
		this.resetOriginalConWeightReduction();
	}


	/**
	 * 人物訊息拒絕清單
	 * @return
	 */
	public L1ExcludingList getExcludingList() {
		return this._karmaExcludingState.getExcludingList();
	}

	// 傳送目的地狀態零件（實體拆解第十九輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcTeleportState _teleportState = new PcTeleportState();

	/**
	 * 傳送目的座標X
	 * @return
	 */
	public int getTeleportX() {
		return this._teleportState.getTeleportX();
	}

	/**
	 * 傳送目的座標X
	 * @param i
	 */
	public void setTeleportX(final int i) {
		this._teleportState.setTeleportX(i);
	}


	/**
	 * 傳送目的座標Y
	 * @return
	 */
	public int getTeleportY() {
		return this._teleportState.getTeleportY();
	}

	/**
	 * 傳送目的座標Y
	 * @param i
	 */
	public void setTeleportY(final int i) {
		this._teleportState.setTeleportY(i);
	}


	/**
	 * 傳送目的座標MAP
	 * @return
	 */
	public short getTeleportMapId() {
		return this._teleportState.getTeleportMapId();
	}

	/**
	 * 傳送目的座標MAP
	 * @param i
	 */
	public void setTeleportMapId(final short i) {
		this._teleportState.setTeleportMapId(i);
	}


	/**
	 * 傳送後面向
	 * @return
	 */
	public int getTeleportHeading() {
		return this._teleportState.getTeleportHeading();
	}

	/**
	 * 傳送後面向
	 * @param i
	 */
	public void setTeleportHeading(final int i) {
		this._teleportState.setTeleportHeading(i);
	}

	// 死亡時外型零件（實體拆解第六十輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcTempCharGfxState _tempCharGfxState = new PcTempCharGfxState();

	/**
	 * 死亡時外型代號
	 * @return
	 */
	public int getTempCharGfxAtDead() {
		return this._tempCharGfxState.getTempCharGfxAtDead();
	}

	/**
	 * 死亡時外型代號
	 * @param i
	 */
	private void setTempCharGfxAtDead(final int i) {
		this._tempCharGfxState.setTempCharGfxAtDead(i);
	}

	// 聊天接收/洗畫面檢查狀態零件（實體拆解第二十一輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcChatState _chatState = new PcChatState();

	/**
	 * 全秘密語(收聽)
	 * @return flag true:接收 false:拒絕
	 */
	public boolean isCanWhisper() {
		return this._chatState.isCanWhisper();
	}

	/**
	 * 全秘密語(收聽)
	 * @param flag flag true:接收 false:拒絕
	 */
	public void setCanWhisper(final boolean flag) {
		this._chatState.setCanWhisper(flag);
	}


	/**
	 * 買賣頻道(收聽)
	 * @return flag true:接收 false:拒絕
	 */
	public boolean isShowTradeChat() {
		return this._chatState.isShowTradeChat();
	}

	/**
	 * 買賣頻道(收聽)
	 * @param flag true:接收 false:拒絕
	 */
	public void setShowTradeChat(final boolean flag) {
		this._chatState.setShowTradeChat(flag);
	}


	/**
	 * 全體聊天(收聽)
	 * @return flag true:接收 false:拒絕
	 */
	public boolean isShowWorldChat() {
		return this._chatState.isShowWorldChat();
	}
	
    // PVP 旗標零件（實體拆解第四十七輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcPvpState _pvpState = new PcPvpState();

	public void setPVP(boolean b) {
		this._pvpState.setPVP(b);
	}
	/**
	 * 掛機瞬移
	 * 
	 * @return
	 */

	public void setgjsy(boolean m) {
		this._guajiState.setgjsy(m);
	}
	/**
	 * 掛機瞬移
	 * 
	 * @return
	 */
	public boolean isgjsy()	{
	 return this._guajiState.isgjsy();
	}
	
	public boolean isPVP() {
		return this._pvpState.isPVP();
	}

	/**
	 * 全體聊天(收聽)
	 * @param flag flag true:接收 false:拒絕
	 */
	public void setShowWorldChat(final boolean flag) {
		this._chatState.setShowWorldChat(flag);
	}
	
	/**掛機自動技能開關**/
	/**掛機自動技能開關**/
	public int getDmgMessage1() {
		return this._guajiState.getDmgMessage1();
	}
	/**掛機自動技能開關**/
	public void setDmgMessage1(int i) {
		this._guajiState.setDmgMessage1(i);
	}
	


	// 決鬥/呼喚盟友零件（實體拆解第四十四輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcFightClanState _fightClanState = new PcFightClanState();

	/**
	 * 決鬥對像OBJID
	 * @return
	 */
	public int getFightId() {
		return this._fightClanState.getFightId();
	}

	/**
	 * 決鬥對像OBJID
	 * @param i
	 */
	public void setFightId(final int i) {
		this._fightClanState.setFightId(i);
	}



	/**
	 * 對話檢查(洗畫面)
	 */
	public void checkChatInterval() {
		if (this._chatState.checkInterval(System.currentTimeMillis())) {
			this.setSkillEffect(STATUS_CHAT_PROHIBITED, 120 * 1000);
			this.sendPackets(new S_PacketBox(S_PacketBox.ICON_CHATBAN, 120));
			// 3因洗畫面的關係，2分鐘之內無法聊天。
			this.sendPackets(new S_ServerMessage(153));
		}
	}


	/**
	 * 傳回呼喚盟友(對像OBJID)
	 * @return
	 */
	public int getCallClanId() {
		return this._fightClanState.getCallClanId();
	}

	/**
	 * 設置呼喚盟友(對像OBJID)
	 * @param i
	 */
	public void setCallClanId(final int i) {
		this._fightClanState.setCallClanId(i);
	}


	/**
	 * 設置呼喚盟友(自己的面向)
	 * @return
	 */
	public int getCallClanHeading() {
		return this._fightClanState.getCallClanHeading();
	}

	/**
	 * 傳回呼喚盟友(自己的面向)
	 * @return
	 */
	public void setCallClanHeading(final int i) {
		this._fightClanState.setCallClanHeading(i);
	}

	// 人物重設/控制選單零件（實體拆解第五十二輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcCharResetState _charResetState = new PcCharResetState();

	/**
	 * 傳回執行人物重設狀態
	 * @return
	 */
	public boolean isInCharReset() {
		return this._charResetState.isInCharReset();
	}

	/**
	 * 設置執行人物重設狀態
	 * @param flag
	 */
	public void setInCharReset(final boolean flag) {
		this._charResetState.setInCharReset(flag);
	}
	
    /**
     * 自動補血: 用來C_Chat設定參數用
     * 
     * @return
     */

 	public void set_AutoHpType(final int i) {
 		this._guajiState.set_AutoHpType(i);
 	}

 	public int get_AutoHpType() {
 		return this._guajiState.get_AutoHpType();
 	} 	
 	/**
     * 自棟喝水: 設定藥水低於幾%血量就使用
     * 
     * @return
     */

 	public void set_HpPercent(final int text2) {
 		this._guajiState.set_HpPercent(text2);
 	}

 	public int get_HpPercent() {
 		return this._guajiState.get_HpPercent();
 	}
 	
 	// 20171124 自動喝水相關參數END

    /**
     * 範圍掛機臨時中心點X坐標
     * 
     * @return
     */
    public int getlslocx() {
        return this._guajiState.getlslocx();
    }

    /**
     * 範圍掛機臨時中心點X坐標
     * 
     * @param i
     */
    public void setlslocx(final int i) {
        this._guajiState.setlslocx(i);
    }

    /**
     * 範圍掛機臨時中心點y坐標
     * 
     * @return
     */
    public int getlslocy() {
        return this._guajiState.getlslocy();
    }

    /**
     * 範圍掛機臨時中心點y坐標
     * 
     * @param i
     */
    public void setlslocy(final int i) {
        this._guajiState.setlslocy(i);
    }


	/**
	 * 人物重置等級暫存(最低)
	 * @return
	 */
	public int getTempLevel() {
		return this._charResetState.getTempLevel();
	}

	/**
	 * 人物重置等級暫存(最低)
	 * @param i
	 */
	public void setTempLevel(final int i) {
		this._charResetState.setTempLevel(i);
	}


	/**
	 * 人物重置等級暫存(最高)
	 * @return
	 */
	public int getTempMaxLevel() {
		return this._charResetState.getTempMaxLevel();
	}

	/**
	 * 人物重置等級暫存(最高)
	 * @param i
	 */
	public void setTempMaxLevel(final int i) {
		this._charResetState.setTempMaxLevel(i);
	}


	/**
	 * 設置是否展開召喚控制選單
	 * @param SummonMonster
	 */
	public void setSummonMonster(final boolean SummonMonster) {
		this._charResetState.setSummonMonster(SummonMonster);
	}

	/**
	 * 是否展開召喚控制選單
	 * @return
	 */
	public boolean isSummonMonster() {
		return this._charResetState.isSummonMonster();
	}


	/**
	 * 設置是否展開變身控制選單
	 * @param isShapeChange
	 */
	public void setShapeChange(final boolean isShapeChange) {
		this._charResetState.setShapeChange(isShapeChange);
	}

	/**
	 * 是否展開變身控制選單
	 * @return
	 */
	public boolean isShapeChange() {
		return this._charResetState.isShapeChange();
	}

	// 暫存文字零件（實體拆解第四十五輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcTextState _textState = new PcTextState();

	/**
	 * 設置暫存文字串(收件者)
	 *
	 * @param text
	 */
	public void setText(final String text) {
		this._textState.setText(text);
	}

	/**
	 * 傳回暫存文字串(收件者)
	 *
	 * @return
	 */
	public String getText() {
		return this._textState.getText();
	}
	

	/**
	 * 設定暫存byte[]陣列
	 *
	 * @param textByte
	 */
	public void setTextByte(final byte[] textByte) {
		this._textState.setTextByte(textByte);
	}

	/**
	 * 傳回暫存byte[]陣列
	 *
	 * @return
	 */
	public byte[] getTextByte() {
		return this._textState.getTextByte();
	}

	private L1PcOther _other;// 額外紀錄資料

	/**
	 * 額外紀錄資料
	 * @param other
	 */
	public void set_other(final L1PcOther other) {
		this._other = other;
	}

	/**
	 * 額外紀錄資料
	 * @return
	 */
	public L1PcOther get_other() {
		return this._other;
	}

	private L1PcOtherList _otherList;// 額外清單紀錄資料

	/**
	 * 額外清單紀錄資料
	 * @param other
	 */
	public void set_otherList(final L1PcOtherList other) {
		_otherList = other;
	}

	/**
	 * 額外清單紀錄資料
	 * @return
	 */
	public L1PcOtherList get_otherList() {
		return _otherList;
	}

	// 移動前座標暫存零件（實體拆解第四十九輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcOleLocState _oleLocState = new PcOleLocState();
	
	/**
	 * 移動前座標暫存X
	 * @param oleLocx
	 */
	public void setOleLocX(final int oleLocx) {
		this._oleLocState.setOleLocX(oleLocx);
	}

	/**
	 * 移動前座標暫存X
	 * @return
	 */
	public int getOleLocX() {
		return this._oleLocState.getOleLocX();
	}

	
	/**
	 * 移動前座標暫存Y
	 * @param oleLocy
	 */
	public void setOleLocY(final int oleLocy) {
		this._oleLocState.setOleLocY(oleLocy);
	}

	/**
	 * 移動前座標暫存Y
	 * @return
	 */
	public int getOleLocY() {
		return this._oleLocState.getOleLocY();
	}

	// 目標/墓碑參照零件（實體拆解第七十輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcTargetRefState _targetRefState = new PcTargetRefState();
	
	/**
	 * 設置目前攻擊對像
	 * @param target
	 */
	public void setNowTarget(final L1Character target) {
		this._targetRefState.setNowTarget(target);
	}
	
	
    /**
     * 取得回溯錯誤次數.
     * 
     * @return
     */
    public int getMoveErrorCount() {
        return this._topFlagState.getMoveErrorCount();
    }

    /**
     * 設置回溯錯誤次數.
     * 
     * @param moveErrorCount
     *            - 要設置的
     */
    public void setMoveErrorCount(int moveErrorCount) {
        this._topFlagState.setMoveErrorCount(moveErrorCount);
    }

    /**
     * 回溯錯誤(正常狀態).
     * 
     * @return
     */
    public boolean isMoveStatus() {
        return this._topFlagState.isMoveStatus();
    }

    /**
     * 設置回溯錯誤(正常狀態).
     * 
     * @param moveStatus
     *            - 要設置的
     */
    public void setMoveStatus(boolean moveStatus) {
        this._topFlagState.setMoveStatus(moveStatus);
    }

	/**
	 * 傳回目前攻擊對像
	 */
	public L1Character getNowTarget() {
		return this._targetRefState.getNowTarget();
	}

	// 套裝/鄰近 modifier 狀態零件（實體拆解第十三輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcSetModifiers _setModifiers = new PcSetModifiers();

	public void set_dmgDown(int dmgDown) {
		this._setModifiers.set_dmgDown(dmgDown);
	}

	public int get_dmgDown() {
		return this._setModifiers.get_dmgDown();
	}

	/**
	 * 保存寵物目前模式
	 * @param pc
	 */
	public void setPetModel() {
		try {
			// 寵物的跟隨移動
			for (final L1NpcInstance petNpc : getPetList().values()) {
				if (petNpc != null) {
					if (petNpc instanceof L1SummonInstance) { // 召喚獸的跟隨移動
						final L1SummonInstance summon = (L1SummonInstance) petNpc;
						summon.set_tempModel();
						
					} else if (petNpc instanceof L1PetInstance) { // 寵物的跟隨移動
						final L1PetInstance pet = (L1PetInstance) petNpc;
						pet.set_tempModel();
					}
				}
			}
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
	}

	/**
	 * 恢復寵物目前模式
	 * @param pc
	 */
	public void getPetModel() {
		try {
			// 寵物的跟隨移動
			for (final L1NpcInstance petNpc : getPetList().values()) {
				if (petNpc != null) {
					if (petNpc instanceof L1SummonInstance) { // 召喚獸的跟隨移動
						final L1SummonInstance summon = (L1SummonInstance) petNpc;
						summon.get_tempModel();
						
					} else if (petNpc instanceof L1PetInstance) { // 寵物的跟隨移動
						final L1PetInstance pet = (L1PetInstance) petNpc;
						pet.get_tempModel();
					}
				}
			}
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
	}
	
	// 商店貨幣暫存零件（實體拆解第三十四輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcTempAdenaState _tempAdenaState = new PcTempAdenaState();

	/**
	 * 本次使用貨幣類型
	 * 
	 * @param itemid
	 */
	public void set_temp_adena(int itemid) {
		this._tempAdenaState.set_temp_adena(itemid);
	}

	/**
	 * 本次使用貨幣類型
	 * 
	 * @return
	 */
	public int get_temp_adena() {
		return this._tempAdenaState.get_temp_adena();
	}
	

	public final long getShopAdenaRecord() {
		return this._tempAdenaState.getShopAdenaRecord();
	}

	public final void setShopAdenaRecord(final long i) {
		this._tempAdenaState.setShopAdenaRecord(i);
	}

	// 媽祖祝福狀態零件（實體拆解第二十九輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcMazuState _mazuState = new PcMazuState();
	
	/**
	 * 媽祖祝福
	 * @param b
	 */
	public void set_mazu(boolean b) {
		this._mazuState.set_mazu(b);
	}

	/**
	 * 媽祖祝福
	 * @return 
	 */
	public boolean is_mazu() {
		return this._mazuState.is_mazu();
	}

	
	/**
	 * 媽祖祝福時間
	 * @return
	 */
	public long get_mazu_time() {
		return this._mazuState.get_mazu_time();
	}
	
	/**
	 * 媽祖祝福時間
	 * @param time
	 */
	public void set_mazu_time(long time) {
		this._mazuState.set_mazu_time(time);
	}

	// 機率 modifier 狀態零件（實體拆解第十四輪抽出）；擲骰判定在零件，
	// 觸發時 doll show_action 副作用留此處，外部介面不變。
	private final PcChanceModifiers _chanceModifiers = new PcChanceModifiers();

	public void set_dmgAdd(int int1, int int2) {
		this._chanceModifiers.set_dmgAdd(int1, int2);
	}

	public int dmgAdd() {
		final Integer proc = this._chanceModifiers.rollDmgAdd(_random);
		if (proc == null) {
			return 0;
		}
		if (!getDolls().isEmpty()) {
			for (L1DollInstance doll : getDolls().values()) {
				doll.show_action(1);
			}
		}
		return proc;
	}
	
	public void set_evasion(int int1) {
		this._setModifiers.set_evasion(int1);
	}

	public int get_evasion() {
		return this._setModifiers.get_evasion();
	}

	public void set_expadd(int int1) {
		this._setModifiers.set_expadd(int1);
	}

	public double getExpAdd() {
		return this._setModifiers.getExpAdd();
	}

	public void set_dmgDowe(int int1, int int2) {
		this._chanceModifiers.set_dmgDowe(int1, int2);
	}

	public int dmgDowe() {
		final Integer proc = this._chanceModifiers.rollDmgDowe(_random);
		if (proc == null) {
			return 0;
		}
		if (!getDolls().isEmpty()) {
			for (L1DollInstance doll : getDolls().values()) {
				doll.show_action(2);
			}
		}
		return proc;
	}

	// 表情動作/解除卡點零件（實體拆解第五十輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcActionState _actionState = new PcActionState();
	
	/**
	 * 角色表情動作代號
	 * @param actionId
	 */
	public void set_actionId(int actionId) {
		this._actionState.set_actionId(actionId);
	}
	
	/**
	 * 角色表情動作代號
	 * @return
	 */
	public int get_actionId() {
		return this._actionState.get_actionId();
	}

	private Chapter01R _hardin = null;// 哈汀副本線程
	
	/**
	 * 哈汀副本線程
	 * @param hardin
	 */
	public void set_hardinR(Chapter01R hardin) {
		_hardin = hardin;
	}
	
	/**
	 * 哈汀副本線程
	 * @return
	 */
	public Chapter01R get_hardinR() {
		return _hardin;
	}

	
	public void set_unfreezingTime(int i) {
		this._actionState.set_unfreezingTime(i);
	}
	
	public int get_unfreezingTime() {
		return this._actionState.get_unfreezingTime();
	}

	public void add_magic_modifier_dmg(int add) {
		this._setModifiers.add_magic_modifier_dmg(add);
	}

	public int get_magic_modifier_dmg() {
		return this._setModifiers.get_magic_modifier_dmg();
	}
	
	// 套裝減免物理/魔法傷害狀態在 _armorModifiers（第六輪抽出），舊方法轉呼叫。
	public void add_reduction_dmg(int add) {
		this._armorModifiers.addReductionDmg(add);
	}

	public int get_reduction_dmg() {
		return this._armorModifiers.getReductionDmg();
	}

	public void add_magic_reduction_dmg(int add) {
		this._armorModifiers.addMagicReductionDmg(add);
	}

	public int get_magic_reduction_dmg() {
		return this._armorModifiers.getMagicReductionDmg();
	}

	// 重設旗標零件（實體拆解第四十六輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcResetFlagState _resetFlagState = new PcResetFlagState();
	public final void setPcShopReName(final boolean set) {
		this._resetFlagState.setPcShopReName(set);
	}

	public final boolean isPcShopReName() {
		return this._resetFlagState.isPcShopReName();
	}
	
	/**
	 * 重設名稱
	 * @param b
	 */
	public void rename(boolean b) {
		this._resetFlagState.rename(b);
	}
	
	/**
	 * 重設名稱
	 * @return
	 */
	public boolean is_rname() {
		return this._resetFlagState.is_rname();
	}
	
	/**
	 * 重設封號
	 * @return
	 */
	public boolean is_retitle() {
		return this._resetFlagState.is_retitle();
	}

	/**
	 * 重設封號
	 * @param b
	 */
	public void retitle(boolean b) {
		this._resetFlagState.retitle(b);
	}

	
	/**
	 * 重設密碼
	 * @return
	 */
	public int is_repass() {
		return this._resetFlagState.is_repass();
	}

	/**
	 * 重設密碼
	 * @param b
	 */
	public void repass(int b) {
		this._resetFlagState.repass(b);
	}
	
	
	/**
	 * 加入交易物品暫存
	 * @param info
	 */
	public void add_trade_item(L1TradeItem info) {
		this._tradeState.add_trade_item(info);
	}
	
	/**
	 * 交易物品暫存
	 * @return
	 */
	public ArrayList<L1TradeItem> get_trade_items() {
		return this._tradeState.get_trade_items();
	}
	
	/**
	 * 清空交易物品暫存
	 */
	public void get_trade_clear() {
		this._tradeState.get_trade_clear();
	}

	// 選取位置/檢查旗標零件（實體拆解第五十三輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcModeCheckState _modeCheckState = new PcModeCheckState();
	
	/**
	 * 記錄選取位置
	 * @param mode
	 */
	public void set_mode_id(int mode) {
		this._modeCheckState.set_mode_id(mode);
	}
	
	/**
	 * 記錄選取位置
	 * @return
	 */
	public int get_mode_id() {
		return this._modeCheckState.get_mode_id();
	}


	public void set_check_item(boolean b) {
		this._modeCheckState.set_check_item(b);
	}

	public boolean get_check_item() {
		return this._modeCheckState.get_check_item();
	}

	
	public long get_global_time() {
		return this._modeCheckState.get_global_time();
	}
	
	public void set_global_time(final long global_time) {
		this._modeCheckState.set_global_time(global_time);
	}
	
	// DOLL 指定時間HP恢復

	// DOLL 計時狀態零件（實體拆解第二十輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcDollTimerState _dollTimerState = new PcDollTimerState();
	
	public int get_doll_hpr() {
		return this._dollTimerState.get_doll_hpr();
	}
	
	public void set_doll_hpr(int hpr) {
		this._dollTimerState.set_doll_hpr(hpr);
	}

	
	public int get_doll_hpr_time() {
		return this._dollTimerState.get_doll_hpr_time();
	}
	
	public void set_doll_hpr_time(int time) {
		this._dollTimerState.set_doll_hpr_time(time);
	}

	
	public int get_doll_hpr_time_src() {
		return this._dollTimerState.get_doll_hpr_time_src();
	}
	
	public void set_doll_hpr_time_src(int time) {
		this._dollTimerState.set_doll_hpr_time_src(time);
	}
	
	// DOLL 指定時間MP恢復

	
	public int get_doll_mpr() {
		return this._dollTimerState.get_doll_mpr();
	}
	
	public void set_doll_mpr(int mpr) {
		this._dollTimerState.set_doll_mpr(mpr);
	}

	
	public int get_doll_mpr_time() {
		return this._dollTimerState.get_doll_mpr_time();
	}
	
	public void set_doll_mpr_time(int time) {
		this._dollTimerState.set_doll_mpr_time(time);
	}

	
	public int get_doll_mpr_time_src() {
		return this._dollTimerState.get_doll_mpr_time_src();
	}
	
	public void set_doll_mpr_time_src(int time) {
		this._dollTimerState.set_doll_mpr_time_src(time);
	}
	
	// DOLL 指定時間給予物品

	
	public int[] get_doll_get() {
		return this._dollTimerState.get_doll_get();
	}
	
	public void set_doll_get(int itemid, int count) {
		this._dollTimerState.set_doll_get(itemid, count);
	}

	
	public int get_doll_get_time() {
		return this._dollTimerState.get_doll_get_time();
	}
	
	public void set_doll_get_time(int time) {
		this._dollTimerState.set_doll_get_time(time);
	}

	
	public int get_doll_get_time_src() {
		return this._dollTimerState.get_doll_get_time_src();
	}
	
	public void set_doll_get_time_src(int time) {
		this._dollTimerState.set_doll_get_time_src(time);
	}
	
	// 留言版使用
	// 留言版暫存零件（實體拆解第三十三輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcBoardState _boardState = new PcBoardState();
	
	public void set_board_title(final String text) {
		this._boardState.set_board_title(text);
	}
	
	public String get_board_title() {
		return this._boardState.get_board_title();
	}
	
	
	public void set_board_content(final String text) {
		this._boardState.set_board_content(text);
	}
	
	public String get_board_content() {
		return this._boardState.get_board_content();
	}
	
	// 封包接收速度紀錄
	// 封包接收速度紀錄零件（實體拆解第二十六輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcSprTimeState _sprTimeState = new PcSprTimeState();
	
	public void set_spr_move_time(final long spr_time) {
		this._sprTimeState.set_spr_move_time(spr_time);
	}
	
	public long get_spr_move_time() {
		return this._sprTimeState.get_spr_move_time();
	}
	
	
	public void set_spr_attack_time(final long spr_time) {
		this._sprTimeState.set_spr_attack_time(spr_time);
	}
	
	public long get_spr_attack_time() {
		return this._sprTimeState.get_spr_attack_time();
	}
	
	
	public void set_spr_skill_time(final long spr_time) {
		this._sprTimeState.set_spr_skill_time(spr_time);
	}
	
	public long get_spr_skill_time() {
		return this._sprTimeState.get_spr_skill_time();
	}
	

    
    // 登入/大聲公零件（實體拆解第六十一輪抽出）；舊方法轉呼叫，外部介面不變。
    private final PcLoginChatState _loginChatState = new PcLoginChatState();

    /**
     * 是否為進入遊戲世界狀態.
     * 
     * @return 返回 true or false
     */
    public boolean isLoginToServer() {
        return this._loginChatState.isLoginToServer();
    }

    /**
     * 設置進入遊戲世界狀態.
     * 
     * @param flag
     *            - true or false
     */
    public void setLoginToServer(boolean flag) {
        this._loginChatState.setLoginToServer(flag);
    }


	// 死亡相關
	
	// 死亡時間/藥水回復零件（實體拆解第五十一輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcDeathPotionState _deathPotionState = new PcDeathPotionState();
	
	public void set_delete_time(final int time) {
		this._deathPotionState.set_delete_time(time);
	}
	
	public int get_delete_time() {
		return this._deathPotionState.get_delete_time();
	}

	// 藥水使用HP恢復增加
	
	
	/**
	 * 藥水使用HP恢復增加(1/100)
	 * @param up_hp_potion
	 */
	public void set_up_hp_potion(final int up_hp_potion) {
		this._deathPotionState.set_up_hp_potion(up_hp_potion);
	}
	
	/**
	 * 藥水使用HP恢復增加(1/100)
	 * @return
	 */
	public int get_up_hp_potion() {
		return this._deathPotionState.get_up_hp_potion();
	}

	// 法利昂的治癒守護(1/1000)
	
	// 法利昂治癒守護零件（實體拆解第三十九輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcFafurionState _fafurionState = new PcFafurionState();
	
	/**
	 * 法利昂的治癒守護(1/1000)
	 * @param r
	 */
	public void set_elitePlateMail_Fafurion(final int r, final int hpmin, final int hpmax) {
		this._fafurionState.set_elitePlateMail_Fafurion(r, hpmin, hpmax);
	}
	


	// 毒性抵抗效果
	int _venom_resist = 0;
	
	/**
	 * 毒性抵抗效果(裝備)
	 * @param i 裝備數量
	 */
	public void set_venom_resist(int i) {
		_venom_resist += i;
	}
	

	public String getOtherName() {
		return this._otherState.getOtherName();
	}
	public void setOtherName(final String s) {
		this._otherState.setOtherName(s);
	}	
	
	/**特殊卡片限量张数**/
	// 卡片/死亡不掉落限制零件（實體拆解第四十輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcCardLimitState _cardLimitState = new PcCardLimitState();
	/**特殊卡片限量张数**/
	public int getCardUseCount() {
		return this._cardLimitState.getCardUseCount();
	}
	/**特殊卡片限量张数**/
	public void setCardUseCount(int i) {
		this._cardLimitState.setCardUseCount(i);
	}
	/**死亡经验值不掉落-不储存**/
	/**死亡经验值不掉落-不储存**/
	public int getExpNotLose() {
		return this._cardLimitState.getExpNotLose();
	}
	/**死亡经验值不掉落-不储存**/
	public void setExpNotLose(int i) {
		this._cardLimitState.setExpNotLose(i);
	}
	/**死亡物品不掉落-不储存**/
	/**死亡物品不掉落-不储存**/
	public int getItemNotLose() {
		return this._cardLimitState.getItemNotLose();
	}
	/**死亡物品不掉落-不储存**/
	public void setItemNotLose(int i) {
		this._cardLimitState.setItemNotLose(i);
	}
	/**
	 * 取回聲望數量
	 * 
	 * @return
	 */
//	public int gettitle2() {
//		return _title2;
//	}
//
//	public void settitle2(final int i) {
//		this._title2 = i;
//	}

	int _lvuplv = 0;

	public void setLvup_lv(int i) {
		_lvuplv = i;
	}

	public int getLvup_lv() {
		return _lvuplv;
	}

	int _lvupdmg = 0;

	public void setLvup_dmg(int i) {
		_lvupdmg = i;
	}

	public int getLvup_dmg() {
		return _lvupdmg;
	}

	int _lvuphit = 0;

	public void setLvup_hit(int i) {
		_lvuphit = i;
	}

	public int getLvup_hit() {
		return _lvuphit;
	}

	int _lvupfdmg = 0;

	public void setLvup_fdmg(int i) {
		_lvupfdmg = i;
	}

	public int getLvup_fdmg() {
		return _lvupfdmg;
	}

	int _lvupfhit = 0;

	public void setLvup_fhit(int i) {
		_lvupfhit = i;
	}

	public int getLvup_fhit() {
		return _lvupfhit;
	}

	int _lvupdmgr = 0;

	public void setLvup_dmgr(int i) {
		_lvupdmgr = i;
	}

	public int getLvup_dmgr() {
		return _lvupdmgr;
	}

	// 魔傷
	int _lvupmdmg = 0;

	public void setLvup_mdmg(int i) {
		_lvupmdmg = i;
	}

	public int getLvup_mdmg() {
		return _lvupmdmg;
	}
	
	// 魔傷減
	int _lvupmdmgr = 0;

	public void setLvup_mdmgr(int i) {
		_lvupmdmgr = i;
	}

	public int getLvup_mdmgr() {
		return _lvupmdmgr;
	}
	
	int _lvupsp = 0;

	public void setLvup_sp(int i) {
		_lvupsp = i;
	}

	public int getLvup_sp() {
		return _lvupsp;
	}

	int _lvupmr = 0;

	public void setLvup_mr(int i) {
		_lvupmr = i;
	}

	public int getLvup_mr() {
		return _lvupmr;
	}

	int _lvuphp = 0;

	public void setLvup_hp(int i) {
		_lvuphp = i;
	}

	public int getLvup_hp() {
		return _lvuphp;
	}

	int _lvupmp = 0;

	public void setLvup_mp(int i) {
		_lvupmp = i;
	}

	public int getLvup_mp() {
		return _lvupmp;
	}
	
	/**
	 * 毒性抵抗效果(裝備)
	 * @return
	 */
	public int get_venom_resist() {
		return _venom_resist;
	}

	// 加速檢測器
	private AcceleratorChecker _speed = null;
	
	/**
	 * 加速檢測器
	 * @return
	 */
	public AcceleratorChecker speed_Attack() {
		if (_speed == null) {
			_speed = new AcceleratorChecker(this);
		}
		return _speed;
	}
	
	/**掛機瞬移開關**/
	/**掛機瞬移開關**/
	public int getguajikg() {
		return this._guajiState.getguajikg();
	}
	/**掛機瞬移開關**/
	public void setguajikg(int i) {
		this._guajiState.setguajikg(i);
	}
	/**三重開關**/
	/**三重開關**/
	public int getsanchong() {
		return this._guajiState.getsanchong();
	}
	/**三重開關**/
	public void setsanchong(int i) {
		this._guajiState.setsanchong(i);
	}
	/**掛機烈炎**/
	/**掛機烈炎**/
	public int getlieyang() {
		return this._guajiState.getlieyang();
	}
	/**掛機烈炎**/
	public void setlieyang(int i) {
		this._guajiState.setlieyang(i);
	}
	/**掛機光標**/
	/**掛機光標**/
	public int getguanj() {
		return this._guajiState.getguanj();
	}
	/**掛機光標**/
	public void setguanj(int i) {
		this._guajiState.setguanj(i);
	}
	/**掛機禮貌模式**/
	/**掛機禮貌模式**/
	public int getlimao() {
		return this._guajiState.getlimao();
	}
	/**掛機禮貌模式**/
	public void setlimao(int i) {
		this._guajiState.setlimao(i);
	}
	/**掛機三連斬**/
	/**掛機三連斬*/
	public int getgjslz() {
		return this._guajiState.getgjslz();
	}
	/**掛機三連斬**/
	public void setgjslz(int i) {
		this._guajiState.setgjslz(i);
	}
	
	   public boolean isCharSelect() {
	        return this._topFlagState.isCharSelect();
	    }
	
	   /**
	    * 動作延時 QQ:759347094 防變檔
	    */
	   // 動作延時旗標零件（實體拆解第三十八輪抽出）；舊方法轉呼叫，外部介面不變。
   private final PcHardDelayState _hardDelayState = new PcHardDelayState();

	   /**
	    * 設定動作延遲中
	    * 
	    * @param flag
	    *            true:是 false:否
	    */
	   public void setHardDelay(final boolean flag) {
	       this._hardDelayState.setHardDelay(flag);
	   }

	   /**
	    * 是否動作延遲中
	    * 
	    * @return true:是 false:否
	    */
	   public boolean isHardDelay() {
	       return this._hardDelayState.isHardDelay();
	   }

	   /**
	    * 技能動作延時 QQ:759347094 防變檔
	    */
	
	   /**
	    * 設定技能動作延遲中
	    * 
	    * @param flag
	    *            true:是 false:否
	    */
	   public void setskillHardDelay(final boolean flag) {
	       this._hardDelayState.setskillHardDelay(flag);
	       if (flag == true) {
	       	skillHardDelay.onHardUse(this);
	       }
	   }

	   /**
	    * 是否技能動作延遲中
	    * 
	    * @return true:是 false:否
	    */
	   public boolean isskillHardDelay() {
	       return this._hardDelayState.isskillHardDelay();
	   }
	   protected final L1HateList _hateList = new L1HateList();// 目標清單
		   protected NpcMoveExecutor _pcMove = null;// XXX
	   // PC AI 狀態零件（實體拆解第六十五輪抽出）；舊方法轉呼叫，外部介面不變。
	   private final PcAiState _aiState = new PcAiState();
	   /**
	    * 啟用PC AI
	    */
	   public synchronized void startAI() {
	       if (this.isDead()) {
	           return;
	       }
	       if (this.isGhost()) {
	           return;
	       }
	       if (this.getCurrentHp() <= 0) {
	           return;
	       }
	       if (this.isPrivateShop()) {
	       	return;
	       }
	       if (this.isParalyzed()) {
	       	return;
	       }

	       if (_pcMove != null) {
	       	_pcMove = null;
	       }
	       _pcMove = new pcMove(this);
	       this.setAiRunning(true);
	       this.setActived(true);
	       final PcAI npcai = new PcAI(this);
	       npcai.startAI();
	   }

	   /**
	    * PC AI時間軸 正在運行
	    * 
	    * @param aiRunning
	    */
	   protected void setAiRunning(final boolean aiRunning) {
	       this._aiState.setAiRunning(aiRunning);
	   }

	   /**
	    * PC AI時間軸 正在運行
	    * 
	    * @return
	    */
	   protected boolean isAiRunning() {
	       return this._aiState.isAiRunning();
	   }

	   /**
	    * 清除全部目標
	    */
	   public void allTargetClear() {
	       // XXX
	       if (_pcMove != null) {
	           _pcMove.clear();
	       }
	       _hateList.clear();
	       setNowTarget(null);
	       setFirstAttack(false);
	   }

	   /**
	    * 清除單個目標
	    */
	   public void targetClear() {
	   	if (getNowTarget() == null) {
	   		return;
	   	}
	   	_hateList.remove(getNowTarget());
	   	setNowTarget(null);
	   }

	   /**
	    * 有效目標檢查
	    */
	   public void checkTarget() {
	       try {
	           if (getNowTarget() == null) {// 目標為空
	           	//targetClear();
	               return;
	           }
	           if (getNowTarget().getMapId() != getMapId()) {// 目標地圖不相等
	           	targetClear();
	               return;
	           }
	           if (getNowTarget().getCurrentHp() <= 0) {// 目標HP小於等於0
	           	targetClear();
	               return;
	           }
	           
	           if (getNowTarget().isDead()) {// 目標死亡
	           	targetClear();
	               return;
	           }
	           if (get_showId() != getNowTarget().get_showId()) {// 副本ID不相等
	           	targetClear();
	               return;
	           }
	           if (!_hateList.containsKey(getNowTarget())) {// 目標不在已有攻擊清單中
	           	targetClear();
	               return;
	           }
	           final int distance = getLocation().getTileDistance(
	                   getNowTarget().getLocation());
	           if (distance > 15) {
	           	targetClear();
	               return;
	           }

	       } catch (final Exception e) {
	           return;
	       }
	   }
	      
	   /**
	    * 現在目標
	    */
	   public L1Character is_now_target() {
	       return getNowTarget();
	   }

	   /**
	    * 對目標進行攻擊
	    * 
	    * @param target
	    */
	   public void attackTarget(final L1Character target) { 
	   	
	       if (this.getInventory().getWeight182() >= 197) { // 重量過重
	           // 110 \f1當負重過重的時候，無法戰鬥。
	           this.sendPackets(new S_ServerMessage(110));
	           // _log.error("要求角色攻擊:重量過重");
	           return;
	       }
	       if (getlimao()==1&&getNowTarget().getgongji()>0&&getNowTarget().getgongji()!=this.getId()) {// 目標不在已有攻擊清單中
	       	targetClear();
	           return;
	       }
	       if (target instanceof L1PcInstance) {
	           final L1PcInstance player = (L1PcInstance) target;
	           if (player.isTeleport()) { // 處理中
	               return;
	           }
	           if (!player.isPinkName()) {
	           	this.allTargetClear();
	           	return;
	           }

	       } else if (target instanceof L1PetInstance) {
	           final L1PetInstance pet = (L1PetInstance) target;
	           final L1Character cha = pet.getMaster();
	           if (cha instanceof L1PcInstance) {
	               final L1PcInstance player = (L1PcInstance) cha;
	               if (player.isTeleport()) { // 處理中
	                   return;
	               }
	           }

	       } else if (target instanceof L1SummonInstance) {
	           final L1SummonInstance summon = (L1SummonInstance) target;
	           final L1Character cha = summon.getMaster();
	           if (cha instanceof L1PcInstance) {
	               final L1PcInstance player = (L1PcInstance) cha;
	               if (player.isTeleport()) { // 處理中
	                   return;
	               }
	           }
	       }


	       if (target instanceof L1NpcInstance) {
	           final L1NpcInstance npc = (L1NpcInstance) target;
	           if (npc.getHiddenStatus() != 0) { // 地中潛、飛
	               this.allTargetClear();
	               return;
	           }
	       }
	       if (target.getCurrentHp() > 0 && !target.isDead()) {
	       target.onAction(this);        
	       }
	   	if(this.getsanchong() == 1){
	   	if (URandom.nextInt(100) <= 20) {
	   		if (this.isElf()){
	   			if (this.getCurrentMp() <= 15) {
	   				return;
	   			}
	   			if (CharSkillReading.get().spellCheck(this.getId(), 132)){
	   				// 可施放外型限制
	   				boolean gfxcheck = false;
	   				final int playerGFX = this.getTempCharGfx();
	   				switch (playerGFX) {
	   				case 138:
	   				case 37:
	   				case 3126:
	   				case 3420:
	   				case 3105:
	   				case 3145:
	   				case 3148:
	   				case 3151:
	   				case 4125:
	   				case 4950:
	   				case 6826:case 6827:case 6836:case 6837:case 6846:case 6847:case 6856:case 6857:
	   				case 6866:case 6867:case 6876:case 6877:case 6886:case 6887:case 8842:case 8845:
	   				case 7959:case 7967:case 7968:case 7969:case 7970:
	   				case 3860:
	   				case 3871:
	   				case 2323:
	   				case 2284:
	   				case 4918:
	   				case 4917:
	   				case 4919:
	   				case 3892:
	   				case 3895:
	   				case 3898:
	   				case 3901:
	   				case 4190:
	   				case 6140:
	   				case 6269:
	   				case 6145:
	   				case 6272:
	   				case 6150:
	   				case 6275:
	   				case 6155:
	   				case 6278:
	   				case 6160:
	   				case 6087:
	   				case 8900:
	   				case 9225:
	   				case 8913:
	   				case 9226:
	   				case 8860:
	   				case 8786:
	   				case 8792:
	   				case 8798:
	   				case 8804:
	   				case 8808:
	   				// 姬舞者
	   				case 10283:
	   				case 10286:
	   				case 10275:
	   				case 11342:
	   				case 11351:
	   				case 11363:
	   				case 11369:
	   				case 11378:
	   				case 11382:
	   				case 11386:
	   				case 11406:
	   				case 11402:
	   				case 13631:
	   				case 13635:
	   				case 13388:
	   				case 11331:
	   				case 11390:
	   				case 11394:		
	   					gfxcheck = true;
	   					break;
	   				}
	   				if (!gfxcheck){
	   					return;
	   				}
	   				this.setCurrentMp(this.getCurrentMp() - 15);
	   				for (int i = 0; i < 3; i ++) {
	   					if (target.getCurrentHp() > 0 && !target.isDead()) {
	   						target.onAction(this);
	   					} else {
	   						break;
	   					}
	   				}						
	   				this.sendPacketsX8(new S_SkillSound(this.getId(), 4394)); // 三重矢 加速封包
	   			}
	   		   }
	   	      }		
	   		} else if (this.isWizard()||this.isElf()){
	   			if (this.getCurrentMp() <= this.getMaxMp()*50/100) {
	   				return;
	   			}				
	   			if(this.getlieyang() == 1){
	   			if (getWeapon().getItem().getType1()!=20){	
	   			if (URandom.nextInt(100) <= 40) {
	   			if (CharSkillReading.get().spellCheck(this.getId(), 46)){
	   				this.setCurrentMp(this.getCurrentMp() - 20);
	   				final L1SkillUse skilluse = new L1SkillUse();
	   				skilluse.handleCommands(
	   						this, 
	   						45, 
	   						target.getId(), 
	   						target.getX(), 
	   						target.getY(), 
	   						// message, 
	   						0, 
	   						L1SkillUse.TYPE_NORMAL
	   						);
	   				}				     
	   	         }
	       	   }
	   		}
	   	  if(this.getguanj() == 1){		 
	   		if (CharSkillReading.get().spellCheck(this.getId(), 4)){
	   		final L1SkillUse skilluse = new L1SkillUse();
	   		skilluse.handleCommands(
	   				this, 
	   				4, 
	   				target.getId(), 
	   				target.getX(), 
	   				target.getY(), 
	   				// message, 
	   				0, 
	   				L1SkillUse.TYPE_NORMAL
	   				);				
	           }	  
	          }
	         }		
	   	  else if (this.isKnight()){ //龍騎自動放屠宰者
	   		if (this.getCurrentHp() <= this.getMaxHp()*30/100) {
	   			return;
	   		}
	   		if(this.getgjslz() == 1){
	   		if (URandom.nextInt(100) <= 30) {
	   		if (CharSkillReading.get().spellCheck(this.getId(), 187)){
	   			this.setCurrentHp(this.getCurrentHp() - 15);

	 
	   				} else {
	   			
	   				}
	   			}
	   			// 屠宰者 加速封包
	   			this.sendPacketsX10(new S_SkillSound(this.getId(), 7020));
	   			this.sendPacketsX10(new S_SkillSound(this.getId(), 6509));
	   		   }
	   	      }	
	   	     }
	   	    	   
	           
	   public void searchTarget() {
	       // 攻擊目標搜尋
//	   	System.out.println("AI啟動44444");
//	   	L1MonsterInstance targetPlayer = searchTarget(this);
//	   	System.out.println("AI啟動666==" + targetPlayer);
//	       if (targetPlayer != null) {
//	           _hateList.add(targetPlayer, 0);
//	           _target = targetPlayer;
	   //
//	       }
	       final Collection<L1Object> allObj = World.get()
	               .getVisibleObjects(this, 15);
	       for (final Iterator<L1Object> iter = allObj.iterator(); iter.hasNext();) {
	           final L1Object obj = iter.next();
	           if (!(obj instanceof L1MonsterInstance)) {
	           	continue;
	           }
	           final L1MonsterInstance mob = (L1MonsterInstance) obj;
	       	if (mob.isDead()) {
	       		continue;
	       	}
	           if (mob.getCurrentHp() <= 0) {
	               continue;
	           }
	           if (mob.getHiddenStatus() > 0) {
	           	continue;                	
	           }
	           if (mob.getAtkspeed() == 0) {
	           	continue;
	           }
	           if (mob.hasSkillEffect(this.getId() + 100000)
	           		&& !this.isAttackPosition(mob.getX(), mob.getY(), 1)) {
	           	continue;
	           }
//	           if (mob.is_now_target() != null 
//	           	&& mob.is_now_target() != this
//	           	&& mob.isAttackPosition(mob.is_now_target().getX(), mob.is_now_target().getY(), mob.get_ranged())) { // 試試不搶怪模式
//	           	continue;
//	           }
	           if (mob != null) {
	               final int Distance = 15 - this.getTileLineDistance(mob);
//	               if (this.glanceCheck(mob.getX(), mob.getY())) {
//	               	Distance = + 10;
//	               }
	           	_hateList.add(mob, Distance);

	           }
	       }
	       setNowTarget(_hateList.getMaxHateCharacter());
//	   	System.out.println("AI啟動666 _target==:" + _target);
	   	if (this._aiState.getMove()>=50) { //地圖可瞬移身上有白瞬卷 QQ:759347094
	   		L1Teleport.randomTeleport(this, true);
	   		this._aiState.setMove(0);
	   		try {
	   			Thread.sleep(500);
	   		} catch (InterruptedException e) {
	   			// TODO 自動生成的 catch 塊
	   			e.printStackTrace();
	   		}
	        }
	   	if (getNowTarget() == null&&getguajikg() == 1) { //如果目標等於空

	   		//等待處理，，瞬移。。等等設置
	   		if (this.getMap().isTeleportable() 
	   			&& this.getInventory().consumeItem(40100, 1)) { //地圖可瞬移身上有白瞬卷 QQ:759347094
	   			L1Teleport.randomTeleport(this, true);
	   			try {
	   				Thread.sleep(500);
	   			} catch (InterruptedException e) {
	   				// TODO 自動生成的 catch 塊
	   				e.printStackTrace();
	   			}
	   		}
	   		if (this.getInventory().checkItem(40100)) { //地圖可瞬移身上有白瞬卷 QQ:759347094
	       	    L1Teleport.randomTeleport(this, true);
	       	    try {
	   				Thread.sleep(500);
	   			} catch (InterruptedException e) {
	   				// TODO 自動生成的 catch 塊
	   				e.printStackTrace();
	   			}
	           }
	   		if (this.getInventory().checkItem(99257)) { //地圖可瞬移身上有白瞬卷 QQ:759347094
	       	    L1Teleport.randomTeleport(this, true);
	       	    try {
	   				Thread.sleep(500);
	   			} catch (InterruptedException e) {
	   				// TODO 自動生成的 catch 塊
	   				e.printStackTrace();
	   			}
	           }
	   	}
	   	allObj.clear();
	   }

	   //private L1MonsterInstance searchTarget(L1PcInstance pc) {
//	   	System.out.println("AI啟動55555");
//	   	L1MonsterInstance targetPlayer = null;
	   //	
//	       for (final L1Object npc : World.get().getVisibleObjects(pc)) {
//	           try {
//	               Thread.sleep(10);
//	           } catch (InterruptedException e) {
//	               _log.error(e.getLocalizedMessage(), e);
//	           }
//	           if (npc instanceof L1MonsterInstance) {
//	           	final L1MonsterInstance mob = (L1MonsterInstance) npc;
//	           	if (mob.isDead()) {
//	           		continue;
//	           	}
//	               if (mob.getCurrentHp() <= 0) {
//	                   continue;
//	               }
//	               if (mob.getHiddenStatus() > 0) {
//	               	continue;
//	               }
//	               if (mob.getAtkspeed() == 0) {
//	               	continue;
//	               }
//	               if(mob.hasSkillEffect(this.getId() + 100000)) {//暫不攻擊狀態 QQ:759347094
//	               	continue;
//	               }
//	               	
//	               targetPlayer = mob;
//	           }
//	       }
//	       return targetPlayer;
	   //}

	   /**
	    * 具有目標的處理 (攻擊的判斷)
	    */
	   public void onTarget() {
	       try {
	           // System.out.println("具有目標的處理");
//	           setActived(true);

	           // 先_target變影響出別領域參照確保
	           final L1Character target = getNowTarget();


	           if (target == null) {
	           	return;
	           }
	           attack(target);
	           

	       } catch (final Exception e) {
	           _log.error(e.getLocalizedMessage(), e);
	       }
	   }

	   private void attack(L1Character target) {
	       // 攻擊可能位置
	   	int attack_Range = 1;
	   	if (this.getWeapon() != null) {
	   		attack_Range = this.getWeapon().getItem().getRange();
	   	}
	   	if (attack_Range < 0) {
	   		attack_Range = 15;
	   	}
	       if (isAttackPosition(target.getX(), target.getY(), attack_Range)) {// 已經到達可以攻擊的距離
	           setHeading(targetDirection(target.getX(), target.getY()));
	           attackTarget(target);
	           this._aiState.setMove(0);
	           // XXX
	           if (_pcMove != null) {
	               _pcMove.clear();
	           }

	       } else { // 攻擊不可能位置
//	               final int distance = getLocation().getTileDistance(
//	                       target.getLocation());
	               if (_pcMove != null) {
	                   final int dir = _pcMove.moveDirection(target.getX(),
	                           target.getY());
	                   if (dir == -1) {                    	
	                   	getNowTarget().setSkillEffect(this.getId() + 100000, 20000);//給予20秒狀態
	                   	targetClear();

	                   } else {
	                       _pcMove.setDirectionMove(dir);                         
//	                       setSleepTime(calcSleepTime(getPassispeed(), MOVE_SPEED));
	                   }
	               }
	       }
	   }


	   /**
	    * PC已經激活
	    * 
	    * @param actived
	    *            true:激活 false:無
	    */
	   public void setActived(final boolean actived) {
	       this._aiState.setActived(actived);
	   }

	   /**
	    * PC已經激活
	    * 
	    * @return true:激活 false:無
	    */
	   public boolean isActived() {
	       return this._aiState.isActived();
	   }

	   protected void setFirstAttack(final boolean firstAttack) {
	       this._hardDelayState.setFirstAttack(firstAttack);
	   }

	   protected boolean isFirstAttack() {
	       return this._hardDelayState.isFirstAttack();
	   }

	   /**
	    * 攻擊目標設置
	    * 
	    * @param cha
	    * @param hate
	    */
	   public void setHate(final L1Character cha, int hate) {
	       try {
	           if ((cha != null) && /*(cha.getId() != getId())*/ getNowTarget() != null) {
	               if (!isFirstAttack() && (hate > 0)) {
	                   //hate += getMaxHp() / 10; // ＦＡ
	                   setFirstAttack(true);
	                   if (_pcMove != null) {
	                       _pcMove.clear();// XXX
	                   }
	                   //System.out.println("isFirstAttack=" + isFirstAttack());
	                   _hateList.add(cha, 5);
	                   setNowTarget(_hateList.getMaxHateCharacter());
	                   checkTarget();
	               }
	           }

	       } catch (final Exception e) {
	           return;
	       }
	   }
	   /**
	    * 目標為空掛機尋路中
	    * @return
	    */
	   public boolean isPathfinding() {
	   	return this._aiState.isPathfinding();
	   }
	   public void setPathfinding(final boolean fla) {
	   	this._aiState.setPathfinding(fla);
	   }
	   // 隨機移動距離
	   //private int _randomMoveDistance = 0;
	   // 隨機移動方向
	   public int getrandomMoveDirection() {
	   	return this._aiState.getrandomMoveDirection();
	   }

	   public void setrandomMoveDirection(int randomMoveDirection) {
	   	this._aiState.setrandomMoveDirection(randomMoveDirection);
	   }

	   /**
	    * 沒有目標的處理 (傳回本次AI是否執行完成)<BR>
	    * 具有主人 跟隨主人移動
	    * 
	    * @return true:本次AI執行完成 <BR>
	    *         false:本次AI執行未完成
	    */
	   public void noTarget() {
	       // 如果移動距離已經為0 重新定義隨機移動
//	       if (_randomMoveDistance == 0) {
//	           // 產生移動距離
//	           _randomMoveDistance = _random.nextInt(3) + 1;

	           // 產生移動方向(隨機數值超出7物件會暫停移動)
//	           _randomMoveDirection = _random.nextInt(8);
//	           if (_randomMoveDirection < 8) {
//	           	
//	           }
	   //
//	       } else {
//	           _randomMoveDistance--;
//	       }
	   	if (!isPathfinding()) {
	       	setPathfinding(true); //設置尋路中 
	   	}
	   	if (getrandomMoveDirection() > 7) {
	   		setrandomMoveDirection(0);
	   	}
	       //System.out.println("_randomMoveDirection=:" + _randomMoveDirection);
	       if (_pcMove != null) {
	           if (getrandomMoveDirection() < 8) {
	               int dir = _pcMove
	                       .checkObject(getrandomMoveDirection());
	               dir = _pcMove.openDoor(dir);

	               if (dir != -1) {
	                   _pcMove.setDirectionMove(dir); 
	                   this._aiState.incMove();
	               } else {
	               	setrandomMoveDirection(_random.nextInt(8)); 
	               	this._aiState.incMove();
	               }
	           }
	       }
	   }
    
   
    // 20171122 墓碑

 	public void set_tomb(L1EffectInstance tomb) {
 		this._targetRefState.set_tomb(tomb);
 	}
 	public L1EffectInstance get_tomb() {
 		return this._targetRefState.get_tomb();
 	} 	
 	int _deathchance = 0; 	  
 	   public void addDeathChance(int i) {
 	     this._deathchance += i;
 	  } 	   
 	  public int getDeathChance() {
 	   return this._deathchance;
 	  } 	   
 	  int _dmg00 = 0; 	   
 	   public void adddmg00(int i)  {
 	     this._dmg00 += i;
 	  } 	  
      public int getdmg00() {
 	     return this._dmg00;
 	  }   
 	  int _Chp = 0; 	  
      public void setChp(int i){
 	     this._Chp = i;
 	  } 	   
      public int getChp()  {
 	     return this._Chp;
 	  } 	  
 	  int _Cmp = 0; 	  
 	  public void setCmp(int i)  {
      this._Cmp = i;
 	  } 	  
 	   public int getCmp() {
 	    return this._Cmp;
 	  } 	   
      int _punch = 0;   
 	  public void adddmg2(int i) {
      this._punch += i;
 	  } 	   
      public int getPunch() {
      return this._punch;
   }
  	// 大声公
   	public boolean isBigChat() {
  		return this._loginChatState.isBigChat();
  	}
  	public void setBigChat(boolean flag) {
  		this._loginChatState.setBigChat(flag);
  	}
  	/**
	 * 領取寵物用.
	 * 
	 * @param itemObjectId
	 *            - 寵物項圈唯一編號
	 * @return 如果成功領取則返回true
	 */
	public boolean petReceive(int itemObjectId) {
		// 不准攜帶寵物的地圖
		if (!getMap().isTakePets()) {
			sendPackets(new S_ServerMessage(563)); // \f1你無法在這個地方使用。
			return false;
		}

		int petCost = 0;
		int petCount = 0;
		int divisor = 6;
		final Object[] petList = getPetList().values().toArray();

//		// 可攜帶寵物最大數量(上限)
//		if (petList.length > 4) {
//			sendPackets(new S_ServerMessage(489)); // 你無法一次控制那麼多寵物。
//			return false;
//		}
		// for (final Object pet : petList) {
		// petCost += ((L1NpcInstance) pet).getPetcost();
		// }
		for (final Object pet : petList) {
			if (pet instanceof L1PetInstance) {
				if (((L1PetInstance) pet).getItemObjId() == itemObjectId) {
					return false;
				}
			}
			petCost += ((L1NpcInstance) pet).getPetcost();
		}

		int charisma = getCha();
//		// 各職業額外獎勵
//		if (isCrown()) { // 王
//			charisma += 6;
//		} else if (isKnight()) { // 騎
//			charisma += 0;
//		} else if (isElf()) { // 妖
//			charisma += 12;
//		} else if (isWizard()) { // 法
//			charisma += 6;
//		} else if (isDarkelf()) { // 黑
//			charisma += 6;
//		}

		final L1Pet l1pet = PetReading.get().getTemplate(itemObjectId);
		//final int npc = l1pet.get_npcid();
	//	if (isElf()) {
		/*	if (npc == 45313 || npc == 45710) {
				charisma += 6;
			}
		}*/

		if (l1pet != null) {
			final int npcId = l1pet.get_npcid();
			charisma -= petCost;
			if ((npcId == 45313) || (npcId == 45710) // 虎男、高等斗虎
					|| (npcId == 45711) || (npcId == 45712)) { // 高麗幼犬、高麗犬
				divisor = 3;
			} else {
				divisor = 3;
			}

			petCount = charisma / divisor;

			if (petCount <= 0) {
				sendPackets(new S_ServerMessage(489)); // 你無法一次控制那麼多寵物。
				return false;
			}

			final L1Npc npcTemp = NpcTable.get().getTemplate(npcId);
			final L1PetInstance pet = new L1PetInstance(npcTemp, this, l1pet);
			pet.setPetcost(divisor);
			return true;
		}
		return false;
	}
	// 合成相關零件（實體拆解第五十五輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcCraftState _craftState = new PcCraftState();
 	public void set_fwgj(final int fwgj) {
 		this._craftState.set_fwgj(fwgj);
 	}

 	public int get_fwgj() {
 		return this._craftState.get_fwgj();
 	}
	// TODO 道具合成系統

	public void set_craftkey(String craftkey) {
		this._craftState.set_craftkey(craftkey);
	}

	public String get_craftkey() {
		return this._craftState.get_craftkey();
	}
	// 武器加成攻擊倍率零件（實體拆解第六十二輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcDmgblState _dmgblState = new PcDmgblState();

	/**
	 * 武器加成攻击倍率
	 * 
	 * @param d
	 */
	public void setdmgbl(double d) {
		this._dmgblState.setdmgbl(d);
	}

	/**
	 * 武器加成攻击倍率
	 * 
	 * @return
	 */
	public double getdmgbl() {
		return this._dmgblState.getdmgbl();
	}

	private MEFAntiBotExecute _showGm; // 監測掛機的虛擬GM

	/**
	 * 設置監測掛機的臨時虛擬GM
	 *
	 * @param showGm
	 */
	public void set_showGm(final MEFAntiBotExecute showGm) {
		this._showGm = showGm;
	}

	/**
	 * 傳回監測掛機的臨時虛擬GM
	 *
	 * @return
	 */
	public MEFAntiBotExecute get_showGm() {
		return this._showGm;
	}

	/**
	 * 回答外掛檢測錯誤次數
	 */
	// 外掛檢測/BOSS 查詢零件（實體拆解第五十六輪抽出）；舊方法轉呼叫，外部介面不變。
	private final PcCheckGameState _checkGameState = new PcCheckGameState();

	public int getChack_game() {
		return this._checkGameState.getChack_game();
	}

	public void setChack_game(int chack_game) {
		this._checkGameState.setChack_game(chack_game);
	}
	public final long getCheckPluginTick() {
		return this._checkGameState.getCheckPluginTick();
	}
	public final void setCheckPluginTick() {
		this._checkGameState.setCheckPluginTick();
	}

	private L1Object _lastAttackObj; // 上一次被PC攻擊的物件

	/**
	 * 獲取上一次被角色攻擊的物件
	 *
	 * @return
	 */
	public L1Object get_lastAttackObj() {
		return _lastAttackObj;
	}

	/**
	 * BOSS查詢
	 *
	 * @return
	 */
	public int getBossSeachPage() {
		return this._checkGameState.getBossSeachPage();
	}

	/**
	 * BOSS查詢
	 *
	 * @param i
	 */
	public void setBossSeachPage(int i) {
		this._checkGameState.setBossSeachPage(i);
	}
}

