package com.lineage.server.model;

import java.io.Serializable;

/**
 * 登入/大聲公零件（實體拆解第六十一輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：isLoginToServer（是否為進入遊戲世界狀態，
 * 初始 false）、_isBigChat（大聲公，初始 false），原值存取。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcLoginChatState implements Serializable {

	private static final long serialVersionUID = 1L;

	private boolean isLoginToServer;

	public boolean isLoginToServer() {
		return isLoginToServer;
	}

	public void setLoginToServer(boolean flag) {
		isLoginToServer = flag;
	}

	private boolean _isBigChat = false;

	public boolean isBigChat() {
		return _isBigChat;
	}

	public void setBigChat(boolean flag) {
		_isBigChat = flag;
	}
}
