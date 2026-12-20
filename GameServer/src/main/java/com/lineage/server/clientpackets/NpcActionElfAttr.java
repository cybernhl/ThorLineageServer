package com.lineage.server.clientpackets;

import static com.lineage.server.model.skill.L1SkillId.ELEMENTAL_PROTECTION;

import com.lineage.server.datatables.SkillsTable;
import com.lineage.server.datatables.lock.CharSkillReading;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.serverpackets.S_DelSkill;
import com.lineage.server.serverpackets.S_PacketBox;
import com.lineage.server.serverpackets.S_ServerMessage;
import com.lineage.server.templates.L1Skills;

/**
 * 精靈屬性 handler（實體拆解第一百五十二輪自 C_NPCAction
 * 主鏈抽出）：fire/water/air/earth 設定屬性與 init 移除
 * 精靈力逐字搬移。ElfAttr:0.無屬性,1.地,2.火,4.水,8.風；
 * MSG_ELF 訊息編號 fire=1/water=2/air=3/earth=4（air/earth
 * 註解文字與屬性對調的既有怪癖不修正）。原建構子 return
 * （已有屬性再選、無屬性 init）改回傳 true 由主鏈 return；
 * 非精靈無動作、htmlid 不動。主鏈分派順序不變。
 * Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionElfAttr {

	private NpcActionElfAttr() {
	}

	/** 選項對應 ElfAttr 值，未知回 0。 */
	public static int attrFor(final String s) {
		if (s.equalsIgnoreCase("fire")) {
			return 2;
		} else if (s.equalsIgnoreCase("water")) {
			return 4;
		} else if (s.equalsIgnoreCase("air")) {
			return 8;
		} else if (s.equalsIgnoreCase("earth")) {
			return 1;
		}
		return 0;
	}

	/** 選項對應 MSG_ELF 訊息編號，未知回 0。 */
	public static int msgFor(final String s) {
		if (s.equalsIgnoreCase("fire")) {
			return 1;
		} else if (s.equalsIgnoreCase("water")) {
			return 2;
		} else if (s.equalsIgnoreCase("air")) {
			return 3;
		} else if (s.equalsIgnoreCase("earth")) {
			return 4;
		}
		return 0;
	}

	/** 回 true 表示原建構子提前 return（跳過 html 收尾）。 */
	public static boolean setAttr(final L1PcInstance pc, final String s,			final NpcActionContext ctx) throws Exception {
		if (pc.isElf()) {
			if (pc.getElfAttr() != 0) {
				return true;
			}
			pc.setElfAttr(attrFor(s));
			pc.save(); // 資料存檔
			pc.sendPackets(new S_PacketBox(S_PacketBox.MSG_ELF, msgFor(s)));
			ctx.htmlid = ""; // ウィンドウを消す
		}
		return false;
	}

	/** 回 true 表示原建構子提前 return（跳過 html 收尾）。 */
	public static boolean init(final L1PcInstance pc,
			final NpcActionContext ctx) throws Exception {
		if (pc.isElf()) {
			if (pc.getElfAttr() == 0) {
				return true;
			}
			for (int cnt = 129; cnt <= 168; cnt++) {// 全エルフ魔法をチェック
				final L1Skills l1skills1 = SkillsTable.get()
						.getTemplate(cnt);
				final int skill_attr = l1skills1.getAttr();
				if (skill_attr != 0) {// 無属性魔法以外のエルフ魔法をDBから削除する
					CharSkillReading.get().spellLost(pc.getId(),
							l1skills1.getSkillId());
				}
			}
			// エレメンタルプロテクションによって上昇している属性防御をリセット
			if (pc.hasSkillEffect(ELEMENTAL_PROTECTION)) {
				pc.removeSkillEffect(ELEMENTAL_PROTECTION);
			}
			pc.sendPackets(new S_DelSkill(pc, 0, 0, 0, 0, 0, 0, 0, 0,
					0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 248, 252, 252, 255)); // 無属性魔法以外のエルフ魔法を魔法ウィンドウから削除する
			pc.setElfAttr(0);
			pc.save(); // 資料存檔
			pc.sendPackets(new S_ServerMessage(678));
			ctx.htmlid = ""; // ウィンドウを消す
		}
		return false;
	}
}
