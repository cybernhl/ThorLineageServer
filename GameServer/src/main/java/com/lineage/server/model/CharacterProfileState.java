package com.lineage.server.model;

import java.io.Serializable;

/**
 * 角色基本資料零件（實體拆解第一百零四輪自 L1Character 抽出）。
 * 欄位原樣搬移：_exp/_name/_level/_title/_karma（初始
 * 0/null/1/null/0；level 初始 1 原在 L1Character 建構子，
 * 移入零件預設值，建構子賦值移除；原值存取無夾取，
 * name/title null 照存）。每 Character 一份，舊方法轉呼叫，
 * 外部介面零改動；不進 DB。implements Serializable
 * 以不破壞序列化鏈。
 */
public final class CharacterProfileState implements Serializable {

	private static final long serialVersionUID = 1L;

	private long _exp;

	private String _name;

	private int _level = 1;

	private String _title;

	private int _karma;

	public long getExp() {
		return this._exp;
	}

	public void setExp(final long exp) {
		this._exp = exp;
	}

	public String getName() {
		return this._name;
	}

	public void setName(final String s) {
		this._name = s;
	}

	public int getLevel() {
		return this._level;
	}

	public void setLevel(final int level) {
		this._level = level;
	}

	public String getTitle() {
		return this._title;
	}

	public void setTitle(final String s) {
		this._title = s;
	}

	public int getKarma() {
		return this._karma;
	}

	public void setKarma(final int karma) {
		this._karma = karma;
	}
}
