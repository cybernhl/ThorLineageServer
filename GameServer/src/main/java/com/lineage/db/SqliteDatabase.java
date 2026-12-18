package com.lineage.db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * SQLite 開發模式實作（階段 B2）。
 *
 * 單一檔案資料庫（sql.properties 的 SQLite_Path），免架 MySQL／MariaDB
 * 即可本機啟動載入 DataTables。schema 由 tools/mysql_to_sqlite.py
 * 從 182_user.sql 轉換產生（轉換產物不進 repo）。
 *
 * 連線策略：每次 getConnection 開一條新連線、呼叫端照舊 close。
 * SQLite 開連線成本低，WAL 模式下多讀一寫、寫入短暫鎖定由
 * busy_timeout 等待吸收；不共用單一 Connection，避免跨執行緒
 * 共用與巢狀取連線死鎖。foreign_keys 維持 OFF（舊資料有關聯
 * 孤兒，見 PROGRESS.md 完整性檢查），與 MyISAM 舊行為一致。
 */
public class SqliteDatabase implements Database {

    private static final Log _log = LogFactory.getLog(SqliteDatabase.class);

    private final String _jdbcUrl;
    private volatile boolean _closed;

    public SqliteDatabase(final String path) {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (final ClassNotFoundException e) {
            throw new IllegalStateException(
                    "SQLite 驅動程式不在 classpath（org.xerial:sqlite-jdbc）", e);
        }
        final File file = new File(path);
        final File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        this._jdbcUrl = "jdbc:sqlite:" + path;
        // 建構時先試連一次並切 WAL，讓路徑／權限錯誤在啟動期就爆，
        // 不要等第一張 DataTable 載入才發現。
        try (Connection con = open(); Statement st = con.createStatement()) {
            st.execute("PRAGMA journal_mode=WAL");
        } catch (final SQLException e) {
            throw new IllegalStateException("SQLite 資料庫開啟失敗: " + path, e);
        }
        _log.info("SQLite 開發模式資料庫: " + file.getAbsolutePath());
    }

    private Connection open() throws SQLException {
        final Connection con = DriverManager.getConnection(this._jdbcUrl);
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA busy_timeout=5000");
            st.execute("PRAGMA foreign_keys=OFF");
            st.execute("PRAGMA synchronous=NORMAL");
        }
        return con;
    }

    @Override
    public Connection getConnection() {
        if (this._closed) {
            throw new IllegalStateException("SQLite 資料庫已 shutdown");
        }
        try {
            return open();
        } catch (final SQLException e) {
            // 開發模式 fail-fast：路徑錯／檔案損壞時無限重試只會卡死啟動
            // 且無 log（MySQL 版的舊行為），這裡直接拋出讓問題可見。
            throw new IllegalStateException("SQLite 連線失敗: " + this._jdbcUrl, e);
        }
    }

    @Override
    public void shutdown() {
        this._closed = true;
        try (Connection con = DriverManager.getConnection(this._jdbcUrl);
                Statement st = con.createStatement()) {
            st.execute("PRAGMA wal_checkpoint(TRUNCATE)");
        } catch (final SQLException e) {
            _log.error(e.getLocalizedMessage(), e);
        }
    }
}
