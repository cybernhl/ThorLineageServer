package com.lineage.server.model;

import java.io.Serializable;

import com.lineage.server.templates.L1Item;

/**
 * 物品模板參照零件（實體拆解第一百三十七輪自
 * L1ItemInstance 抽出）：模板參照 _item，初始 null、
 * 參照原值不複製。setItem 連動 coreState itemId 與
 * 未設模板直接解參照 NPE 的行為留呼叫端。每物品
 * 一份，外部介面零改動。
 */
public final class ItemTemplateRefState implements Serializable {

	private static final long serialVersionUID = 1L;

	private L1Item _item;

	public L1Item getItem() {
		return this._item;
	}

	public void setItem(final L1Item item) {
		this._item = item;
	}
}
