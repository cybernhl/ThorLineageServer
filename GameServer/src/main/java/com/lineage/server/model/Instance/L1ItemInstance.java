package com.lineage.server.model.Instance;

import static com.lineage.server.model.skill.L1SkillId.BLESS_WEAPON;
import static com.lineage.server.model.skill.L1SkillId.ENCHANT_WEAPON;
import static com.lineage.server.model.skill.L1SkillId.HOLY_WEAPON;
import static com.lineage.server.model.skill.L1SkillId.SHADOW_FANG;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Timer;
import java.util.TimerTask;

import com.lineage.data.item_etcitem.hole.CustomHoleGemData;
import com.lineage.data.item_etcitem.hole.CustomHoleGemDataByArmor;
import com.lineage.server.datatables.CustomAttachStatTable;
import com.lineage.server.datatables.CustomSpecialStatTable;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.lineage.data.event.GemItemSet;
import com.lineage.server.datatables.NpcTable;
import com.lineage.server.datatables.lock.PetReading;
import com.lineage.server.model.ItemAttachState;
import com.lineage.server.model.ItemCoreState;
import com.lineage.server.model.ItemDurabilityChargeState;
import com.lineage.server.model.ItemEnchantState;
import com.lineage.server.model.ItemEquipmentTimerRefState;
import com.lineage.server.model.ItemInnState;
import com.lineage.server.model.ItemMagicModifierState;
import com.lineage.server.model.ItemNameRefState;
import com.lineage.server.model.ItemProtectState;
import com.lineage.server.model.ItemTemplateRefState;
import com.lineage.server.model.ItemTimerRefState;
import com.lineage.server.model.ItemUseState;
import com.lineage.server.model.L1EquipmentTimer;
import com.lineage.server.model.L1Object;
import com.lineage.server.model.L1PcInventory;
import com.lineage.server.serverpackets.S_OwnCharStatus;
import com.lineage.server.serverpackets.S_ServerMessage;
import com.lineage.server.templates.L1Item;
import com.lineage.server.templates.L1ItemPower_name;
import com.lineage.server.templates.L1ItemGem;
import com.lineage.server.templates.L1Npc;
import com.lineage.server.templates.L1Pet;
import com.lineage.server.utils.RangeLong;

/**
 * 物品類控制項
 * @author dexc
 *
 */
public class L1ItemInstance extends L1Object {

	private static final Log _log = LogFactory.getLog(L1ItemInstance.class);

	private static final long serialVersionUID = 1L;

	// 物品核心零件（實體拆解第一百零九輪抽出）；舊方法轉呼叫，外部介面不變。
	private final ItemCoreState _coreState = new ItemCoreState();




	// 物品強化零件（實體拆解第八十六輪抽出）；舊方法轉呼叫，外部介面不變。
	private final ItemEnchantState _enchantState = new ItemEnchantState();


	// 物品耐久/次數零件（實體拆解第九十五輪抽出）；舊方法轉呼叫，外部介面不變。
	private final ItemDurabilityChargeState _durabilityChargeState = new ItemDurabilityChargeState();







	// 物品模板參照零件（實體拆解第一百三十七輪抽出）；舊方法轉呼叫，外部介面不變。
	private final ItemTemplateRefState _templateRefState = new ItemTemplateRefState();

	
	private final LastStatus _lastStatus = new LastStatus();

	// 物品計時/鑲嵌參照零件（實體拆解第一百二十六輪抽出）；舊方法轉呼叫，外部介面不變。
	private final ItemTimerRefState _timerRefState = new ItemTimerRefState();

	// 物品鑲嵌/能力零件（實體拆解第八十九輪抽出）；舊方法轉呼叫，外部介面不變。
	private final ItemAttachState _attachState = new ItemAttachState();
	/** [原碼] 裝備保護卷軸 */
	// 物品保護/卡片/擁有者零件（實體拆解第七十七輪抽出）；舊方法轉呼叫，外部介面不變。
	private final ItemProtectState _protectState = new ItemProtectState();

	/**
	 * [原碼] 裝備保護卷軸
	 *
	 * @return
	 */
	public boolean getproctect() {
		return this._protectState.getproctect();
	}

	/**
	 * [原碼] 裝備保護卷軸
	 *
	 * @param i
	 */
	public void setproctect(boolean i) {
		this._protectState.setproctect(i);
	}

	/** [原碼] 裝備保護卷軸 */

	/**
	 * [原碼] 裝備保護卷軸
	 *
	 * @return
	 */
	public int getProctectRom() {
		return this._protectState.getProctectRom();
	}

	/**
	 * [原碼] 裝備保護卷軸
	 *
	 * @param i
	 */
	public void setProctectRom(int i) {
		this._protectState.setProctectRom(i);
	}


	public int getProctectType() {
		return this._protectState.getProctectType();
	}

	public void setProctectType(int i) {
		this._protectState.setProctectType(i);
	}
	public L1ItemInstance() {
	}

	public L1ItemInstance(final L1Item item, final long count) {
		this();
		setItem(item);
		setCount(count);
	}

	public final void setAttachStat(final CustomAttachStatTable.CustomAttachStat stat) {
		this._timerRefState.setAttachStat(stat);
	}

	public final CustomAttachStatTable.CustomAttachStat getAttachStat() {
		return this._timerRefState.getAttachStat();
	}
	
	

	/**
	 * 傳回鑒定狀態
	 *
	 * @return 確認濟true、未確認false。
	 */
	public boolean isIdentified() {
		return this._coreState.isIdentified();
	}

	/**
	 * 設置鑒定狀態
	 *
	 * @param identified
	 *            確認濟true、未確認false。
	 */
	public void setIdentified(final boolean identified) {
		this._coreState.setIdentified(identified);
	}

	/**
	 * 傳回NAMEID
	 * @return
	 */
	public String getName() {
		//this._templateRefState.getItem().getName();
		return this._templateRefState.getItem().getNameId();
	}

	/**
	 * 傳回數量
	 *
	 * @return
	 */
	public long getCount() {
		return this._coreState.getCount();
	}

	/**
	 * 數量設置
	 *
	 * @param count
	 */
	public void setCount(final long count) {
		//System.out.println("數量設置:" + count);
		this._coreState.setCount(count);
	}

	/**
	 * 場次代號
	 * @return
	 */
	public String getGamNo() {
		return this._coreState.getGamno();
	}

	/**
	 * 設定場次代號
	 * @param gamno
	 */
	public void setGamNo(final String gamno) {
		this._coreState.setGamno(gamno);
	}

	/**
	 * 物品裝備狀態
	 *
	 * @return 已裝備true、未裝備false。
	 */
	public boolean isEquipped() {
		return this._coreState.isEquipped();
	}

	/**
	 * 設置物品裝備狀態
	 *
	 * @param equipped 已裝備true、未裝備false。
	 */
	public void setEquipped(final boolean equipped) {
		this._coreState.setEquipped(equipped);
	}

	public L1Item getItem() {
		return this._templateRefState.getItem();
	}

	public void setItem(final L1Item item) {
		this._templateRefState.setItem(item);
		this._coreState.setItemId(item.getItemId());
	}

	public int getItemId() {
		return this._coreState.getItemId();
	}

	public void setItemId(final int itemId) {
		this._coreState.setItemId(itemId);
	}

	/**
	 * 物品是否可以堆疊
	 * @return true:可以 false:不可以
	 */
	public boolean isStackable() {
		return this._templateRefState.getItem().isStackable();
	}

	@Override
	public void onAction(final L1PcInstance player) {
	}

	/**
	 * 物品強化質
	 * @return
	 */
	public int getEnchantLevel() {
		return this._enchantState.getEnchantLevel();
	}

	/**
	 * 設定物品強化質
	 * @param enchantLevel
	 */
	public void setEnchantLevel(final int enchantLevel) {
		this._enchantState.setEnchantLevel(enchantLevel);
	}

	public final int getAttachIndex() {
		return this._attachState.getAttachIndex();
	}

	public final void setAttachIndex(final int attach_index) {
		this._attachState.setAttachIndex(attach_index);
		if (attach_index > 0) {
			if (CustomAttachStatTable.get().getWeaponDatas().containsKey(attach_index)) {
				setAttachStat(CustomAttachStatTable.get().getWeaponDatas().get(attach_index));
			} else if (CustomAttachStatTable.get().getArmorDatas().containsKey(attach_index)) {
				setAttachStat(CustomAttachStatTable.get().getArmorDatas().get(attach_index));
			}
		} else {
			setAttachStat(null);
		}
	}
	public final int getSpecialStat() {
		return this._attachState.getSpecialStat();
	}
	public final void setSpecialStat(final int specialStat) {
		this._attachState.setSpecialStat(specialStat);
	}

	public final int getGemHole() {
		return this._attachState.getGemHole();
	}

	public final void setGemHole(final int gem_hole) {
		this._attachState.setGemHole(gem_hole);
	}

	public final int getGemHoleIndex() {
		return this._attachState.getGemHoleIndex();
	}

	public final void setGemHoleIndex(final int gem_hole_index) {
		this._attachState.setGemHoleIndex(gem_hole_index);
	}
	public int getAbilityPos1ID() {
		return this._attachState.getAbilityPos1ID();
	}
	public int getAbilityPos2ID() {
		return this._attachState.getAbilityPos2ID();
	}
	public int getAbilityPos3ID() {
		return this._attachState.getAbilityPos3ID();
	}
	public void setAbilityPos1(int set) {
		this._attachState.setAbilityPos1(set);
	}
	public void setAbilityPos2(int set) {
		this._attachState.setAbilityPos2(set);
	}
	public void setAbilityPos3(int set) {
		this._attachState.setAbilityPos3(set);
	}
	public int getCanAbilityType() {
		return this._attachState.getCanAbilityType();
	}
	public void setCanAbilityType(int set) {
		this._attachState.setCanAbilityType(set);
	}
	public int get_gfxid() {
		return this._templateRefState.getItem().getGfxId();
	}

	/**
	 * 傳回武器損壞度
	 * @return
	 */
	public int get_durability() {
		return this._durabilityChargeState.getDurability();
	}

	/**
	 * 傳回可用次數
	 * @return
	 */
	public int getChargeCount() {
		return this._durabilityChargeState.getChargeCount();
	}

	/**
	 * 設置可用次數
	 * @param i
	 */
	public void setChargeCount(final int i) {
		this._durabilityChargeState.setChargeCount(i);
	}

	/**
	 * 剩餘時間
	 * @return
	 */
	public int getRemainingTime() {
		return this._durabilityChargeState.getRemainingTime();
	}

	/**
	 * 剩餘時間
	 * @param i
	 */
	public void setRemainingTime(final int i) {
		this._durabilityChargeState.setRemainingTime(i);
	}

	public void setLastUsed(final Timestamp t) {
		this._coreState.setLastUsed(t);
	}

	public Timestamp getLastUsed() {
		return this._coreState.getLastUsed();
	}

	public int getLastWeight() {
		return this._coreState.getLastWeight();
	}

	public void setLastWeight(final int weight) {
		this._coreState.setLastWeight(weight);
	}

	/**
	 * 祝福 0/128
	 * 一般 1/129
	 * 詛咒 2/130
	 * ?? 3/131
	 * @param i
	 */
	public void setBless(final int i) {
		this._enchantState.setBless(i);
	}

	/**
	 * 祝福 0/128
	 * 一般 1/129
	 * 詛咒 2/130
	 * ?? 3/131
	 * @return
	 */
	public int getBless() {
		return this._enchantState.getBless();
	}

	/**
	 * 屬性強化類型
	 * @param i
	 */
	public void setAttrEnchantKind(final int i) {
		this._enchantState.setAttrEnchantKind(i);
	}

	/**
	 * 屬性強化類型
	 * @return
	 */
	public int getAttrEnchantKind() {
		return this._enchantState.getAttrEnchantKind();
	}

	/**
	 * 屬性強化質
	 * @param i
	 */
	public void setAttrEnchantLevel(final int i) {
		this._enchantState.setAttrEnchantLevel(i);
	}
	

	/**
	 * 0:未使用 1:使用中 2:到期
	 * @return
	 */
	public int get_card_use() {
		return this._protectState.get_card_use();
	}
	
	/**
	 * 0:未使用 1:使用中 2:到期
	 * @param card_use
	 */
	public void set_card_use(int card_use) {
		this._protectState.set_card_use(card_use);
	}

	/**
	 * 屬性強化質
	 * @return
	 */
	public int getAttrEnchantLevel() {
		return this._enchantState.getAttrEnchantLevel();
	}

	/*
	 * 耐久性、0~127 -值許可。
	 */
	public void set_durability(int i) {
		this._durabilityChargeState.setDurability(i);
	}

	public int getWeight() {
		if (getItem().getWeight() == 0) {
			return 0;
			
		} else {
			return (int) Math.max(getCount() * getItem().getWeight() / 1000, 1);
		}
	}

	/**
	 * 前回DB保存際格納
	 */
	public class LastStatus {

		public long count;

		public int itemId;

		public boolean isEquipped = false;

		public int enchantLevel;

		public boolean isIdentified = true;

		public int durability;

		public int chargeCount;

		public int remainingTime;

		public Timestamp lastUsed = null;

		public int bless;

		public int attrEnchantKind;

		public int attrEnchantLevel;

		//private String gamno;

		public void updateAll() {
			count = getCount();
			itemId = getItemId();
			isEquipped = isEquipped();
			isIdentified = isIdentified();
			enchantLevel = getEnchantLevel();
			durability = get_durability();
			chargeCount = getChargeCount();
			remainingTime = getRemainingTime();
			lastUsed = getLastUsed();
			bless = getBless();
			attrEnchantKind = getAttrEnchantKind();
			attrEnchantLevel = getAttrEnchantLevel();
			//this.gamno = L1ItemInstance.this.getGamNo();
		}

		public void updateCount() {
			count = getCount();
		}

		public void updateItemId() {
			itemId = getItemId();
		}

		public void updateEquipped() {
			isEquipped = isEquipped();
		}

		public void updateIdentified() {
			isIdentified = isIdentified();
		}

		public void updateEnchantLevel() {
			enchantLevel = getEnchantLevel();
		}

		/**
		 * 更新武器損壞度
		 */
		public void updateDuraility() {
			durability = get_durability();
		}

		public void updateChargeCount() {
			chargeCount = getChargeCount();
		}

		public void updateRemainingTime() {
			remainingTime = getRemainingTime();
		}

		public void updateLastUsed() {
			lastUsed = getLastUsed();
		}

		public void updateBless() {
			bless = getBless();
		}

		public void updateAttrEnchantKind() {
			attrEnchantKind = getAttrEnchantKind();
		}

		public void updateAttrEnchantLevel() {
			attrEnchantLevel = getAttrEnchantLevel();
		}

		/*public void updateGamno() {
			this.gamno = L1ItemInstance.this.getGamNo();
		}*/
	}

	public LastStatus getLastStatus() {
		return _lastStatus;
	}

	/**
	 * 前回DB保存時變化集合返。
	 */
	public int getRecordingColumns() {
		int column = 0;

		if (getCount() != _lastStatus.count) {
			column += L1PcInventory.COL_COUNT;
		}
		if (getItemId() != _lastStatus.itemId) {
			column += L1PcInventory.COL_ITEMID;
		}
		if (isEquipped() != _lastStatus.isEquipped) {
			column += L1PcInventory.COL_EQUIPPED;
		}
		if (getEnchantLevel() != _lastStatus.enchantLevel) {
			column += L1PcInventory.COL_ENCHANTLVL;
		}
		if (get_durability() != _lastStatus.durability) {
			column += L1PcInventory.COL_DURABILITY;
		}
		if (getChargeCount() != _lastStatus.chargeCount) {
			column += L1PcInventory.COL_CHARGE_COUNT;
		}
		if (getLastUsed() != _lastStatus.lastUsed) {
			column += L1PcInventory.COL_DELAY_EFFECT;
		}
		if (isIdentified() != _lastStatus.isIdentified) {
			column += L1PcInventory.COL_IS_ID;
		}
		if (getRemainingTime() != _lastStatus.remainingTime) {
			column += L1PcInventory.COL_REMAINING_TIME;
		}
		if (getBless() != _lastStatus.bless) {
			column += L1PcInventory.COL_BLESS;
		}
		if (getAttrEnchantKind() != _lastStatus.attrEnchantKind) {
			column += L1PcInventory.COL_ATTR_ENCHANT_KIND;
		}
		if (getAttrEnchantLevel() != _lastStatus.attrEnchantLevel) {
			column += L1PcInventory.COL_ATTR_ENCHANT_LEVEL;
		}

		return column;
	}

	/**
	 * 背包/倉庫 物件完整名稱取回<br>
	 */
	public String getNumberedViewName(final long count) {
		final StringBuilder name = new StringBuilder(getNumberedName(count, true));
        int itemType2 = getItem().getType2();
		int itemId = getItem().getItemId();
		if (this.getAttachIndex() > 0) { // 暫時使用
			if (getItem().getUseType() == 1) {
				if (CustomAttachStatTable.get().getWeaponDatas().containsKey(this.getAttachIndex())) {
					final CustomAttachStatTable.CustomAttachStat data = CustomAttachStatTable.get().getWeaponDatas().get(this.getAttachIndex());
					name.append(data.get附魔名稱());
				}
			} else {
				if (CustomAttachStatTable.get().getArmorDatas().containsKey(this.getAttachIndex())) {
					final CustomAttachStatTable.CustomAttachStat data = CustomAttachStatTable.get().getArmorDatas().get(this.getAttachIndex());
					name.append(data.get附魔名稱());
				}
			}
		}
		if (this._useState.getTime() != null) {
			final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
			name.append("[" + sdf.format(this._useState.getTime()) + "]"); // 使用期限
		}
		if (getCanAbilityType() == 1) {
			name.append("[潛力:未鑑定]");
		} else if (getCanAbilityType() == 2) {
			name.append("[一排潛]");
		} else if (getCanAbilityType() == 3) {
			name.append("[兩排潛]");
		} else if (getCanAbilityType() == 4) {
			name.append("[三排潛]");
		}
		//武器寶石鑲嵌系統
		if (get_Gem_name() != null && this._templateRefState.getItem().getUseType() == 1) {
			int dmgcount = 0;
			dmgcount += get_Gem_name().get_punchcount();
			name.append("[已鑲嵌:");
			name.append(dmgcount);
			name.append("|可鑲嵌:");
			name.append(GemItemSet.ARMORHOLE);
			name.append("]");
		}
		String string = "";


		if (this._nameRefState.getPowerName() != null) {
			name.append(" \\fT");
			for (int i = 0 ; i < this._nameRefState.getPowerName().get_hole_count() ; i++) {
				switch (i) {
				case 0:
					name.append(set_hole_name(this._nameRefState.getPowerName().get_hole_1()));
					break;
				case 1:
					name.append(set_hole_name(this._nameRefState.getPowerName().get_hole_2()));
					break;
				case 2:
					name.append(set_hole_name(this._nameRefState.getPowerName().get_hole_3()));
					break;
				case 3:
					name.append(set_hole_name(this._nameRefState.getPowerName().get_hole_4()));
					break;
				case 4:
					name.append(set_hole_name(this._nameRefState.getPowerName().get_hole_5()));
					break;
				}
			}
		}
		
	     // 自动内挂
 		/*if (isIdentified()
 				&& (getItemId() >= 70429 && getItemId() <= 70440 || getItemId() >= 70534
 						&& getItemId() <= 70535 || getItemId() == 81273 || getItemId() == 270719|| getItemId() == 61001)) {
 			if (!isNowAuto()) {
 				name.append(" (OFF)");
 			} else {
 				name.append(" (ON)");
 			}
 		}*/
		
		switch (this._templateRefState.getItem().getUseType()) {
		default:
			if (isEquippedTemp()) {
				// 防具/武器/道具 類型物件送出使用中物件上方會出現E
				name.append(" ($117)"); // 使用中
			}
			break;
			
		case -12: // 寵物用具
			if (isEquipped()) {
				name.append(" ($117)"); // 使用中(Worn)
			}
			break;

		case -4: // 項圈
			final L1Pet pet = PetReading.get().getTemplate(getId());
			if (pet != null) {
				final L1Npc npc = NpcTable.get().getTemplate(pet.get_npcid());
				name.append("[Lv." + pet.get_level() + "]" + pet.get_name() + " HP" + pet.get_hp() + " " + npc.get_nameid());
			}
			break;
			
		case 1: // 武器
			if (isEquipped()) {
				// 武器 類型物件送出使用中物件上方會出現E
				name.append(" ($9)"); // 揮舞(Armed)
			}
			break;
		case 0: // 普通道具
			if (get_card_use() == 1) {
				name.append(" ($117)"); // 使用中(Worn)
			}
		case 10: // 照明道具
			if (isNowLighting()) {
				name.append(" ($10)");// 打開
			}
			switch (this._templateRefState.getItem().getItemId()) {
			case 40001: // 燈
			case 40002: // 燈籠
				if (getRemainingTime() <= 0) {
					name.append(" ($11)");// 無油
				}
				break;
			}
			break;

		case 2: // 盔甲
		case 18: // T恤
		case 19: // 斗篷
		case 20: // 手套
		case 21: // 靴
		case 22: // 頭盔
		case 23: // 戒指
		case 24: // 項鏈
		case 25: // 盾牌
		case 37: // 腰帶
		case 40: // 耳環
		case 43:// 副助道具
		case 44:// 副助道具
		case 45:// 副助道具
		case 48:// 副助道具
		case 47:// 副助道具
		case 0x7FFF:
		case 0x8000:
		case 0x8001:
		case 0x8002:
		case 0x8003:
		case 0x8004:
		case 0x8005:
		case 0x8006:
		case 0x8007:
		case 0x8008:
			if (isEquipped()) {
				// 防具/道具 類型物件送出使用中物件上方會出現E
				name.append(" ($117)"); // 使用中(Worn)
			}
			break;
		}
		//name.append(":" + this._templateRefState.getItem().getItemId());
		if (getGemHoleIndex() > 0) {
			if (getItem().getUseType() == 1) {
				if (CustomHoleGemData.getInstance().containsKeyByIndex(getGemHoleIndex())) {
					name.append("[").append(CustomHoleGemData.getInstance().getGemDataByIndex(getGemHoleIndex()).getName()).append("]");
				}
			} else {
				if (CustomHoleGemDataByArmor.getInstance().containsKeyByIndex(getGemHoleIndex())) {
					name.append("[").append(CustomHoleGemDataByArmor.getInstance().getGemDataByIndex(getGemHoleIndex()).getName()).append("]");
				}
			}
		} else if (getGemHole() > 0) {
			name.append("[").append("未鑲崁").append("]");
		}
		return name.toString();
	}

	private String set_hole_name(int hole) {
		String string = "";
		switch (hole) {
		case 0:
			string = "◎";
			break;
		case 1:
			string = "力";
			break;
		case 2:
			string = "敏";
			break;
		case 3:
			string = "體";
			break;
		case 4:
			string = "精";
			break;
		case 5:
			string = "智";
			break;
		case 6:
			string = "魅";
			break;
		case 7:
			string = "血";
			break;
		case 8:
			string = "魔";
			break;
		case 9:
			if (this.getItem().getType2() == 1) {
				string = "攻";
			}
			break;
		case 10:
			if (this.getItem().getType2() == 2) {
				string = "防";
			}
			break;
		case 11:
			if (this.getItem().getType2() == 2) {
				string = "抗";
			}
			break;
		}
		return string;
	}

	/**
	 * 背包會倉庫名稱顯示。<br>
	 * 範例: +6 匕首 (揮舞)
	 */
	public String getViewName() {
		return getNumberedViewName(this._coreState.getCount());
	}

	/**
	 * 返回顯示名稱。<br>
	 * 範例:強力治癒藥水(50) / +6 匕首
	 */
	public String getLogName() {
		return getNumberedName(this._coreState.getCount(), true);
	}
	
	/**
	 * 物件完整名稱取回
	 * @param count 數量
	 * @param mode 模式 true:使用NAMEID false:使用中文註解名稱
	 * @return
	 */
	public String getNumberedName(final long count, final boolean mode) {
		final StringBuilder name = new StringBuilder();
		if (this.getSpecialStat() > 0) {
			name.append("強化 ");
		}
		if (getproctect()) {
			name.append("(保護中) ");
		}
		// 顯示特殊屬性物品額外名稱
	
		if (this.isIdentified()) {
			switch (this._templateRefState.getItem().getUseType()) {
			case 1:// 武器
				// 追加值
				if (getEnchantLevel() >= 0) {
					name.append("+" + getEnchantLevel() + " ");
					
				} else if (getEnchantLevel() < 0) {
					name.append(String.valueOf(getEnchantLevel()) + " ");
				}
				// 附加屬性
				final int attrEnchantLevel = getAttrEnchantLevel();
				if (attrEnchantLevel > 0) {
					name.append(attrEnchantLevel());
				}
				break;

			case 2: // 盔甲
			case 20: // 手套
			case 21: // 靴
			case 22: // 頭盔
				
			case 18: // T恤
			case 19: // 斗篷
			case 25: // 盾牌
			case 23:// 戒指
			case 24:// 項鏈
			case 37:// 腰帶
			case 40:// 耳環
				// 追加值
				if (getEnchantLevel() >= 0) {
					name.append("+" + getEnchantLevel() + " ");
					
				} else if (getEnchantLevel() < 0) {
					name.append(String.valueOf(getEnchantLevel()) + " ");
				}
				break;
			}
		}

		if (mode) {
			name.append(this._templateRefState.getItem().getNameId());
			
		} else {
			name.append(this._templateRefState.getItem().getName());
		}
		if (this.getBless() == 0) {
			switch (getItem().getUseType()) {
				case 1: // 武器
				case 2: // 盔甲
				case 18: // T恤
				case 19: // 斗篷
				case 20: // 手套
				case 21: // 靴
				case 22: // 頭盔
				case 25: // 盾牌
				case 40: // 耳環
				case 23: // 戒指
				case 24: // 項鏈
				case 37: // 腰帶
					name.append("[祝福]");
					break;
			}
		}

		if (this._templateRefState.getItem().getUseType() == -5) { // 食人妖精競賽票
			name.append("\\f_[" + getGamNo() + "]");
		}

		if (this.isIdentified()) {
			// 資料庫原始最大可用次數大於0
			if (getItem().getMaxChargeCount() > 0) {
				name.append(" (" + getChargeCount() + ")");
				
			} else {
				switch (this._templateRefState.getItem().getItemId()) {
				case 20383: // 軍馬頭盔
					name.append(" (" + getChargeCount() + ")");
					break;

				default:
					break;
				}
			}

			// 武器/防具 具有使用時間
			if ((getItem().getMaxUseTime() > 0) && (getItem().getType2() != 0)) {
				name.append(" (" + getRemainingTime() + ")");
			}
		}

		if (count > 1) {
			if (count < 1000000000) {
				name.append(" (" + count + ")");

			} else {
				name.append(" (" + RangeLong.scount(count) + ")");
			}
		}

		return name.toString();
	}
	
	// 屬性武器
	private static final String[][] _attrEnchant = new String[][]{
			new String[]{"土靈『一階』", "土靈『二階』", "土靈『三階』", "土靈『四階』", "土靈『五階』"},// 地之, 崩裂, 地靈
			new String[]{"火靈『一階』", "火靈『二階』", "火靈『三階』", "火靈『四階』", "火靈『五階』"},// 火之, 烈焰, 火靈
			new String[]{"水靈『一階』", "水靈『二階』", "水靈『三階』", "水靈『四階』", "水靈『五階』"},// 水之, 海嘯, 水靈
			new String[]{"風之 ", "暴風 ", "風靈 "},// 風之, 暴風, 風靈
			// ADD LOLI
			new String[]{"光之 ", "閃耀 ", "光靈 "},
			new String[]{"暗之 ", "陰影 ", "暗靈 "},
			new String[]{"聖之 ", "神聖 ", "聖靈 "},
			new String[]{"邪之 ", "邪惡 ", "邪靈 "},
			new String[]{"金靈『一階』", "金靈『二階』", "金靈『三階』", "金靈『四階』", "金靈『五階』"},
			new String[]{"木靈『一階』", "木靈『二階』", "木靈『三階』", "木靈『四階』", "木靈『五階』"},
	};
	
	/**
	 * 屬性武器
	 * @return
	 */
	private StringBuilder attrEnchantLevel() {
		final StringBuilder attrEnchant = new StringBuilder();

		final int attrEnchantLevel = this.getAttrEnchantLevel();
		int type = 0;
		switch (this.getAttrEnchantKind()) {
		case 1: // 地
			type = 0;
			break;

		case 2: // 火
			type = 1;
			break;

		case 4: // 水
			type = 2;
			break;
			
		case 8: // 風
			type = 3;
			break;
			
		case 16: // 光
			type = 4;
			break;
			
		case 32: // 暗
			type = 5;
			break;
			
		case 64: // 聖
			type = 6;
			break;
			
		case 128: // 邪
			type = 7;
			break;
		case 256:
			type = 8;
			break;
		case 512:
			type = 9;
			break;
		default:
			break;
		}
		attrEnchant.append(_attrEnchant[type][attrEnchantLevel-1]);
		return attrEnchant;
	}

	
	/**
	 * 物品詳細資料
	 */
	public byte[] getStatusBytes() {
		final L1ItemStatus itemInfo = new L1ItemStatus(this);
		return itemInfo.getStatusBytes().getBytes();
	}
	
	/**
	 * 抗魔
	 * @return
	 */
	public int getMr() {
		final L1ItemPower itemPower = new L1ItemPower(this);
		return itemPower.getMr();
	}

	class EnchantTimer extends TimerTask {

		public EnchantTimer() {
		}

		@Override
		public void run() {
			try {
				final int type = getItem().getType();
				final int type2 = getItem().getType2();
				final int objid = getId();
				if ((L1ItemInstance.this._timerRefState.getPc() != null) && L1ItemInstance.this._timerRefState.getPc().getInventory().getItem(objid) != null) {
					if ((type == 2) && (type2 == 2) && isEquipped()) {
						L1ItemInstance.this._timerRefState.getPc().addAc(3);
						L1ItemInstance.this._timerRefState.getPc().sendPackets(new S_OwnCharStatus(L1ItemInstance.this._timerRefState.getPc()));
					}
				}
				setAcByMagic(0);
				setDmgByMagic(0);
				setHolyDmgByMagic(0);
				setHitByMagic(0);
				// 308 你的 %0%o 失去了光芒。
				L1ItemInstance.this._timerRefState.getPc().sendPackets(new S_ServerMessage(308, getLogName()));
				L1ItemInstance.this._timerRefState.setRunning(false);
				L1ItemInstance.this._timerRefState.setTimer(null);

			} catch (final Exception e) {
				_log.warn("EnchantTimer: " + getItemId());
			}
		}
	}

	// 物品魔法修正零件（實體拆解第七十六輪抽出）；舊方法轉呼叫，外部介面不變。
	private final ItemMagicModifierState _magicModifierState = new ItemMagicModifierState();

	/**
	 * 魔法增加額外防禦力
	 * @return
	 */
	public int getAcByMagic() {
		return this._magicModifierState.getAcByMagic();
	}

	/**
	 * 魔法增加額外防禦力
	 * @param i
	 */
	public void setAcByMagic(final int i) {
		this._magicModifierState.setAcByMagic(i);
	}


	/**
	 * 魔法增加額外攻擊
	 * @return
	 */
	public int getDmgByMagic() {
		int adddmg = 0;
		if (this._nameRefState.getPowerName() != null && this.getItem().getType2() == 1) {
			switch (this._nameRefState.getPowerName().get_hole_1()) {
			case 9:// 攻  額外攻擊+3
				adddmg += 3;
				break;
			}
			switch (this._nameRefState.getPowerName().get_hole_2()) {
			case 9:// 攻  額外攻擊+3
				adddmg += 3;
				break;
			}
			switch (this._nameRefState.getPowerName().get_hole_3()) {
			case 9:// 攻  額外攻擊+3
				adddmg += 3;
				break;
			}
			switch (this._nameRefState.getPowerName().get_hole_4()) {
			case 9:// 攻  額外攻擊+3
				adddmg += 3;
				break;
			}
			switch (this._nameRefState.getPowerName().get_hole_5()) {
			case 9:// 攻  額外攻擊+3
				adddmg += 3;
				break;
            }
        }
		//武器寶石鑲嵌系統 同步魔法命中
		if (get_Gem_name() != null) {
			final L1ItemGem Gem = get_Gem_name();
			adddmg += Gem.get_dmgew();
		}
		//end
        return this._magicModifierState.getDmgByMagic() + adddmg;
    }

	/**
	 * 魔法增加額外攻擊
	 * @param i
	 */
	public void setDmgByMagic(final int i) {
		this._magicModifierState.setDmgByMagic(i);
	}


	public int getHolyDmgByMagic() {
		return this._magicModifierState.getHolyDmgByMagic();
	}

	public void setHolyDmgByMagic(final int i) {
		this._magicModifierState.setHolyDmgByMagic(i);
	}

	
	

    /**
     * 魔法增加額外命中
     * 
     * @return
     */
	public int getHitByMagic() {
		//武器寶石鑲嵌系統 同步命中
		int adddhit = 0;
		if (get_Gem_name() != null) {
			final L1ItemGem Gem = get_Gem_name();
			adddhit += Gem.get_hit();
		}
		return this._magicModifierState.getHitByMagic() + adddhit;
		//end
		//return _hitByMagic; (moved to ItemMagicModifierState)
	}

	/**
	 * 魔法增加額外命中
	 * @param i
	 */
	public void setHitByMagic(final int i) {
		this._magicModifierState.setHitByMagic(i);
	}

	/**
	 * 盔甲強化時間軸
	 * @param pc
	 * @param skillId
	 * @param skillTime
	 */
	public void setSkillArmorEnchant(final L1PcInstance pc, final int skillId, final int skillTime) {
		final int type = getItem().getType();
		final int type2 = getItem().getType2();
		if (this._timerRefState.isRunning()) {
			this._timerRefState.getTimer().cancel();
			final int objid = this.getId();
			if ((pc != null) && pc.getInventory().getItem(objid) != null) {
				if ((type == 2) && (type2 == 2) && isEquipped()) {
					pc.addAc(getAcByMagic());
					pc.sendPackets(new S_OwnCharStatus(pc));
				}
			}
			setAcByMagic(0);
			this._timerRefState.setRunning(false);
			this._timerRefState.setTimer(null);
		}

		if ((type == 2) && (type2 == 2) && isEquipped()) {
			pc.addAc(-3);
			pc.sendPackets(new S_OwnCharStatus(pc));
		}
		setAcByMagic(3);
		this._timerRefState.setPc(pc);
		this._useState.setCharObjid(this._timerRefState.getPc().getId());

		this._timerRefState.setTimer(new EnchantTimer());
		(new Timer()).schedule(this._timerRefState.getTimer(), skillTime);
		this._timerRefState.setRunning(true);
	}

	/**
	 * 武器強化時間軸
	 * @param pc
	 * @param skillId
	 * @param skillTime
	 */
	public void setSkillWeaponEnchant(final L1PcInstance pc, final int skillId, final int skillTime) {
		if (getItem().getType2() != 1) {
			return;
		}
		if (this._timerRefState.isRunning()) {
			this._timerRefState.getTimer().cancel();
			setDmgByMagic(0);
			setHolyDmgByMagic(0);
			setHitByMagic(0);
			this._timerRefState.setRunning(false);
			this._timerRefState.setTimer(null);
		}

		switch (skillId) {
		case HOLY_WEAPON:
			setHolyDmgByMagic(1);
			setHitByMagic(1);
			break;

		case ENCHANT_WEAPON:
			setDmgByMagic(2);
			break;

		case BLESS_WEAPON:
			setDmgByMagic(2);
			setHitByMagic(2);
			break;

		case SHADOW_FANG:
			setDmgByMagic(5);
			break;

		default:
			break;
		}

		this._timerRefState.setPc(pc);
		this._useState.setCharObjid(this._timerRefState.getPc().getId());
		
		this._timerRefState.setTimer(new EnchantTimer());
		(new Timer()).schedule(this._timerRefState.getTimer(), skillTime);
		this._timerRefState.setRunning(true);
	}


	public int getItemOwnerId() {
		return this._protectState.getItemOwnerId();
	}

	public void setItemOwnerId(final int i) {
		this._protectState.setItemOwnerId(i);
	}

	// 物品裝備計時參照零件（實體拆解第一百三十八輪抽出）；舊方法轉呼叫，外部介面不變。
	private final ItemEquipmentTimerRefState _equipmentTimerRefState = new ItemEquipmentTimerRefState();

	/**
	 * 計時物件啟用
	 * @param pc
	 */
	public void startEquipmentTimer(final L1PcInstance pc) {
		if (getRemainingTime() > 0) {
			this._equipmentTimerRefState.setEquipmentTimer(new L1EquipmentTimer(pc, this));
			final Timer timer = new Timer(true);
			timer.scheduleAtFixedRate(this._equipmentTimerRefState.getEquipmentTimer(), 1000, 1000);
		}
	}

	/**
	 * 計時物件停止計時
	 * @param pc
	 */
	public void stopEquipmentTimer(final L1PcInstance pc) {
		if (getRemainingTime() > 0) {
			this._equipmentTimerRefState.getEquipmentTimer().cancel();
			this._equipmentTimerRefState.setEquipmentTimer(null);
		}
	}

	// 物品使用狀態零件（實體拆解第一百二十一輪抽出）；舊方法轉呼叫，外部介面不變。
	private final ItemUseState _useState = new ItemUseState();

	public boolean isNowLighting() {
		return this._useState.isNowLighting();
	}

	public void setNowLighting(final boolean flag) {
		this._useState.setNowLighting(flag);
	}
	
	/**
	 * 傳回物件使用中
	 * @return
	 */
	public boolean isEquippedTemp() {
		return this._coreState.isEquippedTemp();
	}

	/**
	 * 設置物件使用中
	 * @param isEquippedTemp
	 */
	public void set_isEquippedTemp(final boolean isEquippedTemp) {
		this._coreState.setEquippedTemp(isEquippedTemp);
	}
	
	/**
	 * 完成套裝
	 * @param isMatch
	 */
	public void setIsMatch(final boolean isMatch) {
		this._useState.setMatch(isMatch);
	}
	
	/**
	 * 完成套裝
	 * @return true:完成套裝 false:未完成套裝
	 */
	public boolean isMatch() {
		return this._useState.isMatch();
	}
	
	/**
	 * 設置物品使用者OBJID
	 * @param char_objid
	 */
	public void set_char_objid(int char_objid) {
		this._useState.setCharObjid(char_objid);
	}
	
	/**
	 * 物品使用者OBJID
	 * @return _skilltime
	 */
	public int get_char_objid() {
		return this._useState.getCharObjid();
	}
	
	/**
	 * 設置物品使用期限結束時間
	 * @param time
	 */
	public void set_time(Timestamp time) {
		this._useState.setTime(time);
	}
	
	/**
	 * 物品使用期限結束時間
	 * @return _skilltime
	 */
	public Timestamp get_time() {
		return this._useState.getTime();
	}

	public boolean isRunning() {
		return this._timerRefState.getTimer() != null;
	}

	// 凹槽
	// 物品凹槽/寶石參照零件（實體拆解第一百三十九輪抽出）；舊方法轉呼叫，外部介面不變。
	private final ItemNameRefState _nameRefState = new ItemNameRefState();

	public void set_power_name(L1ItemPower_name power_name) {
		this._nameRefState.setPowerName(power_name);
	}
	
	public L1ItemPower_name get_power_name() {
		return this._nameRefState.getPowerName();
	}
	
	// 屬性武器
	private static final String[][] _attrEnchantString = new String[][]{
			new String[]{"土靈『一階』", "土靈『二階』", "土靈『三階』", "土靈『四階』", "土靈『五階』"},// 地之, 崩裂, 地靈
			new String[]{"火靈『一階』", "火靈『二階』", "火靈『三階』", "火靈『四階』", "火靈『五階』"},// 火之, 烈焰, 火靈
			new String[]{"水靈『一階』", "水靈『二階』", "水靈『三階』", "水靈『四階』", "水靈『五階』"},// 水之, 海嘯, 水靈
			new String[]{"風之 ", "暴風 ", "風靈 "},// 風之, 暴風, 風靈
			// ADD LOLI
			new String[]{"光之 ", "閃耀 ", "光靈 "},
			new String[]{"暗之 ", "陰影 ", "暗靈 "},
			new String[]{"聖之 ", "神聖 ", "聖靈 "},
			new String[]{"邪之 ", "邪惡 ", "邪靈 "},
			new String[]{"金靈『一階』", "金靈『二階』", "金靈『三階』", "金靈『四階』", "金靈『五階』"},
			new String[]{"木靈『一階』", "木靈『二階』", "木靈『三階』", "木靈『四階』", "木靈『五階』"},
	};

	public String getNumberedName_to_String() {
		final StringBuilder name = new StringBuilder();
		// 追加值
		if (getEnchantLevel() >= 0) {
			name.append("+" + getEnchantLevel() + " ");
			
		} else if (getEnchantLevel() < 0) {
			name.append(String.valueOf(getEnchantLevel()) + " ");
		}
		
		switch (this._templateRefState.getItem().getUseType()) {
		case 1:// 武器
			// 附加屬性
			final int attrEnchantLevel = getAttrEnchantLevel();
			if (attrEnchantLevel > 0) {
				int type = 0;
				switch (this.getAttrEnchantKind()) {
				case 1: // 地
					type = 0;
					break;

				case 2: // 火
					type = 1;
					break;

				case 4: // 水
					type = 2;
					break;
					
				case 8: // 風
					type = 3;
					break;
					
				case 16: // 光
					type = 4;
					break;
					
				case 32: // 暗
					type = 5;
					break;
					
				case 64: // 聖
					type = 6;
					break;
					
				case 128: // 邪
					type = 7;
					break;
				case 256: // 邪
					type = 8;
					break;
				case 512: // 邪
					type = 9;
					break;
				}
				name.append(_attrEnchantString[type][attrEnchantLevel-1]);
			}
			break;

		case 2: // 盔甲
		case 20: // 手套
		case 21: // 靴
		case 22: // 頭盔
		case 18: // T恤
		case 19: // 斗篷
		case 25: // 盾牌
		case 23:// 戒指
		case 24:// 項鏈
		case 37:// 腰帶
		case 40:// 耳環
			break;
		}
		
		name.append(this._templateRefState.getItem().getName());
		// 資料庫原始最大可用次數大於0
		if (getItem().getMaxChargeCount() > 0) {
			name.append(" (" + getChargeCount() + ")");
			
		} else {
			switch (this._templateRefState.getItem().getItemId()) {
			case 20383: // 軍馬頭盔
				name.append(" (" + getChargeCount() + ")");
				break;

			default:
				break;
			}
		}

		if (this._nameRefState.getPowerName() != null) {
			for (int i = 0 ; i < this._nameRefState.getPowerName().get_hole_count() ; i++) {
				switch (i) {
				case 0:
					name.append(set_hole_name(this._nameRefState.getPowerName().get_hole_1()));
					break;
				case 1:
					name.append(set_hole_name(this._nameRefState.getPowerName().get_hole_2()));
					break;
				case 2:
					name.append(set_hole_name(this._nameRefState.getPowerName().get_hole_3()));
					break;
				case 3:
					name.append(set_hole_name(this._nameRefState.getPowerName().get_hole_4()));
					break;
				case 4:
					name.append(set_hole_name(this._nameRefState.getPowerName().get_hole_5()));
					break;
				}
			}
		}

		long count = this.getCount();
		if (count > 1) {
			if (count < 1000000000) {
				name.append(" (" + count + ")");

			} else {
				name.append(" (" + RangeLong.scount(count) + ")");
			}
		}
		return name.toString();
	}
	
	
	//武器寶石鑲嵌系統
	public void set_Gem_name(L1ItemGem Gem_name) {
		this._nameRefState.setGemName(Gem_name);
	}
	public L1ItemGem get_Gem_name() {
		return this._nameRefState.getGemName();
	}
	//end

	/**
	 * 取得附魔小怪傷害
	 * @return
	 */
	public final int getAttachDmgSmall() {
		int ret = 0;
		if (this._timerRefState.getAttachStat() != null) {
			ret += this._timerRefState.getAttachStat().get小怪傷害();
		}
		if (this._attachState.getSpecialStat() > 0) {
			final int itemId = this.getItemId();
			if (CustomSpecialStatTable.get().getSpecialDatas().containsKey(itemId)) {
				ret += CustomSpecialStatTable.get().getSpecialDatas().get(itemId).get小怪傷害();
			} else {
				// TODO 裝備/武器/飾品
			}
		}
		return ret;
	}

	/**
	 * 取得附魔小怪傷害
	 * @return
	 */
	public final int getAttachDmgLarge() {
		int ret = 0;
		if (this._timerRefState.getAttachStat() != null) {
			ret += this._timerRefState.getAttachStat().get大怪傷害();
		}
		if (this._attachState.getSpecialStat() > 0) {
			final int itemId = this.getItemId();
			if (CustomSpecialStatTable.get().getSpecialDatas().containsKey(itemId)) {
				ret += CustomSpecialStatTable.get().getSpecialDatas().get(itemId).get大怪傷害();
			} else {
				// TODO 裝備/武器/飾品
			}
		}
		return ret;
	}
	/**
	 * 取得附魔魔法攻擊
	 * @return
	 */
	public final int getAttachMagicDamage() {
		int ret = 0;
		if (this._timerRefState.getAttachStat() != null) {
			ret += this._timerRefState.getAttachStat().get魔法攻擊();
		}
		if (this._attachState.getSpecialStat() > 0) {
			final int itemId = this.getItemId();
			if (CustomSpecialStatTable.get().getSpecialDatas().containsKey(itemId)) {
				ret += CustomSpecialStatTable.get().getSpecialDatas().get(itemId).get魔法攻擊();
			} else {
				// TODO 裝備/武器/飾品
			}
		}
		return ret;
	}

	/**
	 * 取得附魔吸血
	 * @return
	 */
	public final int getAttachDrainHp() {
		int ret = 0;
		if (this._timerRefState.getAttachStat() != null) {
			ret += this._timerRefState.getAttachStat().get吸血();
		}
		if (this._attachState.getSpecialStat() > 0) {
			final int itemId = this.getItemId();
			if (CustomSpecialStatTable.get().getSpecialDatas().containsKey(itemId)) {
				ret += CustomSpecialStatTable.get().getSpecialDatas().get(itemId).get吸血();
			} else {
				// TODO 裝備/武器/飾品
			}
		}
		return ret;
	}

	/**
	 * 取得附魔吸魔
	 * @return
	 */
	public final int getAttachDrainMp() {
		int ret = 0;
		if (this._timerRefState.getAttachStat() != null) {
			ret += this._timerRefState.getAttachStat().get吸魔();
		}
		if (this._attachState.getSpecialStat() > 0) {
			final int itemId = this.getItemId();
			if (CustomSpecialStatTable.get().getSpecialDatas().containsKey(itemId)) {
				ret += CustomSpecialStatTable.get().getSpecialDatas().get(itemId).get吸魔();
			} else {
				// TODO 裝備/武器/飾品
			}
		}
		return ret;
	}

	/**
	 * 取得附魔命中
	 * @return
	 */
	public final int getAttachHit() {
		int ret = 0;
		if (this._timerRefState.getAttachStat() != null) {
			ret += this._timerRefState.getAttachStat().get命中();
		}
		if (this._attachState.getSpecialStat() > 0) {
			final int itemId = this.getItemId();
			if (CustomSpecialStatTable.get().getSpecialDatas().containsKey(itemId)) {
				ret += CustomSpecialStatTable.get().getSpecialDatas().get(itemId).get命中();
			} else {
				// TODO 裝備/武器/飾品
			}
		}
		return ret;
	}

	/**
	 * 取得附魔額外攻擊
	 * @return
	 */
	public final int getAttachOtherDamage() {
		int ret = 0;
		if (this._timerRefState.getAttachStat() != null) {
			ret += this._timerRefState.getAttachStat().get額外攻擊();
		}
		if (this._attachState.getSpecialStat() > 0) {
			final int itemId = this.getItemId();
			if (CustomSpecialStatTable.get().getSpecialDatas().containsKey(itemId)) {
				ret += CustomSpecialStatTable.get().getSpecialDatas().get(itemId).get額外攻擊();
			} else {
				// TODO 裝備/武器/飾品
			}
		}
		return ret;
	}

	/**
	 * 取得附魔PVP增傷
	 * @return
	 */
	public final int getAttachPVPDamage() {
		int ret = 0;
		if (this._timerRefState.getAttachStat() != null) {
			ret += this._timerRefState.getAttachStat().getPVP增傷();
		}
		if (this._attachState.getSpecialStat() > 0) {
			final int itemId = this.getItemId();
			if (CustomSpecialStatTable.get().getSpecialDatas().containsKey(itemId)) {
				ret += CustomSpecialStatTable.get().getSpecialDatas().get(itemId).getPVP增傷();
			} else {
				// TODO 裝備/武器/飾品
			}
		}
		return ret;
	}
	/**
	 * 取得附魔防禦
	 * @return
	 */
	public final int getAttachAc() {
		int ret = 0;
		if (this._timerRefState.getAttachStat() != null) {
			ret += this._timerRefState.getAttachStat().get防禦();
		}
		if (this._attachState.getSpecialStat() > 0) {
			final int itemId = this.getItemId();
			if (CustomSpecialStatTable.get().getSpecialDatas().containsKey(itemId)) {
				ret += CustomSpecialStatTable.get().getSpecialDatas().get(itemId).get防禦();
			} else {
				// TODO 裝備/武器/飾品
			}
		}
		return ret;
	}
	/**
	 * 取得附魔血量
	 * @return
	 */
	public final int getAttachHp() {
		int ret = 0;
		if (this._timerRefState.getAttachStat() != null) {
			ret += this._timerRefState.getAttachStat().get血量();
		}
		if (this._attachState.getSpecialStat() > 0) {
			final int itemId = this.getItemId();
			if (CustomSpecialStatTable.get().getSpecialDatas().containsKey(itemId)) {
				ret += CustomSpecialStatTable.get().getSpecialDatas().get(itemId).get血量();
			} else {
				// TODO 裝備/武器/飾品
			}
		}
		return ret;
	}

	/**
	 * 取得附魔魔力
	 * @return
	 */
	public final int getAttachMp() {
		int ret = 0;
		if (this._timerRefState.getAttachStat() != null) {
			ret += this._timerRefState.getAttachStat().get魔力();
		}
		if (this._attachState.getSpecialStat() > 0) {
			final int itemId = this.getItemId();
			if (CustomSpecialStatTable.get().getSpecialDatas().containsKey(itemId)) {
				ret += CustomSpecialStatTable.get().getSpecialDatas().get(itemId).get魔力();
			} else {
				// TODO 裝備/武器/飾品
			}
		}
		return ret;
	}

	/**
	 * 取得附魔回血
	 * @return
	 */
	public final int getAttachHpR() {
		int ret = 0;
		if (this._timerRefState.getAttachStat() != null) {
			ret += this._timerRefState.getAttachStat().get回血();
		}
		if (this._attachState.getSpecialStat() > 0) {
			final int itemId = this.getItemId();
			if (CustomSpecialStatTable.get().getSpecialDatas().containsKey(itemId)) {
				ret += CustomSpecialStatTable.get().getSpecialDatas().get(itemId).get回血();
			} else {
				// TODO 裝備/武器/飾品
			}
		}
		return ret;
	}

	/**
	 * 取得附魔回魔
	 * @return
	 */
	public final int getAttachMpR() {
		int ret = 0;
		if (this._timerRefState.getAttachStat() != null) {
			ret += this._timerRefState.getAttachStat().get回魔();
		}
		if (this._attachState.getSpecialStat() > 0) {
			final int itemId = this.getItemId();
			if (CustomSpecialStatTable.get().getSpecialDatas().containsKey(itemId)) {
				ret += CustomSpecialStatTable.get().getSpecialDatas().get(itemId).get回魔();
			} else {
				// TODO 裝備/武器/飾品
			}
		}
		return ret;
	}
	public final int getAttachExpAdd() {
		int ret = 0;
		if (this._timerRefState.getAttachStat() != null) {
			ret += this._timerRefState.getAttachStat().get經驗();
		}
		return ret;
	}

	/**
	 * 取得附魔抗魔
	 * @return
	 */
	public final int getAttachMr() {
		int ret = 0;
		if (this._timerRefState.getAttachStat() != null) {
			ret += this._timerRefState.getAttachStat().get抗魔();
		}
		if (this._attachState.getSpecialStat() > 0) {
			final int itemId = this.getItemId();
			if (CustomSpecialStatTable.get().getSpecialDatas().containsKey(itemId)) {
				ret += CustomSpecialStatTable.get().getSpecialDatas().get(itemId).get抗魔();
			} else {
				// TODO 裝備/武器/飾品
			}
		}
		return ret;
	}
	/**
	 * 取得附魔物理減傷
	 * @return
	 */
	public final int getAttachReductionDamage() {
		int ret = 0;
		if (this._timerRefState.getAttachStat() != null) {
			ret += this._timerRefState.getAttachStat().get物理減傷();
		}
		if (this._attachState.getSpecialStat() > 0) {
			final int itemId = this.getItemId();
			if (CustomSpecialStatTable.get().getSpecialDatas().containsKey(itemId)) {
				ret += CustomSpecialStatTable.get().getSpecialDatas().get(itemId).get物理減傷();
			} else {
				// TODO 裝備/武器/飾品
			}
		}
		return ret;
	}
	/* 旅館資料 */
	// 物品旅館零件（實體拆解第一百二十輪抽出）；舊方法轉呼叫，外部介面不變。
	private final ItemInnState _innState = new ItemInnState();

	public int getKeyId() {
		return this._innState.getKeyId();
	}

	public void setKeyId(int i) {
		this._innState.setKeyId(i);
	}

	public int getInnNpcId() {
		return this._innState.getInnNpcId();
	}

	public void setInnNpcId(int i) {
		this._innState.setInnNpcId(i);
	}

	public boolean checkRoomOrHall() {
		return this._innState.isHall();
	}

	public void setHall(boolean i) {
		this._innState.setHall(i);
	}

	public Timestamp getDueTime() {
		return this._innState.getDueTime();
	}

	public void setDueTime(Timestamp i) {
		this._innState.setDueTime(i);
	}
}

