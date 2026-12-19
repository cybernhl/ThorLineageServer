package com.lineage.server.model;

import java.io.Serializable;

/**
 * 物品保護/卡片/擁有者零件（實體拆解第七十七輪自
 * L1ItemInstance 抽出）。欄位原樣搬移：proctect/
 * _ProctectRom/_ProctectType（裝備保護卷軸，proctect 拼字
 * 原樣保留）、_card_use（0 未使用/1 使用中/2 到期，不驗
 * 範圍）、_itemOwnerId，皆原值存取無夾取。每 Item 一份。
 * 舊方法一對一同名轉呼叫，外部介面零改動；不進 DB。
 * implements Serializable 以不破壞序列化鏈。
 */
public final class ItemProtectState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean proctect = false;

	private int _ProctectRom = 0;

	private int _ProctectType = 0;

	private int _card_use = 0;

	private int _itemOwnerId = 0;

	public boolean getproctect() {
		return this.proctect;
	}

	public void setproctect(final boolean i) {
		this.proctect = i;
	}

	public int getProctectRom() {
		return this._ProctectRom;
	}

	public void setProctectRom(final int i) {
		this._ProctectRom = i;
	}

	public int getProctectType() {
		return this._ProctectType;
	}

	public void setProctectType(final int i) {
		this._ProctectType = i;
	}

	public int get_card_use() {
		return this._card_use;
	}

	public void set_card_use(final int card_use) {
		this._card_use = card_use;
	}

	public int getItemOwnerId() {
		return this._itemOwnerId;
	}

	public void setItemOwnerId(final int i) {
		this._itemOwnerId = i;
	}
}
