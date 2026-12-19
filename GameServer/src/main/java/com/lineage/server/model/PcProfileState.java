package com.lineage.server.model;

import java.io.Serializable;

/**
 * 人物檔案雜項狀態零件（實體拆解第三十一輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移（緊鄰 adven 組之後的連續欄位）：_elfAttr（精靈
 * 屬性）、_expRes（EXP復舊）、_partnerId（結婚相手）、
 * _onlineStatus（人物連線狀態）、_homeTownId（故鄉）、
 * _contribution（貢獻度）、_hellTime（地獄滯留時間）、
 * _banned（凍結）、_food（滿腹度），皆初始 0/false。
 * 怪癖原樣保留：set_food 只夾上限 225、不夾下限（負值照收）；
 * addContribution 為累加（synchronized 留 L1PcInstance 舊方法）；
 * 其餘原值存取無夾取。舊方法一對一同名轉呼叫，
 * 外部讀寫者零改動；存檔讀寫仍經舊方法；無同步（除上述）。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcProfileState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _elfAttr; // 精靈屬性

	public int getElfAttr() {
		return this._elfAttr;
	}

	public void setElfAttr(final int i) {
		this._elfAttr = i;
	}

	private int _expRes; // EXP復舊

	public int getExpRes() {
		return this._expRes;
	}

	public void setExpRes(final int i) {
		this._expRes = i;
	}

	private int _partnerId; // 結婚相手

	public int getPartnerId() {
		return this._partnerId;
	}

	public void setPartnerId(final int i) {
		this._partnerId = i;
	}

	private int _onlineStatus; // 人物連線狀態

	public int getOnlineStatus() {
		return _onlineStatus;
	}

	public void setOnlineStatus(final int i) {
		_onlineStatus = i;
	}

	private int _homeTownId; // 故鄉

	public int getHomeTownId() {
		return this._homeTownId;
	}

	public void setHomeTownId(final int i) {
		this._homeTownId = i;
	}

	private int _contribution; // 貢獻度

	public int getContribution() {
		return this._contribution;
	}

	public void setContribution(final int i) {
		this._contribution = i;
	}

	public void addContribution(final int contribution) {
		_contribution += contribution;
	}

	private int _hellTime;// 地獄滯留時間

	public int getHellTime() {
		return this._hellTime;
	}

	public void setHellTime(final int i) {
		this._hellTime = i;
	}

	private boolean _banned; // 凍結

	public boolean isBanned() {
		return this._banned;
	}

	public void setBanned(final boolean flag) {
		this._banned = flag;
	}

	private int _food; // 滿腹度

	public int get_food() {
		return _food;
	}

	public void set_food(int i) {
		if (i > 225) {
			i = 225;
		}
		_food = i;
	}
}
