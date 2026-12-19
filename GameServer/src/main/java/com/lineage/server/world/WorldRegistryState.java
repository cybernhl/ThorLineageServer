package com.lineage.server.world;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

import com.lineage.server.model.L1Object;
import com.lineage.server.model.Instance.L1PcInstance;

/**
 * 世界集合登錄零件（實體拆解第九十九輪自 World 抽出）。
 * 欄位原樣搬移：_allPlayers/_allObjects/_visibleObjects
 * 三個 map（本體不換，getter 回傳本體）與 _allValues/
 * _allPlayerValues 兩個 lazy 快取 Collection（首次呼叫
 * 以 Collections.unmodifiableCollection(values) 建立後
 * 固定回傳同一實例，逐字保留）。visibleObjects 依
 * 傳入 mapId 集合逐一建空 ConcurrentHashMap，MapsTable
 * 讀取留 World 建構子。singleton 與查詢邏輯不動，
 * 外部介面零改動；不進 DB。
 */
public final class WorldRegistryState {

	private final ConcurrentHashMap<String, L1PcInstance> _allPlayers;

	private final ConcurrentHashMap<Integer, L1Object> _allObjects;

	private final HashMap<Integer, ConcurrentHashMap<Integer, L1Object>> _visibleObjects;

	private Collection<L1Object> _allValues;

	private Collection<L1PcInstance> _allPlayerValues;

	public WorldRegistryState(final Iterable<Integer> mapIds) {
		this._allPlayers = new ConcurrentHashMap<String, L1PcInstance>();
		this._allObjects = new ConcurrentHashMap<Integer, L1Object>();
		this._visibleObjects = new HashMap<Integer, ConcurrentHashMap<Integer, L1Object>>();

		for (final Integer mapid : mapIds) {
			final ConcurrentHashMap<Integer, L1Object> map =
					new ConcurrentHashMap<Integer, L1Object>();
			this._visibleObjects.put(mapid, map);
		}
	}

	public ConcurrentHashMap<String, L1PcInstance> getAllPlayersMap() {
		return this._allPlayers;
	}

	public ConcurrentHashMap<Integer, L1Object> getAllObjectsMap() {
		return this._allObjects;
	}

	public HashMap<Integer, ConcurrentHashMap<Integer, L1Object>> getVisibleObjectsMap() {
		return this._visibleObjects;
	}

	public Collection<L1Object> getAllValues() {
		final Collection<L1Object> vs = this._allValues;
		return (vs != null) ? vs : (this._allValues = Collections.unmodifiableCollection(this._allObjects.values()));
	}

	public Collection<L1PcInstance> getAllPlayerValues() {
		final Collection<L1PcInstance> vs = this._allPlayerValues;
		return (vs != null) ? vs : (this._allPlayerValues = Collections.unmodifiableCollection(this._allPlayers.values()));
	}
}
