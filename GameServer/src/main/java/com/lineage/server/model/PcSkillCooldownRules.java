package com.lineage.server.model;

/**
 * 技能冷卻判定純邏輯零件（實體拆解第五輪）。
 * 原判定散在 C_UseSkill（延遲中擋技能）、L1SkillUse.setDelay
 * （reuseDelay>0 才啟動延遲）、L1PcInstance（隱身延遲計數）、
 * skillHardDelay（動作停滯 400ms）；逐字搬移，行為不變，
 * 狀態與排程仍由原呼叫端處理。
 */
public final class PcSkillCooldownRules {

	/** 技能動作停滯毫秒（原 skillHardDelay.time）。 */
	public static final int HARD_DELAY_MILLIS = 400;

	/** 隱身延遲毫秒（原 L1PcInstance.DELAY_INVIS）。 */
	public static final long INVIS_DELAY_MILLIS = 3000L;

	private PcSkillCooldownRules() {
	}

	/** 技能延遲狀態中是否擋下本次施法（原 C_UseSkill 判定）。 */
	public static boolean blocksSkillUse(final boolean skillDelay) {
		return skillDelay;
	}

	/** 是否啟動技能再使用延遲（原 L1SkillUse.setDelay 判定）。 */
	public static boolean shouldStartReuseDelay(final int reuseDelay) {
		return reuseDelay > 0;
	}

	/** 隱身延遲是否生效中（原 L1PcInstance.isInvisDelay 判定）。 */
	public static boolean invisDelayActive(final int invisDelayCounter) {
		return invisDelayCounter > 0;
	}
}
