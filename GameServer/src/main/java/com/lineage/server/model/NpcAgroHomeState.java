package com.lineage.server.model;

import java.io.Serializable;

/**
 * NPC 仇恨/回家點零件（實體拆解第九十八輪自 L1NpcInstance 抽出）。
 * 欄位原樣搬移：_nameId/_Agro/_Agrocoi/_Agrososc/_homeX/_homeY
 * （初始 null/false/false/false/0/0，原值存取無夾取；
 * home 0,0 表示未設回家點的判定留呼叫端）。每 Npc 一份。
 * 舊方法一對一轉呼叫，外部介面零改動；不進 DB。
 * implements Serializable 以不破壞序列化鏈。
 */
public final class NpcAgroHomeState implements Serializable {

	private static final long serialVersionUID = 1L;

	private String _nameId;

	private boolean _Agro;

	private boolean _Agrocoi;

	private boolean _Agrososc;

	private int _homeX;

	private int _homeY;

	public String getNameId() {
		return this._nameId;
	}

	public void setNameId(final String s) {
		this._nameId = s;
	}

	public boolean isAgro() {
		return this._Agro;
	}

	public void setAgro(final boolean flag) {
		this._Agro = flag;
	}

	public boolean isAgrocoi() {
		return this._Agrocoi;
	}

	public void setAgrocoi(final boolean flag) {
		this._Agrocoi = flag;
	}

	public boolean isAgrososc() {
		return this._Agrososc;
	}

	public void setAgrososc(final boolean flag) {
		this._Agrososc = flag;
	}

	public int getHomeX() {
		return this._homeX;
	}

	public void setHomeX(final int i) {
		this._homeX = i;
	}

	public int getHomeY() {
		return this._homeY;
	}

	public void setHomeY(final int i) {
		this._homeY = i;
	}
}
