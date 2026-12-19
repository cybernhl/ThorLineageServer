package com.lineage.server.model;

import java.io.Serializable;

/**
 * 隊伍參照零件（實體拆解第六十八輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_party、_chatParty，皆初始 null、參照原值
 * 存取不複製；isInChatParty 判定留呼叫端（getChatParty()!=null）。
 * 兩型別未 implements Serializable 與原欄位相同，原樣保留
 * 不加 transient。舊方法一對一同名轉呼叫，外部介面零改動；
 * 不進 DB、無同步。implements Serializable 以不破壞序列化鏈。
 */
public final class PcPartyRefState implements Serializable {

	private static final long serialVersionUID = 1L;

	private L1Party _party;

	private L1ChatParty _chatParty;

	public L1Party getParty() {
		return this._party;
	}

	public void setParty(final L1Party p) {
		this._party = p;
	}

	public L1ChatParty getChatParty() {
		return this._chatParty;
	}

	public void setChatParty(final L1ChatParty cp) {
		this._chatParty = cp;
	}
}
