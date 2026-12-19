package com.lineage.server.model;

import java.io.Serializable;

/**
 * PK/血盟/性別狀態零件（實體拆解第三十五輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_PKcount、_PkCountForElf（精靈用 PK 計數）、
 * _clanid（血盟ID）、clanname（血盟名稱，初始 null）、
 * _clanRank（血盟階級）、_sex（性別 byte，set_sex 以 (byte) 截斷），
 * 原值存取無夾取；getClan() 查 WorldClan 與 PK 判定留呼叫端。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcPkClanState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _PKcount;

	public int get_PKcount() {
		return this._PKcount;
	}

	public void set_PKcount(final int i) {
		this._PKcount = i;
	}

	private int _PkCountForElf;

	public int getPkCountForElf() {
		return this._PkCountForElf;
	}

	public void setPkCountForElf(final int i) {
		this._PkCountForElf = i;
	}

	private int _clanid;

	public int getClanid() {
		return this._clanid;
	}

	public void setClanid(final int i) {
		this._clanid = i;
	}

	private String clanname;

	public String getClanname() {
		return this.clanname;
	}

	public void setClanname(final String s) {
		this.clanname = s;
	}

	private int _clanRank;

	public int getClanRank() {
		return this._clanRank;
	}

	public void setClanRank(final int i) {
		this._clanRank = i;
	}

	private byte _sex;

	public byte get_sex() {
		return this._sex;
	}

	public void set_sex(final int i) {
		this._sex = (byte) i;
	}
}
