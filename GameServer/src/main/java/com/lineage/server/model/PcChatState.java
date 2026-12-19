package com.lineage.server.model;

import java.io.Serializable;

/**
 * 聊天頻道接收與洗畫面檢查狀態零件（實體拆解第二十一輪
 * 自 L1PcInstance 抽出）。欄位原樣搬移：_isCanWhisper、
 * _isShowTradeChat、_isShowWorldChat（初始皆 true，接收），
 * _chatCount（byte）、_oldChatTimeInMillis。
 * checkChatInterval 判定逐字搬為 checkInterval(now)，
 * 回傳 true 表示本次應套用禁言（原 setSkillEffect/封包副作用
 * 留 L1PcInstance）。判定怪癖原樣保留：間隔 >2000ms 時只重置
 * 計數與時間、本次不計數；觸發禁言後計數歸 0 再 ++ 成 1、
 * 時間歸 0，下一次呼叫因間隔巨大走重置路徑。
 * 舊方法轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcChatState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean _isCanWhisper = true;// 全秘密語(收聽)

	public boolean isCanWhisper() {
		return this._isCanWhisper;
	}

	public void setCanWhisper(final boolean flag) {
		this._isCanWhisper = flag;
	}

	private boolean _isShowTradeChat = true;// 買賣頻道(收聽)

	public boolean isShowTradeChat() {
		return this._isShowTradeChat;
	}

	public void setShowTradeChat(final boolean flag) {
		this._isShowTradeChat = flag;
	}

	private boolean _isShowWorldChat = true;// 全體聊天(收聽)

	public boolean isShowWorldChat() {
		return this._isShowWorldChat;
	}

	public void setShowWorldChat(final boolean flag) {
		this._isShowWorldChat = flag;
	}

	private byte _chatCount = 0;// 對話檢查次數

	private long _oldChatTimeInMillis = 0L;// 對話檢查毫秒差

	/**
	 * 對話檢查(洗畫面)判定（原 checkChatInterval 逐字，
	 * now 由呼叫端傳入）。回傳 true 時呼叫端套用禁言效果與封包。
	 */
	public boolean checkInterval(final long nowChatTimeInMillis) {
		if (this._chatCount == 0) {
			this._chatCount++;
			this._oldChatTimeInMillis = nowChatTimeInMillis;
			return false;
		}

		final long chatInterval = nowChatTimeInMillis - this._oldChatTimeInMillis;
		// 時間差異2秒以上
		if (chatInterval > 2000) {
			this._chatCount = 0;
			this._oldChatTimeInMillis = 0;
			return false;

		} else {
			boolean prohibit = false;
			if (this._chatCount >= 3) {
				prohibit = true;
				this._chatCount = 0;
				this._oldChatTimeInMillis = 0;
			}
			this._chatCount++;
			return prohibit;
		}
	}
}
