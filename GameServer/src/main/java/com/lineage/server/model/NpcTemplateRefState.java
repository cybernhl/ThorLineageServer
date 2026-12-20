package com.lineage.server.model;

import java.io.Serializable;

import com.lineage.server.templates.L1Npc;

/**
 * NPC 模板參照零件（實體拆解第一百一十六輪自
 * L1NpcInstance 抽出）。原 _npcTemplate 參照原值不
 * 複製、初始 null；setting_template 的數值初始化與
 * getNpcId 在 template 為 null 時 NPE 的原行為留
 * 呼叫端。每 NPC 一份，舊方法轉呼叫，外部介面零
 * 改動；implements Serializable 以不破壞序列化鏈。
 */
public final class NpcTemplateRefState implements Serializable {

	private static final long serialVersionUID = 1L;

	private L1Npc _npcTemplate;

	public L1Npc getNpcTemplate() {
		return this._npcTemplate;
	}

	public void setNpcTemplate(final L1Npc npcTemplate) {
		this._npcTemplate = npcTemplate;
	}
}
