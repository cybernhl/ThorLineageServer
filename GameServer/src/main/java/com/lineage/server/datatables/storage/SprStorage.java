package com.lineage.server.datatables.storage;

/**
 * SprTable 的資料存取介面（實體拆解第二百三十八輪，
 * singleton 介面小步）：SprTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface SprStorage {

	void load();
	int getAttackSpeed(final int sprid, final int actid);
	int getMoveSpeed(final int sprid, final int actid);
	int getDirSpellSpeed(final int sprid);
	int getNodirSpellSpeed(final int sprid);
	int getDirSpellSpeed30(final int sprid);
	int getDmg(final int sprid);
	long spr_move_speed(final int tempCharGfx);
	long spr_attack_speed(final int tempCharGfx);
	long spr_skill_speed(final int tempCharGfx);
}
