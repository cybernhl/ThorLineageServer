package com.lineage.server.datatables.storage;

import com.lineage.server.model.L1WeaponSkill;

/**
 * WeaponSkillTable 的資料存取介面（實體拆解第二百二十輪，
 * singleton 介面小步）：WeaponSkillTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface WeaponSkillStorage {

	void load();

	L1WeaponSkill getTemplate(final int weaponId);
}
