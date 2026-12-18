package com.lineage.server.datatables;

import com.lineage.server.datatables.storage.DropStorage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.lineage.DatabaseFactory;
import com.lineage.config.Config;
import com.lineage.server.model.drop.SetDrop;
import com.lineage.server.model.drop.SetDropExecutor;
import com.lineage.server.templates.L1Drop;
import com.lineage.server.templates.L1Item;
import com.lineage.server.utils.PerformanceTimer;
import com.lineage.server.utils.SQLUtil;

/**
 * 掉落物品資料
 *
 * @author dexc
 *
 */
public class DropTable implements DropStorage {

	private static final Log _log = LogFactory.getLog(DropTable.class);

	private static DropTable _instance;

	public static DropTable get() {
		if (_instance == null) {
			_instance = new DropTable();
		}
		return _instance;
	}

	public void load() {
		//System.out.println(this.getClass().getSimpleName());// XXX
		final Map<Integer, ArrayList<L1Drop>> droplists = this.allDropList();

		final SetDropExecutor setDropExecutor = new SetDrop();
		setDropExecutor.addDropMap(droplists);
	}

	private Map<Integer, ArrayList<L1Drop>> allDropList() {
		final PerformanceTimer timer = new PerformanceTimer();
		final Map<Integer, ArrayList<L1Drop>> droplistMap = new HashMap<Integer, ArrayList<L1Drop>>();

		Connection con = null;
		PreparedStatement pstm = null;
		ResultSet rs = null;
		try {
			con = DatabaseFactory.get().getConnection();
			pstm = con.prepareStatement("SELECT * FROM `droplist`");
			rs = pstm.executeQuery();
			// 182_user.sql 的 droplist 沒有 bless 欄位（舊版 schema 皆無）：
			// 直接 getInt("bless") 會在第一列拋 SQLException，整表掉落載入 0 筆。
			// 缺欄時預設 0，語意為不強制祝福（SetDrop 僅在 bless > 0 時
			// 把物品 bless 設為 0），物品保留模板自身的 bless 值。
			final boolean hasBless = hasColumn(rs, "bless");
			if (!hasBless) {
				_log.warn("droplist 無 bless 欄位，掉落物品不強制祝福（bless=0）");
			}
			while (rs.next()) {
				final int mobId = rs.getInt("mobId");
				final int itemId = rs.getInt("itemId");
				final int min = rs.getInt("min");
				final int max = rs.getInt("max");
				final int chance = rs.getInt("chance");
				final int bless = hasBless ? rs.getInt("bless") : 0;
				if (check_item(itemId)) {
					final L1Drop drop = new L1Drop(mobId, itemId, min, max, chance, bless);

					ArrayList<L1Drop> dropList = droplistMap.get(drop.getMobid());
					if (dropList == null) {
						dropList = new ArrayList<L1Drop>();
						droplistMap.put(new Integer(drop.getMobid()), dropList);
					}
					dropList.add(drop);
				}
			}
			
		} catch (final SQLException e) {
			_log.error(e.getLocalizedMessage(), e);

		} finally {
			SQLUtil.close(rs);
			SQLUtil.close(pstm);
			SQLUtil.close(con);
		}
		_log.info("載入掉落物品資料數量: " + droplistMap.size() + "(" + timer.get() + "ms)");
		return droplistMap;
	}

	/** ResultSet 是否有指定欄位（欄位名不分大小寫） */
	public static boolean hasColumn(final ResultSet rs, final String column) throws SQLException {
		final java.sql.ResultSetMetaData meta = rs.getMetaData();
		for (int i = 1; i <= meta.getColumnCount(); i++) {
			if (column.equalsIgnoreCase(meta.getColumnLabel(i))) {
				return true;
			}
		}
		return false;
	}

	private boolean check_item(int itemId) {
		final L1Item itemTemplate = ItemTable.get().getTemplate(itemId);
		if (itemTemplate == null) {
			if (Config.DELETE) {
				// 無該物品資料 移除
				errorItem(itemId);
			}
			return false;
		}
		return true;
	}

	/**
	 * 刪除錯誤物品資料
	 * @param objid
	 */
	private static void errorItem(int itemid) {
		Connection con = null;
		PreparedStatement pstm = null;
		try {
			con = DatabaseFactory.get().getConnection();
			pstm = con.prepareStatement(
					"DELETE FROM `droplist` WHERE `itemId`=?");
			pstm.setInt(1, itemid);
			pstm.execute();

		} catch (final SQLException e) {
			_log.error(e.getLocalizedMessage(), e);

		} finally {
			SQLUtil.close(pstm);
			SQLUtil.close(con);
		}
	}
}