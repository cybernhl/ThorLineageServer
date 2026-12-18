package com.lineage.db;

import java.sql.Connection;
import java.sql.SQLException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.mchange.v2.c3p0.ComboPooledDataSource;

/**
 * MySQL／MariaDB 實作（階段 B2）：c3p0 連線池。
 *
 * 原本 DatabaseFactory／DatabaseFactoryLogin 各自複製一份的連線池
 * 邏輯合併到這裡，行為不變：建構時先試連一次、getConnection
 * 失敗時記錄並重試、shutdown 關閉連線池。
 */
public class C3p0Database implements Database {

    private static final Log _log = LogFactory.getLog(C3p0Database.class);

    // 連接池
    private ComboPooledDataSource _source;

    public C3p0Database(final String driver, final String url, final String user,
            final String password) {
        try {
            this._source = new ComboPooledDataSource();
            this._source.setDriverClass(driver);
            this._source.setJdbcUrl(url);
            this._source.setUser(user);
            this._source.setPassword(password);

            this._source.getConnection().close();

        } catch (final SQLException e) {
            _log.fatal("資料庫讀取錯誤!", e);

        } catch (final Exception e) {
            _log.fatal("資料庫讀取錯誤!", e);
        }
    }

    @Override
    public Connection getConnection() {
        Connection con = null;

        while (con == null) {
            try {
                con = this._source.getConnection();
            } catch (final SQLException e) {
                _log.error(e.getLocalizedMessage(), e);
            }
        }
        return con;
    }

    @Override
    public void shutdown() {
        try {
            this._source.close();
        } catch (final Exception e) {
            _log.error(e.getLocalizedMessage(), e);
        }
        try {
            this._source = null;
        } catch (final Exception e) {
            _log.error(e.getLocalizedMessage(), e);
        }
    }
}
