package com.lineage;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.LineNumberReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.lineage.server.datatables.MapsTable;
import com.lineage.server.model.map.L1Map;
import com.lineage.server.model.map.L1V1Map;
import com.lineage.server.templates.MapData;

/**
 * 世界地圖設定檔案加載
 */
public class TextMapReader extends MapReader {

	private static final Log _log = LogFactory.getLog(TextMapReader.class);

	/** 存放設定檔的資料夾 */
	private static final String MAP_DIR = "./maps/";

	/**
	 * 指定地圖加載障礙數據
	 *
	 * @param mapId 地圖編號
	 * @param xSize X座標長度
	 * @param ySize Y座標長度
	 *            
	 * @return byte[][]
	 * 
	 * @return 障礙數據；檔案缺失時回傳 null（呼叫端彙總後一行 WARN，
	 *         並以全 0 空白數據代替，與舊行為一致）
	 */
	private byte[][] read(final int mapId, final int xSize, final int ySize) {
		final byte[][] map = new byte[xSize][ySize];
		try {
			final LineNumberReader in = new LineNumberReader(new BufferedReader(
					new FileReader(MAP_DIR + mapId + ".txt")));

			int y = 0;
			String line;
			while ((line = in.readLine()) != null) {
				if ((line.trim().length() == 0) || line.startsWith("#")) {
					continue; // 空行
				}

				int x = 0;
				final StringTokenizer tok = new StringTokenizer(line, ",");
				while (tok.hasMoreTokens()) {
					final byte tile = Byte.parseByte(tok.nextToken());

					try {
						map[x][y] = tile;

					} catch (final ArrayIndexOutOfBoundsException e) {
						// TXT檔案內文字長度以及行數少於要求讀取的長度
						_log.error("指定地圖加載障礙數據異常: " + mapId + " X:" + x + " Y:" + y, e);
					}

					x++;
				}
				y++;
			}
			in.close();

		} catch (final FileNotFoundException e) {
			// maps/<id>.txt 缺失是資料缺口而非程式錯誤（182 套端
			// maps 資料夾本就缺 14 張，見 docs/PROGRESS.md 階段 D）：
			// 不逐張噴 ERROR，由呼叫端彙總成一行 WARN。
			return null;
		} catch (final Exception e) {
			_log.error("指定地圖加載障礙數據異常: " + mapId, e);
		}
		return map;
	}

	/**
	 * 全部地圖資料生成
	 *
	 * @return Map<Integer, L1Map>
	 */
	@Override
	public Map<Integer, L1Map> read() {
		final Map<Integer, L1Map> maps = new HashMap<Integer, L1Map>();

		final Map<Integer, MapData> mapDatas = MapsTable.get().getMaps();
		final List<Integer> missingMaps = new ArrayList<Integer>();

		for (final Integer key : mapDatas.keySet()) {
			final MapData mapData = mapDatas.get(key);
			
			final int mapId = mapData.mapId;
			final int xSize = mapData.endX - mapData.startX + 1;
			final int ySize = mapData.endY - mapData.startY + 1;
			L1V1Map map = null;
			try {
				byte[][] tiles = this.read(mapId, xSize, ySize);
				if (tiles == null) {
					missingMaps.add(mapId);
					// 全 0 = 無可通行位元，該圖全域不可通行（舊行為不變）
					tiles = new byte[xSize][ySize];
				}
				map = new L1V1Map(
						(short) mapId,
						tiles,
						mapData.startX,
						mapData.startY, 
						mapData.isUnderwater, 
						mapData.markable, 
						mapData.teleportable,
						mapData.escapable,
						mapData.isUseResurrection,
						mapData.isUsePainwand,
						mapData.isEnabledDeathPenalty,
						mapData.isTakePets,
						mapData.isRecallPets,
						mapData.isUsableItem,
						mapData.isUsableSkill, 
						mapData.isBot, 
						mapData.isBotItem,
						mapData.isClan_Teleprot
						);
				
			} catch (final Exception e) {
				_log.error("地圖資料生成數據載入異常: " + mapId, e);
			}
			
			if (map != null) {
				maps.put(mapId, map);
			}
		}
		if (!missingMaps.isEmpty()) {
			java.util.Collections.sort(missingMaps);
			_log.warn("地圖障礙數據檔缺失 " + missingMaps.size() + " 張（maps/<id>.txt 不存在，"
					+ "以全域不可通行的空白數據代替）: " + missingMaps);
		}
		return maps;
	}
}
