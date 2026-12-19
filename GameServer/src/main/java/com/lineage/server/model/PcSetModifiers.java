package com.lineage.server.model;

import java.io.Serializable;

/**
 * 套裝/鄰近 modifier 狀態零件（實體拆解第十三輪自 L1PcInstance 抽出）。
 * 四個欄位原樣搬移：_magic_modifier_dmg 套裝增加魔法傷害、
 * _dmgDown 副助道具傷害減免、_evasion 迴避機率(1/1000)、
 * _expadd 經驗值增加比例（add 以 i/100 累加）。
 * 注意既有命名不一致原樣保留：set_dmgDown 是直接賦值，
 * set_evasion/set_expadd 名為 set、實為 += 累加（卸下傳負值），
 * 不擅自改名或統一語意。
 * 舊方法轉呼叫，外部讀寫者（CardSet/Effect_Magic_modifier_dmg/
 * Doll_Evasion/Doll_Exp/L1EquipmentSlot 寫、L1MagicMode/L1AttackMode/
 * CalcExp 讀）零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcSetModifiers implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _magic_modifier_dmg = 0;// 套裝增加魔法傷害

	public void add_magic_modifier_dmg(int add) {
		_magic_modifier_dmg += add;
	}

	public int get_magic_modifier_dmg() {
		return _magic_modifier_dmg;
	}

	private int _dmgDown = 0;// 副助道具傷害減免

	public void set_dmgDown(int dmgDown) {
		_dmgDown = dmgDown;
	}

	public int get_dmgDown() {
		return _dmgDown;
	}

	private int _evasion;// 迴避機率(1/1000)

	public void set_evasion(int int1) {
		_evasion += int1;
	}

	public int get_evasion() {
		return _evasion;
	}

	private double _expadd = 0.0D;// 經驗值增加

	public void set_expadd(int int1) {
		_expadd += (int1 / 100D);
	}

	public double getExpAdd() {
		return _expadd;
	}
}
