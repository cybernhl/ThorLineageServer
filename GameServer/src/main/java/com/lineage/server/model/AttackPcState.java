package com.lineage.server.model;

/**
 * PC 攻擊狀態零件（實體拆解第九十輪自 L1AttackPc 抽出；
 * 本輪先掃描：L1AttackPc 2,037 行自有私有欄位僅此三個，
 * 其餘狀態皆 L1AttackMode 的 protected 欄位（子類別介面，
 * 跳過不抽，留參照端/繼承鏈階段）、其餘為計算行為）。
 * 欄位原樣搬移：weaponTotalDamage/hit_rnd/_attackType
 * （初始 0/0/0x00）。既有怪癖逐字保留、不修正：
 * weaponTotalDamage 欄位從未被存取（同名參數/區域變數
 * 遮蔽）、hit_rnd 賦值行被註解故恆 0（夾 0..95 的
 * clampHitRnd 原樣）、_attackType 從未賦值恆 0x00 傳入
 * S_AttackPacketPc。每 L1AttackPc 一份。外部介面零改動；
 * 不進 DB。
 */
public final class AttackPcState {

	private int weaponTotalDamage;

	private int hit_rnd;

	private byte _attackType = 0x00;

	public int getWeaponTotalDamage() {
		return this.weaponTotalDamage;
	}

	public void setWeaponTotalDamage(final int weaponTotalDamage) {
		this.weaponTotalDamage = weaponTotalDamage;
	}

	public int getHitRnd() {
		return this.hit_rnd;
	}

	public void setHitRnd(final int hit_rnd) {
		this.hit_rnd = hit_rnd;
	}

	public void clampHitRnd() {
		if (this.hit_rnd >= 95) {
			this.hit_rnd = 95;

		} else if (this.hit_rnd <= 0) {
			this.hit_rnd = 0;
		}
	}

	public byte getAttackType() {
		return this._attackType;
	}

	public void setAttackType(final byte attackType) {
		this._attackType = attackType;
	}
}
