package com.lineage.server.model;

import java.io.Serializable;

/**
 * 頂部旗標組零件（實體拆解第四十二輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_isKill、charSelect（無 setter、恆 false 的
 * 不對稱保留，只留 isCharSelect）、moveErrorCount、moveStatus、
 * useSkillPacketTick、shopObjectId（初始 -1）、isFV、dropPartyMsg、
 * superFlyRing。checkUseSkillPacketTick 逐字搬移間隔判定
 * （< 150ms 回 false 且不更新、通過才更新），now 由呼叫端傳入；
 * toggleDropPartyMsg 回傳切換後值，封包留呼叫端。
 * 舊方法一對一同名轉呼叫（isSuprtFlyRing 拼字原樣保留），
 * 外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcTopFlagState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean _isKill = false;

	public boolean is_isKill() {
		return _isKill;
	}

	public void set_isKill(final boolean isKill) {
		this._isKill = isKill;
	}

	private boolean charSelect;

	public boolean isCharSelect() {
		return charSelect;
	}

	private int moveErrorCount;

	public int getMoveErrorCount() {
		return moveErrorCount;
	}

	public void setMoveErrorCount(final int moveErrorCount) {
		this.moveErrorCount = moveErrorCount;
	}

	private boolean moveStatus;

	public boolean isMoveStatus() {
		return moveStatus;
	}

	public void setMoveStatus(final boolean moveStatus) {
		this.moveStatus = moveStatus;
	}

	private long useSkillPacketTick = 0;

	/** 距上次技能封包 < 150ms 回 false 且不更新；通過才更新並回 true。 */
	public boolean checkUseSkillPacketTick(final long now) {
		if ((now - useSkillPacketTick) < 150) {
			return false;
		}
		useSkillPacketTick = now;
		return true;
	}

	private int shopObjectId = -1;

	public void setShopObjectId(final int id) {
		this.shopObjectId = id;
	}

	public int getShopObjectId() {
		return this.shopObjectId;
	}

	private boolean isFV = false;

	public void setFV(final boolean set) {
		this.isFV = set;
	}

	public boolean isFV() {
		return this.isFV;
	}

	private boolean dropPartyMsg = false;

	/** 切換組隊掉落訊息旗標，回傳切換後值；封包留呼叫端。 */
	public boolean toggleDropPartyMsg() {
		this.dropPartyMsg = !this.dropPartyMsg;
		return this.dropPartyMsg;
	}

	public boolean isDropPartyMsg() {
		return this.dropPartyMsg;
	}

	private boolean superFlyRing = false;

	public boolean isSuprtFlyRing() {
		return superFlyRing;
	}

	public void setSuperFlyRing(final boolean set) {
		this.superFlyRing = set;
	}
}
