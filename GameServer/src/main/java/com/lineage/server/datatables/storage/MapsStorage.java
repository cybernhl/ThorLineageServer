package com.lineage.server.datatables.storage;

import java.util.Map;
import com.lineage.server.templates.MapData;
/**
 * MapsTable 的資料存取介面（實體拆解第二百三十四輪，
 * singleton 介面小步）：MapsTable 實作之，get()
 * 入口與回傳型別不變；實例方法與既有公開方法
 * 簽名逐字一致。
 */
public interface MapsStorage {

	void load();
	Map<Integer, MapData> getMaps();
	String getMapName(final int mapId);
	int getStartX(final int mapId);
	int getEndX(final int mapId);
	int getStartY(final int mapId);
	int getEndY(final int mapId);
	double getMonsterAmount(final int mapId);
	double getDropRate(final int mapId);
	boolean isUnderwater(final int mapId);
	boolean isMarkable(final int mapId);
	boolean isTeleportable(final int mapId);
	boolean isEscapable(final int mapId);
	boolean isUseResurrection(final int mapId);
	boolean isUsePainwand(final int mapId);
	boolean isEnabledDeathPenalty(final int mapId);
	boolean isTakePets(final int mapId);
	boolean isRecallPets(final int mapId);
	boolean isUsableItem(final int mapId);
	boolean isUsableSkill(final int mapId);
	boolean isBot(final int mapId);
	boolean isBotItem(final int mapId);
	MapData getTemplate(int mapids);
}
