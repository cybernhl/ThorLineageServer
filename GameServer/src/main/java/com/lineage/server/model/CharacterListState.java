package com.lineage.server.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import com.lineage.server.model.Instance.L1DollInstance;
import com.lineage.server.model.Instance.L1FollowerInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.skill.L1SkillTimer;

/**
 * 角色清單零件（實體拆解第八十四輪自 L1Character 抽出）。
 * 欄位原樣搬移：_petlist/_skillEffect/_itemdelay/
 * _followerlist/_dolls 五個 HashMap（初始皆空、final 本體
 * 不換）。getter 回傳清單本體（呼叫端 put/remove/clear/
 * values 迭代路徑不變，含 _skillEffect 可存 null timer 的
 * 既有寫法）；寵物選單封包、技能計時器建立/終止等副作用
 * 留呼叫端。每 Character 一份。舊方法一對一轉呼叫，
 * 外部介面零改動；不進 DB。implements Serializable 以
 * 不破壞序列化鏈。_knownObjects/_knownPlayer 留待後續輪。
 */
public final class CharacterListState implements Serializable {

	private static final long serialVersionUID = 1L;

	private final Map<Integer, L1NpcInstance> _petlist = new HashMap<Integer, L1NpcInstance>();

	private final HashMap<Integer, L1SkillTimer> _skillEffect = new HashMap<Integer, L1SkillTimer>();

	private final Map<Integer, L1ItemDelay.ItemDelayTimer> _itemdelay = new HashMap<Integer, L1ItemDelay.ItemDelayTimer>();

	private final Map<Integer, L1FollowerInstance> _followerlist = new HashMap<Integer, L1FollowerInstance>();

	private final Map<Integer, L1DollInstance> _dolls = new HashMap<Integer, L1DollInstance>();

	public Map<Integer, L1NpcInstance> getPetList() {
		return this._petlist;
	}

	public HashMap<Integer, L1SkillTimer> getSkillEffects() {
		return this._skillEffect;
	}

	public Map<Integer, L1ItemDelay.ItemDelayTimer> getItemDelay() {
		return this._itemdelay;
	}

	public Map<Integer, L1FollowerInstance> getFollowerList() {
		return this._followerlist;
	}

	public Map<Integer, L1DollInstance> getDolls() {
		return this._dolls;
	}
}
