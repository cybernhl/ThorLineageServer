package com.lineage.server.model;

import java.io.Serializable;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.lineage.server.model.Instance.L1PcInstance;

/**
 * 角色認識物件零件（實體拆解第九十二輪自 L1Character 抽出）。
 * 欄位原樣搬移：_knownObjects/_knownPlayer 兩個
 * CopyOnWriteArrayList（初始皆空、final 本體不換）。
 * addKnownObject 重複加入 no-op、PC 同步進 _knownPlayer、
 * removeKnownObject 對 PC 同步移除、removeAllKnownObjects
 * 兩清單 clear，判定逐字保留；getter 回傳清單本體（呼叫端
 * 直接迭代/增刪路徑不變，含可存 null 的既有寫法）。
 * 每 Character 一份。舊方法一對一轉呼叫，外部介面零改動；
 * 不進 DB。implements Serializable 以不破壞序列化鏈。
 */
public final class CharacterKnownState implements Serializable {

	private static final long serialVersionUID = 1L;

	private final List<L1Object> _knownObjects = new CopyOnWriteArrayList<L1Object>();

	private final List<L1PcInstance> _knownPlayer = new CopyOnWriteArrayList<L1PcInstance>();

	public boolean knownsObject(final L1Object obj) {
		return this._knownObjects.contains(obj);
	}

	public List<L1Object> getKnownObjects() {
		return this._knownObjects;
	}

	public List<L1PcInstance> getKnownPlayers() {
		return this._knownPlayer;
	}

	public void addKnownObject(final L1Object obj) {
		if (!this._knownObjects.contains(obj)) {
			this._knownObjects.add(obj);
			if (obj instanceof L1PcInstance) {
				this._knownPlayer.add((L1PcInstance) obj);
			}
		}
	}

	public void removeKnownObject(final L1Object obj) {
		this._knownObjects.remove(obj);
		if (obj instanceof L1PcInstance) {
			this._knownPlayer.remove(obj);
		}
	}

	public void removeAllKnownObjects() {
		this._knownObjects.clear();
		this._knownPlayer.clear();
	}
}
