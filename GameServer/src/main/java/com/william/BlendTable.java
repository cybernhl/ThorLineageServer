package com.william;

import java.util.Map;

/**
 * 製造表 singleton 背後介面（實體拆解第一百九十一輪）：
 * L1BlendTable 實作之，getInstance() 入口與回傳型別
 * 不變（外部介面零改動）；參照端逐群改宣告為本介面
 * 型別，本輪先切 NpcActionCraftDispatch 兩處查找。
 * 四個方法與 L1BlendTable 既有公開方法簽名逐字一致。
 */
public interface BlendTable {

	/** 載入製造表（啟動時呼叫）。 */
	void loadBlendTable();

	/** 以 craftkey 查製造模板，查無回 null。 */
	L1Blend getTemplate(String craftkey);

	/** 製造清單（npcid 字串 → 清單字串）。 */
	Map<String, String> get_craftlist();

	/** 該 npc 是否有製造清單。 */
	boolean containsKey(int npcId);
}
