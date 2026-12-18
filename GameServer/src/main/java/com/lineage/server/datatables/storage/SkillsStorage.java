package com.lineage.server.datatables.storage;

import com.lineage.server.templates.L1Skills;
import com.lineage.server.datatables.*;

/**
 * SkillsTable 的資料存取介面（B3-3 補介面，行為與實作不變）。
 */
public interface SkillsStorage {
	String getSkillItemName(final int skillId);
	void load();
	void spellMastery(int playerobjid, int skillid, String skillname, int active, int time);
	boolean spellCheck(int playerobjid, int skillid);
	L1Skills getTemplate(final int i);
}
