package com.lineage.server.model;

import java.io.Serializable;

/**
 * 封包接收速度紀錄零件（實體拆解第二十六輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_spr_move_time（移動）、_spr_attack_time（攻擊）、
 * _spr_skill_time（技能），皆 long 初始 0、原值存取無夾取；
 * 速度判定（與 SprTable 比較）留呼叫端（C_MoveChar/C_UseSkill
 * 現為註解死碼），零件只存時間戳。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcSprTimeState implements Serializable {

	private static final long serialVersionUID = 1L;

	private long _spr_move_time = 0;// 移動

	public void set_spr_move_time(final long spr_time) {
		_spr_move_time = spr_time;
	}

	public long get_spr_move_time() {
		return this._spr_move_time;
	}

	private long _spr_attack_time = 0;// 攻擊

	public void set_spr_attack_time(final long spr_time) {
		_spr_attack_time = spr_time;
	}

	public long get_spr_attack_time() {
		return this._spr_attack_time;
	}

	private long _spr_skill_time = 0;// 技能

	public void set_spr_skill_time(final long spr_time) {
		_spr_skill_time = spr_time;
	}

	public long get_spr_skill_time() {
		return this._spr_skill_time;
	}
}
