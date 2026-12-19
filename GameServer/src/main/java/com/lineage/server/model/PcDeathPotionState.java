package com.lineage.server.model;

import java.io.Serializable;

/**
 * 死亡時間/藥水回復零件（實體拆解第五十一輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_delete_time（死亡時間）、_up_hp_potion
 * （藥水使用 HP 恢復增加，1/100），初始皆 0，原值存取無夾取
 * （百分比範圍不驗證）。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcDeathPotionState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _delete_time = 0;

	public void set_delete_time(final int time) {
		_delete_time = time;
	}

	public int get_delete_time() {
		return _delete_time;
	}

	private int _up_hp_potion = 0;

	public void set_up_hp_potion(final int up_hp_potion) {
		_up_hp_potion = up_hp_potion;
	}

	public int get_up_hp_potion() {
		return _up_hp_potion;
	}
}
