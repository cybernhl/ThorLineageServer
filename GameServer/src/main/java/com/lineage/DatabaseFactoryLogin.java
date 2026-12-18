package com.lineage;

import java.sql.Connection;
import java.sql.SQLException;

import com.lineage.config.ConfigSQL;
import com.lineage.db.Database;
import com.lineage.db.Databases;

/**
 * 登入資料庫連接設置管理
 *
 * 階段 B2：與 DatabaseFactory 共用同一套委派邏輯（Databases 依
 * DB_TYPE 建 c3p0 或 SQLite 實作），不再各複製一份連線池程式碼。
 * SQLite 模式下登入與遊戲共用同一檔案（182_user 本為同一庫）。
 */
public class DatabaseFactoryLogin implements Database {

	private static DatabaseFactoryLogin _instance;

	// 驅動程式
	private static String _driver;

	// 資料庫位置
	private static String _url;

	// 使用者名稱
	private static String _user;

	// 使用者密碼
	private static String _password;

	private Database _delegate;

	/**
	 * 初始化設置
	 */
	public static void setDatabaseSettings() {
		_driver = ConfigSQL.DB_DRIVER;
		_url = ConfigSQL.DB_URL1_LOGIN + ConfigSQL.DB_URL2_LOGIN + ConfigSQL.DB_URL3_LOGIN;
		_user = ConfigSQL.DB_LOGIN_LOGIN;
		_password = ConfigSQL.DB_PASSWORD_LOGIN;
	}

	public DatabaseFactoryLogin() throws SQLException {
	}

	private synchronized void ensureDelegate() {
		if (this._delegate == null) {
			this._delegate = Databases.create(_driver, _url, _user, _password);
		}
	}

	/**
	 * 資料庫連線關閉
	 */
	@Override
	public void shutdown() {
		if (this._delegate != null) {
			this._delegate.shutdown();
			this._delegate = null;
		}
	}

	/**
	 * @return Database
	 * @throws SQLException
	 */
	public static Database get() throws SQLException {
		if (_instance == null) {
			_instance = new DatabaseFactoryLogin();
		}
		_instance.ensureDelegate();
		return _instance;
	}

	/**
	 * 傳回資料庫連接
	 *
	 * @return Connection
	 */
	@Override
	public Connection getConnection() {
		ensureDelegate();
		return this._delegate.getConnection();
	}
}
