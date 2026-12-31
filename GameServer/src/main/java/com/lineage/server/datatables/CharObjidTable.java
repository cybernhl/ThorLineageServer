package com.lineage.server.datatables;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.lineage.DatabaseFactoryLogin;
import com.lineage.server.utils.SQLUtil;
import com.lineage.server.datatables.storage.CharObjidStorage;

/**
 * 人物已用OBJID預先加載
 * 血盟已用OBJID預先加載
 * 
 * @author dexc
 * 
 */
public class CharObjidTable implements CharObjidStorage {

	private static final Log _log = LogFactory.getLog(CharObjidTable.class);

	private static final Map<Integer, String> _objList = new HashMap<Integer, String>();

	private static final Map<Integer, String> _objClanList = new HashMap<Integer, String>();

	private static CharObjidTable _instance;

	public static CharObjidTable get() {
		if (_instance == null) {
			_instance = new CharObjidTable();
		}
		return _instance;
	}
	/**
	 * 初始化載入
	 */
	@Override
	public void load() {
		loadPc();
		loadClan();
	}

	private void loadClan() {
		Connection cn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		try {
			cn = DatabaseFactoryLogin.get().getConnection();
			ps = cn.prepareStatement(
					"SELECT * FROM `clan_data`");
			rs = ps.executeQuery();

			while (rs.next()) {
				final int clan_id = rs.getInt("clan_id");
				final String clan_name = rs.getString("clan_name");// 血盟名稱
				
				_objClanList.put(clan_id, clan_name);
			}

		} catch (final SQLException e) {
			_log.error(e.getLocalizedMessage(), e);

		} finally {
			SQLUtil.close(rs);
			SQLUtil.close(ps);
			SQLUtil.close(cn);
		}
	}
	
	private void loadPc() {
		Connection cn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		try {
			cn = DatabaseFactoryLogin.get().getConnection();
			ps = cn.prepareStatement(
					"SELECT * FROM `characters`");
			rs = ps.executeQuery();

			while (rs.next()) {
				final int objid = rs.getInt("objid");
				final String char_name = rs.getString("char_name");// 人物名稱
				
				_objList.put(objid, char_name);
			}

		} catch (final SQLException e) {
			_log.error(e.getLocalizedMessage(), e);

		} finally {
			SQLUtil.close(rs);
			SQLUtil.close(ps);
			SQLUtil.close(cn);
		}
	}
	
	// PC
	
	/**
	 * 更改已用
	 * @param objid
	 * @param char_name
	 */
	@Override
	public void reChar(int objid, String char_name) {
		_objList.put(objid, char_name);
	}
	
	/**
	 * 加入該OBJID
	 * @param objid
	 * @param char_name
	 */
	@Override
	public void addChar(int objid, String char_name) {
		int tmp = charObjid(char_name);
		if (tmp == 0) {
			_objList.put(objid, char_name);
		}
	}

	/**
	 * 是否具有該OBJID
	 * @param objid
	 * @return
	 */
	@Override
	public String isChar(int objid) {
		String username = _objList.get(objid);
		if (username != null) {
			return username;
		}
		return null;
	}
	
	/**
	 * 該名稱所屬的OBJID
	 * @param char_name
	 * @return
	 */
	@Override
	public int charObjid(String char_name) {
		for (Integer integer : _objList.keySet()) {
			String tgname = _objList.get(integer);
			if (char_name.equalsIgnoreCase(tgname)) {
				return integer;
			}
		}
		return 0;
	}
	
	/**
	 * 移除已使用名稱
	 * @param objid
	 * @return
	 */
	@Override
	public void charRemove(String char_name) {
		int objid = charObjid(char_name);
		String username = _objList.get(objid);
		if (username != null) {
			_objList.remove(objid);
		}
	}
	
	// CLAN
	
	/**
	 * 加入該OBJID
	 * @param clan_id
	 * @param clan_name
	 */
	@Override
	public void addClan(int clan_id, String clan_name) {
		int tmp = clanObjid(clan_name);
		if (tmp == 0) {
			_objClanList.put(clan_id, clan_name);
		}
	}

	/**
	 * 是否具有該OBJID
	 * @param objid
	 * @return
	 */
	@Override
	public boolean isClan(int clan_id) {
		String username = _objClanList.get(clan_id);
		if (username != null) {
			return true;
		}
		return false;
	}
	
	/**
	 * 該名稱所屬的OBJID
	 * @param char_name
	 * @return
	 */
	@Override
	public int clanObjid(String clan_name) {
		for (Integer integer : _objClanList.keySet()) {
			String tgname = _objClanList.get(integer);
			if (clan_name.equalsIgnoreCase(tgname)) {
				return integer;
			}
		}
		return 0;
	}
}
