package com.lineage.server.world;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.lineage.data.item_etcitem.CustomArmorAttachStat;
import com.lineage.server.datatables.CustomAttachStatTable;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.lineage.config.Config;
import com.lineage.server.datatables.MapsTable;
import com.lineage.server.model.L1GroundInventory;
import com.lineage.server.model.L1Location;
import com.lineage.server.model.L1Object;
import com.lineage.server.model.Instance.L1BowInstance;
import com.lineage.server.model.Instance.L1DollInstance;
import com.lineage.server.model.Instance.L1DwarfInstance;
import com.lineage.server.model.Instance.L1EffectInstance;
import com.lineage.server.model.Instance.L1ItemInstance;
import com.lineage.server.model.Instance.L1MerchantInstance;
import com.lineage.server.model.Instance.L1MonsterInstance;
import com.lineage.server.model.Instance.L1NpcInstance;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.Instance.L1PetInstance;
import com.lineage.server.model.Instance.L1SummonInstance;
import com.lineage.server.model.Instance.L1TrapInstance;
import com.lineage.server.model.map.L1Map;
import com.lineage.server.serverpackets.S_SystemMessage;
import com.lineage.server.serverpackets.ServerBasePacket;
import com.lineage.server.types.Point;

/**
 * 遊戲世界儲存中心
 * @author dexc
 *
 */
public class World {

	private static final Log _log = LogFactory.getLog(World.class);

	// 世界人物資料<pcName, Object>
	private final ConcurrentHashMap<String, L1PcInstance> _allPlayers;
	
	// 世界物件資料<Objid, Object>
	private final ConcurrentHashMap<Integer, L1Object> _allObjects;
	
	// 世界物件資料(區分地圖編號)<MapId, <Objid, Object>>
	private final HashMap<Integer, ConcurrentHashMap<Integer, L1Object>> _visibleObjects;

	private static World _instance;

	public World() {
		_allPlayers = new ConcurrentHashMap<String, L1PcInstance>(); // 世界人物資料
		_allObjects = new ConcurrentHashMap<Integer, L1Object>(); // 世界物件資料
		_visibleObjects = new HashMap<Integer, ConcurrentHashMap<Integer, L1Object>>(); // 世界物件資料(區分地圖編號)
		
		for (Integer mapid : MapsTable.get().getMaps().keySet()) {
			final ConcurrentHashMap<Integer, L1Object> map = 
				new ConcurrentHashMap<Integer, L1Object>();
			_visibleObjects.put(mapid, map);
		}

		_log.info("遊戲世界儲存中心建立完成!!!");
	}

	public static World get() {
		if (_instance == null) {
			_instance = new World();
		}
		return _instance;
	}

	public Object getRegion(final Object object) {
		return null;
	}

	/**
	 * 世界資料狀態全部重置
	 */
	public void clear() {
		_instance = new World();
	}

	/**
	 * 範圍物件<BR>
	 * 不包含自己
	 *
	 * @param object 原始物件
	 * @param radius 範圍 -1:全視窗 0:重疊 其他:範圍
	 * @return
	 */
	public ArrayList<L1Object> VisibleMob(final int x, final int y, final L1Object object) {

		final L1Map map = object.getMap();

		final Point pt = object.getLocation();

		final ArrayList<L1Object> result = new ArrayList<>();

		// 取回原地圖資料
		final ConcurrentHashMap<Integer, L1Object> mapSrc = _visibleObjects.get(new Integer(map.getId()));

		if (mapSrc == null) {
			_log.error("遊戲世界儲存中心並未建立該地圖編號資料檔案: " + map.getId());
			return result;
		}

		for (final L1Object element : mapSrc.values()) {
			// 判斷對象是自己
			if (element.equals(object)) {
				continue;
			}

			// 判斷對象MAP不相等
			if (map != element.getMap()) {
				continue;
			}

			int r = pt.getTileLineDistance(element.getLocation());
			if (r == 1) {
				if (element.getX() == x && element.getY() == y) {
					result.add(element);
				}
			}
		}
		return result;
	}

	/**
	 * 加入世界
	 * @param object
	 */
	public void storeObject(final L1Object object) {
		try {
			if (object == null) {
				throw new NullPointerException();
			}

			_allObjects.put(object.getId(), object);
			
			if (object instanceof L1ItemInstance) {
				final L1ItemInstance item = (L1ItemInstance) object;
				WorldItem.get().put(new Integer(object.getId()), (L1ItemInstance) object);
			}
			
			if (object instanceof L1PcInstance) {
				final L1PcInstance pc = (L1PcInstance) object;
				
				if (pc.isCrown()) {
					WorldCrown.get().put(new Integer(pc.getId()), pc);

				} else if (pc.isKnight()) {
					WorldKnight.get().put(new Integer(pc.getId()), pc);

				} else if (pc.isElf()) {
					WorldElf.get().put(new Integer(pc.getId()), pc);

				} else if (pc.isWizard()) {
					WorldWizard.get().put(new Integer(pc.getId()), pc);

				} else if (pc.isDarkelf()) {
					WorldDarkelf.get().put(new Integer(pc.getId()), pc);

				}
				_allPlayers.put(pc.getName(), pc);
			}
			// 陷阱
			if (object instanceof L1TrapInstance) {
				WorldTrap.get().put(new Integer(object.getId()), (L1TrapInstance) object);
			}
			// 寵物
			if (object instanceof L1PetInstance) {
				WorldPet.get().put(new Integer(object.getId()), (L1PetInstance) object);
			}
			// 召喚獸
			if (object instanceof L1SummonInstance) {
				WorldSummons.get().put(new Integer(object.getId()), (L1SummonInstance) object);
			}
			// 魔法娃娃
			if (object instanceof L1DollInstance) {
				WorldDoll.get().put(new Integer(object.getId()), (L1DollInstance) object);
			}
			// Effect(技能物件)
			if (object instanceof L1EffectInstance) {
				WorldEffect.get().put(new Integer(object.getId()), (L1EffectInstance) object);
			}
			// MOB
			if (object instanceof L1MonsterInstance) {
				WorldMob.get().put(new Integer(object.getId()), (L1MonsterInstance) object);
			}
			// BOW
			if (object instanceof L1BowInstance) {
				WorldBow.get().put(new Integer(object.getId()), (L1BowInstance) object);
			}
			// NPC
			if (object instanceof L1NpcInstance) {
				if (((L1NpcInstance) object).getShopObjectId() > -1) {
					WorldPcShop.get().put(object.getId(), (L1NpcInstance) object);
				} else {
					WorldNpc.get().put(new Integer(object.getId()), (L1NpcInstance) object);
				}
			}
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
	}

	/**
	 * 移出世界
	 * @param object
	 */
	public void removeObject(final L1Object object) {
		//System.out.println("移出世界");
		try {
			if (object == null) {
				throw new NullPointerException();
			}

			_allObjects.remove(object.getId());
			
			if (object instanceof L1ItemInstance) {
				WorldItem.get().remove(new Integer(object.getId()));
			}
			
			if (object instanceof L1PcInstance) {
				final L1PcInstance pc = (L1PcInstance) object;
				
				if (pc.isCrown()) {
					WorldCrown.get().remove(new Integer(pc.getId()));

				} else if (pc.isKnight()) {
					WorldKnight.get().remove(new Integer(pc.getId()));

				} else if (pc.isElf()) {
					WorldElf.get().remove(new Integer(pc.getId()));

				} else if (pc.isWizard()) {
					WorldWizard.get().remove(new Integer(pc.getId()));

				} else if (pc.isDarkelf()) {
					WorldDarkelf.get().remove(new Integer(pc.getId()));

				}
				_allPlayers.remove(pc.getName());
			}
			// 陷阱
			if (object instanceof L1TrapInstance) {
				WorldTrap.get().remove(new Integer(object.getId()));
			}
			// 寵物
			if (object instanceof L1PetInstance) {
				WorldPet.get().remove(new Integer(object.getId()));
			}
			// 召喚獸
			if (object instanceof L1SummonInstance) {
				WorldSummons.get().remove(new Integer(object.getId()));
			}
			// 魔法娃娃
			if (object instanceof L1DollInstance) {
				WorldDoll.get().remove(new Integer(object.getId()));
			}
			// Effect(技能物件)
			if (object instanceof L1EffectInstance) {
				WorldEffect.get().remove(new Integer(object.getId()));
			}
			// MOB
			if (object instanceof L1MonsterInstance) {
				WorldMob.get().remove(new Integer(object.getId()));
			}
			// BOW
			if (object instanceof L1BowInstance) {
				WorldBow.get().remove(new Integer(object.getId()));
			}
			// NPC
			if (object instanceof L1NpcInstance) {
				if (((L1NpcInstance) object).getShopObjectId() > -1) {
					WorldPcShop.get().remove(object.getId());
				} else {
					WorldNpc.get().remove(new Integer(object.getId()));
				}
			}
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
	}

	/**
	 * 取回物件
	 * @param oID
	 * @return
	 */
	public L1Object findObject(final int oID) {
		if (oID == 0) {
			return null;
		}
		return _allObjects.get(oID);
	}

	// _allObjects 的 Collection
	private Collection<L1Object> _allValues;

	/**
	 * 全部L1Object
	 * @return
	 */
	public Collection<L1Object> getObject() {
		try {
			final Collection<L1Object> vs = _allValues;
			return (vs != null) ? vs : (_allValues = Collections.unmodifiableCollection(_allObjects.values()));
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
		return null;
	}
	
	/**
	 * 座標點-遊戲世界地面背包
	 * @param x
	 * @param y
	 * @param map
	 * @return
	 */
	public L1GroundInventory getInventory(final int x, final int y, final short map) {
		try {
			// 以XY座標值做為地面背包OBJID(避免衝突 轉為負數)
			final int inventoryKey = ((x - 30000) * 10000 + (y - 30000)) * -1;
			//Integer
			final ConcurrentHashMap<Integer, L1Object> idmap = 
				_visibleObjects.get(new Integer(map));
			if (idmap != null) {
				final Object object = idmap.get(inventoryKey);
				
				if (object == null) {
					return new L1GroundInventory(inventoryKey, x, y, map);
					
				} else {
					return (L1GroundInventory) object;
				}
				
			} else {
				_log.error("遊戲世界儲存中心並未建立該地圖編號資料檔案: " + map);
			}
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
		return null;
	}

	/**
	 * 座標點-遊戲世界地面背包
	 * @param loc
	 * @return
	 */
	public L1GroundInventory getInventory(final L1Location loc) {
		return getInventory(loc.getX(), loc.getY(), (short) loc.getMap().getId());
	}

	/**
	 * 加入MAP內物件
	 * @param object
	 */
	public void addVisibleObject(final L1Object object) {
		try {
			final ConcurrentHashMap<Integer, L1Object> map = 
				_visibleObjects.get(new Integer(object.getMapId()));
			if (map != null) {
				map.put(object.getId(), object);
				
			} else {
				_log.error("遊戲世界儲存中心並未建立該地圖編號資料檔案: " + object.getMapId());
			}
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
	}

	/**
	 * 移除MAP內物件
	 * @param object
	 */
	public void removeVisibleObject(final L1Object object) {
		try {
			final ConcurrentHashMap<Integer, L1Object> map = 
				_visibleObjects.get(new Integer(object.getMapId()));
			if (map != null) {
				map.remove(object.getId());
				
			} else {
				_log.error("遊戲世界儲存中心並未建立該地圖編號資料檔案: " + object.getMapId());
			}
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
	}

	/**
	 * 移動MAP內物件
	 * @param object
	 * @param newMapId
	 */
	public void moveVisibleObject(final L1Object object, final int newMapId) {// set_Map新Map呼
		try {
			int srcMapId = object.getMapId();
			if (srcMapId != newMapId) {
				// 取回原地圖資料
				final ConcurrentHashMap<Integer, L1Object> mapSrc = 
					_visibleObjects.get(new Integer(srcMapId));
				if (mapSrc != null) {
					mapSrc.remove(object.getId());
					
				} else {
					_log.error("遊戲世界儲存中心並未建立該地圖編號資料檔案: " + srcMapId);
				}
				
				// 取回新地圖資料
				final ConcurrentHashMap<Integer, L1Object> map = 
					_visibleObjects.get(new Integer(newMapId));
				if (map != null) {
					map.put(object.getId(), object);
					
				} else {
					_log.error("遊戲世界儲存中心並未建立該地圖編號資料檔案: " + newMapId);
				}
			}
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
	}

	/**
	 * 直線上目標列舉
	 * @param src
	 * @param target
	 * @return
	 */
	private HashMap<Integer, Integer> createLineMap(final Point src, final Point target) {
		final HashMap<Integer, Integer> lineMap = new HashMap<Integer, Integer>();

		/*
		 * http://www2.starcat.ne.jp/~fussy/algo/algo1-1.htm
		 */
		int E;
		int x;
		int y;
		int key;
		int i;
		final int x0 = src.getX();
		final int y0 = src.getY();
		final int x1 = target.getX();
		final int y1 = target.getY();
		final int sx = (x1 > x0) ? 1 : -1;
		final int dx = (x1 > x0) ? x1 - x0 : x0 - x1;
		final int sy = (y1 > y0) ? 1 : -1;
		final int dy = (y1 > y0) ? y1 - y0 : y0 - y1;

		x = x0;
		y = y0;
		/* 傾1以下場合 */
		if (dx >= dy) {
			E = -dx;
			for (i = 0; i <= dx; i++) {
				key = (x << 16) + y;
				lineMap.put(key, key);
				x += sx;
				//E += 2 * dy;
				E += (dy << 1);
				if (E >= 0) {
					y += sy;
					//E -= 2 * dx;
					E -= (dx << 1);
				}
			}
			/* 傾1大場合 */
		} else {
			E = -dy;
			for (i = 0; i <= dy; i++) {
				key = (x << 16) + y;
				lineMap.put(key, key);
				y += sy;
				//E += 2 * dx;
				E += (dx << 1);
				if (E >= 0) {
					x += sx;
					//E -= 2 * dy;
					E -= (dy << 1);
				}
			}
		}

		return lineMap;
	}

	/**
	 * 直線距離目標列舉
	 * @param src
	 * @param target
	 * @return
	 */
	public ArrayList<L1Object> getVisibleLineObjects(final L1Object src, final L1Object target) {
		try {
			final HashMap<Integer, Integer> lineMap = this.createLineMap(src.getLocation(), target.getLocation());

			final int map = target.getMapId();
			final ArrayList<L1Object> result = new ArrayList<L1Object>();
			
			// 取回原地圖資料
			final ConcurrentHashMap<Integer, L1Object> mapSrc = 
				_visibleObjects.get(new Integer(map));
			if (mapSrc == null) {
				_log.error("遊戲世界儲存中心並未建立該地圖編號資料檔案: " + map);
				return result;
			}

			for (final L1Object element : mapSrc.values()) {
				if (element.equals(src)) {
					continue;
				}
				
				// 副本ID不相等
				if (src.get_showId() != element.get_showId()) {
					continue;
				}
				
				final int key = (element.getX() << 16) + element.getY();
				if (lineMap.containsKey(key)) {
					result.add(element);
				}
			}
			lineMap.clear();
			return result;
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
		return null;
	}

	/**
	 * 指定範圍目標列舉
	 * @param object
	 * @param heading
	 * @param width
	 * @param height
	 * @return
	 */
	public ArrayList<L1Object> getVisibleBoxObjects(final L1Object object, final int heading, final int width, final int height) {
		final int x = object.getX();
		final int y = object.getY();
		final int map = object.getMapId();
		final L1Location location = object.getLocation();
		final ArrayList<L1Object> result = new ArrayList<L1Object>();
		final int headingRotate[] = { 6, 7, 0, 1, 2, 3, 4, 5 };
		final double cosSita = Math.cos((headingRotate[heading] * Math.PI) / 4);
		final double sinSita = Math.sin((headingRotate[heading] * Math.PI) / 4);

		// 取回原地圖資料
		final ConcurrentHashMap<Integer, L1Object> mapSrc = 
			_visibleObjects.get(new Integer(map));
		if (mapSrc == null) {
			_log.error("遊戲世界儲存中心並未建立該地圖編號資料檔案: " + map);
			return result;
		}
		
		for (final L1Object element : mapSrc.values()) {
			if (element.equals(object)) {
				continue;
			}
			
			// 副本ID不相等
			if (object.get_showId() != element.get_showId()) {
				continue;
			}
			
			if (map != element.getMapId()) {
				continue;
			}

			// 同座標重場合範圍內
			if (location.isSamePoint(element.getLocation())) {
				result.add(element);
				continue;
			}

			final int distance = location.getTileLineDistance(element
					.getLocation());
			// 直線距離高、幅大場合、計算範圍外
			if ((distance > height) && (distance > width)) {
				continue;
			}

			// object位置原點座標補正
			final int x1 = element.getX() - x;
			final int y1 = element.getY() - y;

			// Z軸回轉角度0度。
			final int rotX = (int) Math.round(x1 * cosSita + y1 * sinSita);
			final int rotY = (int) Math.round(-x1 * sinSita + y1 * cosSita);

			final int xmin = 0;
			final int xmax = height;
			final int ymin = -width;
			final int ymax = width;

			// 奧行射程合直線距離判定變更。
			// if (rotX > xmin && rotX <= xmax && rotY >= ymin && rotY <=
			// ymax) {
			if ((rotX > xmin) && (distance <= xmax) && (rotY >= ymin) && (rotY <= ymax)) {
				result.add(element);
			}
		}

		return result;
	}

	/**
	 * 畫面可見範圍Objects
	 * @param object
	 * @return
	 */
	public ArrayList<L1Object> getVisibleObjects(final L1Object object) {
		return getVisibleObjects(object, -1);
	}

	/**
	 * 相對物件在畫面範圍內
	 * @param src
	 * @param tg
	 * @return
	 */
	public boolean getVisibleObjects(final L1Object src, final L1Object tg) {
		// 副本ID不相等
		if (src.get_showId() != tg.get_showId()) {
			return false;
		}
		// 判斷對像MAP不相等
		if (src.getMapId() != tg.getMapId()) {
			return false;
		}
		// 畫面範圍內
		if (src.getLocation().isInScreen(tg.getLocation())) {
			return true;
		}
		return false;
	}

	/**
	 * 範圍物件
	 * @param object 原始物件
	 * @param radius 範圍 -1:全視窗 0:重疊 其他:範圍
	 * @return
	 */
	public ArrayList<L1Object> getVisibleObjects(final L1Object object, final int radius) {
		final L1Map map = object.getMap();
		final Point pt = object.getLocation();
		final ArrayList<L1Object> result = new ArrayList<L1Object>();
		
		// 取回原地圖資料
		final ConcurrentHashMap<Integer, L1Object> mapSrc = 
			_visibleObjects.get(new Integer(map.getId()));
		if (mapSrc == null) {
			_log.error("遊戲世界儲存中心並未建立該地圖編號資料檔案: " + map.getId());
			return result;
		}
		
		for (final L1Object element : mapSrc.values()) {
			// 判斷對象是自己
			if (element.equals(object)) {
				continue;
			}

			// 副本ID不相等
			if (object.get_showId() != element.get_showId()) {
				boolean is = false;
				if (element instanceof L1MerchantInstance) {// 對話NPC
					is = true;;
				}
				if (element instanceof L1DwarfInstance) {// 倉庫NPC
					is = true;;
				}
				if (!is) {
					continue;
				}
			}
			
			// 判斷對像MAP不相等
			if (map != element.getMap()) {
				continue;
			}
			switch (radius) {
			case -1:
				if (pt.isInScreen(element.getLocation())) {
					result.add(element);
				}
				break;
				
			case 0:
				if (pt.isSamePoint(element.getLocation())) {
					result.add(element);
				}
				break;
				
			default:
				int r = pt.getTileLineDistance(element.getLocation());
				if (r <= radius) {
					result.add(element);
				}
				break;
			}
		}

		return result;
	}

	/**
	 * 範圍物件(PC集體傳送使用)
	 * @param loc 原始座標
	 * @param radius 範圍
	 * @param showid 副本ID
	 * @return
	 */
	public ArrayList<L1Object> getVisiblePoint(final L1Location loc, final int radius, final int showid) {
		final ArrayList<L1Object> result = new ArrayList<L1Object>();
		final int mapId = loc.getMapId(); // 內呼重
		
		// 取回原地圖資料
		final ConcurrentHashMap<Integer, L1Object> mapSrc = 
			_visibleObjects.get(new Integer(mapId));
		if (mapSrc == null) {
			_log.error("遊戲世界儲存中心並未建立該地圖編號資料檔案: " + mapId);
			return result;
		}

		for (final L1Object element : mapSrc.values()) {
			if (mapId != element.getMapId()) {
				continue;
			}

			// 副本ID不相等
			if (showid != element.get_showId()) {
				continue;
			}

			if (loc.getTileLineDistance(element.getLocation()) <= radius) {
				result.add(element);
			}
		}

		return result;
	}

	/**
	 * 可見範圍PC物件(一般召喚使用 不考慮副本ID)
	 * @param loc 原始座標
	 * @param showId
	 * @return
	 */
	public ArrayList<L1PcInstance> getVisiblePc(final L1Location loc) {
		final ArrayList<L1PcInstance> result = new ArrayList<L1PcInstance>();
		final int mapId = loc.getMapId(); // 內呼重
		
		// 取回原地圖資料
		final ConcurrentHashMap<Integer, L1Object> mapSrc = 
			_visibleObjects.get(new Integer(mapId));
		if (mapSrc == null) {
			_log.error("遊戲世界儲存中心並未建立該地圖編號資料檔案: " + mapId);
			return result;
		}

		for (final L1PcInstance element : this._allPlayers.values()) {
			if (mapId != element.getMapId()) {
				continue;
			}

			if (loc.isInScreen(element.getLocation())) {
				result.add(element);
			}
		}

		return result;
	}

	/**
	 * 畫面可見人物
	 * @param object 原始執行物件
	 * @return
	 */
	public ArrayList<L1PcInstance> getVisiblePlayer(final L1Object object) {
		return this.getVisiblePlayer(object, -1);
	}

	/**
	 * 畫面可見人物
	 * @param object 原始執行物件
	 * @param radius -1:13格範圍 0:座標重疊 其它:指定範圍
	 * @return
	 */
	public ArrayList<L1PcInstance> getVisiblePlayer(final L1Object object, final int radius) {
		final int map = object.getMapId();
		final Point pt = object.getLocation();
		final ArrayList<L1PcInstance> result = new ArrayList<L1PcInstance>();

		for (final L1PcInstance element : _allPlayers.values()) {
			if (element.equals(object)) {
				continue;
			}

			if (map != element.getMapId()) {
				continue;
			}
			
			// 副本ID不相等
			if (object.get_showId() != element.get_showId()) {
				continue;
			}

			switch (radius) {
			case -1:
				if (pt.isInScreen(element.getLocation())) {
					result.add(element);
				}
				break;
				
			case 0:
				if (pt.isSamePoint(element.getLocation())) {
					result.add(element);
				}
				break;
				
			default:
				if (pt.getTileLineDistance(element.getLocation()) <= radius) {
					result.add(element);
				}
				break;
			}
		}
		return result;
	}

	/**
	 * 指定目標物件 獲取可見範圍PC物件
	 * @param object 執行者
	 * @param target 指定物件
	 * @return
	 */
	public ArrayList<L1PcInstance> getVisiblePlayerExceptTargetSight(
			final L1Object object, final L1Object target) {
		final int map = object.getMapId();
		final Point objectPt = object.getLocation();
		final Point targetPt = target.getLocation();
		final ArrayList<L1PcInstance> result = new ArrayList<L1PcInstance>();

		for (final L1PcInstance element : _allPlayers.values()) {
			if (element.equals(object)) {
				continue;
			}

			if (map != element.getMapId()) {
				continue;
			}
			
			// 副本ID不相等
			if (target.get_showId() != element.get_showId()) {
				continue;
			}
			
			if (Config.PC_RECOGNIZE_RANGE == -1) {
				if (objectPt.isInScreen(element.getLocation())) {
					if (!targetPt.isInScreen(element.getLocation())) {
						result.add(element);
					}
				}
			} else {
				if (objectPt.getTileLineDistance(element.getLocation()) <= Config.PC_RECOGNIZE_RANGE) {
					if (targetPt.getTileLineDistance(element.getLocation()) > Config.PC_RECOGNIZE_RANGE) {
						result.add(element);
					}
				}
			}
		}
		return result;
	}

	/**
	 * 傳回目標物件 指定範圍內物件
	 * 排除原始物件
	 * @param object 原始物件
	 * @param target 目標物件
	 * @param radius 範圍
	 * @return
	 */
	public ArrayList<L1PcInstance> getVisiblePlayerExceptTargetSight(
			final L1Object object, final L1Object target, final int radius) {
		final int map = object.getMapId();
		final Point objectPt = object.getLocation();
		final Point targetPt = target.getLocation();
		final ArrayList<L1PcInstance> result = new ArrayList<L1PcInstance>();

		for (final L1PcInstance element : _allPlayers.values()) {
			if (element.equals(object)) {
				continue;
			}

			if (map != element.getMapId()) {
				continue;
			}
			
			// 副本ID不相等
			if (target.get_showId() != element.get_showId()) {
				continue;
			}

			if (objectPt.getTileLineDistance(element.getLocation()) <= radius) {
				if (targetPt.getTileLineDistance(element.getLocation()) <= radius) {
					result.add(element);
				}
			}
		}
		return result;
	}

	/**
	 * object 畫面內可見範圍物件取回
	 *
	 * @param object
	 * @return
	 */
	public ArrayList<L1PcInstance> getRecognizePlayer(final L1Object object) {
		return this.getVisiblePlayer(object, Config.PC_RECOGNIZE_RANGE);
	}

	// 全部玩家
	private Collection<L1PcInstance> _allPlayerValues;

	/**
	 * 全部玩家
	 * @return
	 */
	public Collection<L1PcInstance> getAllPlayers() {
		try {
			final Collection<L1PcInstance> vs = _allPlayerValues;
			return (vs != null) ? vs : (_allPlayerValues = Collections.unmodifiableCollection(_allPlayers.values()));
			
		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);
		}
		return null;
	}

	/**
	 * 以人物名稱傳回人物數據
	 * @param name 人物名稱(不區分大小寫)
	 * @return 
	 */
	public L1PcInstance getPlayer(final String name) {
		if (_allPlayers.contains(name)) {
			return _allPlayers.get(name);
		}
		for (final L1PcInstance each : getAllPlayers()) {
			if (each.getName().equalsIgnoreCase(name)) {
				return each;
			}
		}
		return null;
	}

	public L1PcInstance getPlayer(final int objid) {
		for (final L1PcInstance each : getAllPlayers()) {
			if (each.getId() == objid) {
				return each;
			}
		}
		return null;
	}

	/**
	 * 該人物在可見範圍內
	 * @param name 人物名稱(不區分大小寫)
	 * @return 
	 */
	public boolean get_pc(final L1PcInstance pc, final String name) {
		L1PcInstance tg = _allPlayers.get(name);
		if (tg != null) {
			if (pc.getLocation().isInScreen(tg.getLocation())) {
				return true;
			}
		}
		return false;
	}

	/*public final Map<String, L1PcInstance> getAllPc() {
		return this._allPlayers;
	}*/

	public final Map<Integer, L1Object> getAllVisibleObjects() {
		return _allObjects;
	}

	/**
	 * 全部地圖(MAPID為KEY)世界資料
	 * @return
	 */
	public final HashMap<Integer, ConcurrentHashMap<Integer, L1Object>> getVisibleObjects() {
		return _visibleObjects;
	}

	/**
	 * 指定地圖世界資料
	 * @param mapId
	 * @return
	 */
	public final ConcurrentHashMap<Integer, L1Object> getVisibleObjects(final int mapId) {
		return _visibleObjects.get(new Integer(mapId));
	}

	// 世界旗標零件（實體拆解第八十輪抽出）；舊方法轉呼叫，外部介面不變。
	private final WorldFlagState _flagState = new WorldFlagState();

	/**
	 * 世界天氣狀況
	 * 
	 * @param weather
	 */
	public void setWeather(final int weather) {
		this._flagState.setWeather(weather);
	}

	/**
	 * 世界天氣狀況
	 * 
	 * @return
	 */
	public int getWeather() {
		return this._flagState.getWeather();
	}


	/**
	 * 允許廣播
	 * 
	 * @param flag
	 */
	public void set_worldChatElabled(final boolean flag) {
		this._flagState.set_worldChatElabled(flag);
	}

	/**
	 * 允許廣播
	 *
	 * @return true允許 false不允許
	 */
	public boolean isWorldChatElabled() {
		return this._flagState.isWorldChatElabled();
	}


	/**
	 * 計算貢獻度
	 * @param flag
	 */
	public void setProcessingContributionTotal(final boolean flag) {
		this._flagState.setProcessingContributionTotal(flag);
	}

	/**
	 * 計算貢獻度
	 * @return
	 */
	public boolean isProcessingContributionTotal() {
		return this._flagState.isProcessingContributionTotal();
	}

	/**
	 * 送出全體封包
	 *
	 * @param packet
	 */
	public void broadcastPacketToAll(final ServerBasePacket packet) {
		for (final L1PcInstance pc : getAllPlayers()) {
			pc.sendPackets(packet);
		}
	}

	/**
	 * 送出全體訊息封包
	 *
	 * @param message
	 */
	public void broadcastServerMessage(final String message) {
		broadcastPacketToAll(new S_SystemMessage(message));
	}
}