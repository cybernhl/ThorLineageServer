package com.lineage.server.clientpackets;

import static com.lineage.server.model.skill.L1SkillId.BLESSED_ARMOR;
import static com.lineage.server.model.skill.L1SkillId.ENCHANT_WEAPON;

import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.Instance.L1PetInstance;
import com.lineage.server.model.skill.L1SkillUse;
import com.lineage.server.serverpackets.S_PetList;
import com.lineage.server.serverpackets.S_ServerMessage;

/**
 * 強化專門家/寵物保管 handler（實體拆解第一百四十八
 * 輪自 C_NPCAction 主鏈抽出）：encw 武器強化（無武器
 * 送 79、背包找同武器施放）、enca 防具強化（裝備欄
 * 2,2）、depositnpc 收回全部寵物（collect/remove/
 * deleteMe 順序）、withdrawnpc 寵物清單逐字搬移。
 * 技能對照抽純函式 enchantSkillId。主鏈分派順序
 * 不變。Smoke 不覆蓋 NPC 對話。
 */
public final class NpcActionEnchantPet {

	private NpcActionEnchantPet() {
	}

	/** encw/enca 對應技能 id，未知回 0。 */
	public static int enchantSkillId(final String s) {
		if (s.equalsIgnoreCase("encw")) {
			return ENCHANT_WEAPON;
		} else if (s.equalsIgnoreCase("enca")) {
			return BLESSED_ARMOR;
		}
		return 0;
	}

	public static void encw(final L1PcInstance pc,
			final NpcActionContext ctx) {
		if (pc.getWeapon() == null) {
			pc.sendPackets(new S_ServerMessage(79));
		} else {
			for (final L1ItemInstance item : pc.getInventory()
					.getItems()) {
				if (pc.getWeapon().equals(item)) {
					final L1SkillUse l1skilluse = new L1SkillUse();
					l1skilluse.handleCommands(pc, enchantSkillId("encw"),
							item.getId(), 0, 0, 0,
							L1SkillUse.TYPE_SPELLSC);
					break;
				}
			}
		}
		ctx.htmlid = ""; // 消
	}

	public static void enca(final L1PcInstance pc,
			final NpcActionContext ctx) {
		final L1ItemInstance item = pc.getInventory().getItemEquipped(
				2, 2);
		if (item != null) {
			final L1SkillUse l1skilluse = new L1SkillUse();
			l1skilluse.handleCommands(pc, enchantSkillId("enca"), item.getId(),
					0, 0, 0, L1SkillUse.TYPE_SPELLSC);
		} else {
			pc.sendPackets(new S_ServerMessage(79));
		}
		ctx.htmlid = ""; // 消
	}

	public static void depositNpc(final L1PcInstance pc,
			final NpcActionContext ctx) {
		final Object[] petList = pc.getPetList().values().toArray();
		for (final Object petObject : petList) {
			if (petObject instanceof L1PetInstance) { // 
				final L1PetInstance pet = (L1PetInstance) petObject;
				pet.collect(true);
				pc.removePet(pet);
				// pc.getPetList().remove(pet.getId());
				pet.deleteMe();
			}
		}
		ctx.htmlid = ""; // 消
	}

	public static void withdrawNpc(final L1PcInstance pc,
			final int objid) {

	}
}
